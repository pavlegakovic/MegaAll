package rs.netplanet.Services;

import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPFile;
import org.apache.commons.net.ftp.FTPReply;

import java.io.*;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.*;

public class FTPService {

    private final String host, username, password;
    private final int port;

    private static final SimpleDateFormat MDTM_FMT = new SimpleDateFormat("yyyyMMddHHmmss");

    // Timeout-i (FTP ume da bude spor)
    private static final int CONNECT_TIMEOUT_MS = 15_000;
    private static final int CONTROL_TIMEOUT_MS = 60_000;  // soTimeout
    private static final int DATA_TIMEOUT_MS = 120_000;     // data transfer

    // Retry (451, transient network fail...)
    private static final int MAX_ATTEMPTS = 3;
    private static final long BACKOFF_START_MS = 2_000;

    public FTPService(String host, String username, String password) {
        this(host, 21, username, password);
    }

    public FTPService(String host, int port, String username, String password) {
        this.host = host;
        this.port = port;
        this.username = username;
        this.password = password;
    }

    private FTPClient connectAndLogin() throws IOException {
        FTPClient client = new FTPClient();

        // PRE connect
        client.setConnectTimeout(CONNECT_TIMEOUT_MS);
        client.setDefaultTimeout(CONNECT_TIMEOUT_MS);

        client.connect(host, port);

        // POSLE connect (socket postoji)
        client.setSoTimeout(CONTROL_TIMEOUT_MS);
        client.setDataTimeout(DATA_TIMEOUT_MS);

        int reply = client.getReplyCode();
        if (!FTPReply.isPositiveCompletion(reply)) {
            try { client.disconnect(); } catch (Exception ignored) {}
            throw new IOException("FTP connect failed. ReplyCode=" + reply);
        }

        if (!client.login(username, password)) {
            try { client.disconnect(); } catch (Exception ignored) {}
            throw new IOException("FTP login failed for user: " + username);
        }

        client.enterLocalPassiveMode();
        client.setFileType(FTPClient.BINARY_FILE_TYPE);

        return client;
    }

    private void logoutAndDisconnect(FTPClient client) {
        if (client == null) return;
        try {
            if (client.isConnected()) {
                try { client.logout(); } catch (Exception ignored) {}
                try { client.disconnect(); } catch (Exception ignored) {}
            }
        } catch (Exception ignored) {}
    }

    // ===================== Public API =====================

    public List<String> listCsvFiles(String remoteDir) {
        return withRetry(() -> {
            FTPClient client = null;
            try {
                client = connectAndLogin();

                String dir = normalizeRemoteDir(remoteDir);
                FTPFile[] files = client.listFiles(dir);

                List<String> result = new ArrayList<>();
                if (files != null) {
                    for (FTPFile f : files) {
                        if (f != null && f.isFile()) {
                            String name = f.getName();
                            if (name != null && name.toLowerCase(Locale.ROOT).endsWith(".csv")) {
                                result.add(name);
                            }
                        }
                    }
                }
                Collections.sort(result);
                return result;
            } finally {
                logoutAndDisconnect(client);
            }
        }, Collections.emptyList(), "listCsvFiles(" + remoteDir + ")");
    }

    public boolean isRemoteNewer(String remotePath, File localFile) {
        return withRetry(() -> {
            if (localFile == null || !localFile.exists()) return true;

            FTPClient client = null;
            try {
                client = connectAndLogin();
                String rp = normalizeRemoteFilePath(remotePath);

                Date remoteMdtm = getRemoteModificationTime(client, rp);
                if (remoteMdtm == null) return true; // ako ne znamo, ne preskacemo

                return remoteMdtm.getTime() > localFile.lastModified();
            } finally {
                logoutAndDisconnect(client);
            }
        }, true, "isRemoteNewer(" + remotePath + ")");
    }

    /**
     * Download sa retry + .part pa rename
     */
    public File downloadFile(String remotePath, File localFile) {
        return withRetry(() -> downloadOnce(remotePath, localFile), null, "downloadFile(" + remotePath + ")");
    }

    private File downloadOnce(String remotePath, File localFile) throws IOException {
        if (localFile == null) throw new IllegalArgumentException("localFile is null");

        File parent = localFile.getParentFile();
        if (parent != null && !parent.exists()) parent.mkdirs();

        File temp = new File(localFile.getAbsolutePath() + ".part");
        if (temp.exists()) temp.delete();

        FTPClient client = null;
        try {
            client = connectAndLogin();
            String rp = normalizeRemoteFilePath(remotePath);

            try (OutputStream out = new BufferedOutputStream(new FileOutputStream(temp, false))) {
                boolean ok = client.retrieveFile(rp, out);
                out.flush();

                if (!ok) {
                    throw new IOException("retrieveFile failed for " + rp + " reply=" + client.getReplyString());
                }
            }

            Date remoteMdtm = getRemoteModificationTime(client, rp);
            if (remoteMdtm != null) temp.setLastModified(remoteMdtm.getTime());

            Files.move(temp.toPath(), localFile.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);

            // sanity log
            System.out.println("[FTP] Download OK: " + rp + " -> " + localFile.getName() +
                    " size=" + localFile.length());

            return localFile;

        } finally {
            logoutAndDisconnect(client);
            // ako je puklo pre move-a, temp ostaje - obrisi ga
            if (temp.exists() && (localFile == null || !localFile.exists())) {
                try { temp.delete(); } catch (Exception ignored) {}
            }
        }
    }

    public boolean moveRemoteFile(String fromRemotePath, String toRemotePath) {
        return withRetry(() -> {
            FTPClient client = null;
            try {
                client = connectAndLogin();
                String from = normalizeRemoteFilePath(fromRemotePath);
                String to = normalizeRemoteFilePath(toRemotePath);
                return client.rename(from, to);
            } finally {
                logoutAndDisconnect(client);
            }
        }, false, "moveRemoteFile(" + fromRemotePath + " -> " + toRemotePath + ")");
    }

    // ===================== Retry helper =====================

    private interface ThrowingSupplier<T> {
        T get() throws Exception;
    }

    private <T> T withRetry(ThrowingSupplier<T> action, T fallback, String opName) {
        long wait = BACKOFF_START_MS;

        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            try {
                return action.get();
            } catch (Exception e) {
                System.out.println("[FTP] " + opName + " failed attempt " + attempt + "/" + MAX_ATTEMPTS +
                        " : " + e.getMessage());

                if (attempt == MAX_ATTEMPTS) break;

                try { Thread.sleep(wait); } catch (InterruptedException ignored) {}
                wait *= 2;
            }
        }
        return fallback;
    }

    // ===================== helpers =====================

    private Date getRemoteModificationTime(FTPClient client, String remoteFilePath) {
        try {
            String raw = client.getModificationTime(remoteFilePath);
            if (raw == null) return null;

            String ts = raw.replace("213", "").trim();
            if (ts.isEmpty()) return null;

            return new Date(MDTM_FMT.parse(ts).getTime());
        } catch (Exception ignored) {
            return null;
        }
    }

    private static String normalizeRemoteDir(String remoteDir) {
        if (remoteDir == null || remoteDir.trim().isEmpty()) return "/";
        String d = remoteDir.trim();
        if (!d.startsWith("/")) d = "/" + d;
        if (d.endsWith("/") && d.length() > 1) d = d.substring(0, d.length() - 1);
        return d;
    }

    private static String normalizeRemoteFilePath(String remotePath) {
        if (remotePath == null || remotePath.trim().isEmpty()) {
            throw new IllegalArgumentException("remotePath is empty");
        }
        String p = remotePath.trim();
        if (!p.startsWith("/")) p = "/" + p;
        if (p.endsWith("/")) p = p.substring(0, p.length() - 1);
        return p;
    }
}
