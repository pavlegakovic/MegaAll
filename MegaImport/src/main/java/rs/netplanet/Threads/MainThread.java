package rs.netplanet.Threads;

import rs.netplanet.Models.ItemModel;
import rs.netplanet.Services.BowtzAPIService;
import rs.netplanet.Services.FTPService;
import rs.netplanet.Services.FileParser;
import rs.netplanet.Services.FilesService;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class MainThread extends TimerTask {

    private final FTPService ftpService;
    private final FilesService filesService;
    private final BowtzAPIService bowtzAPIService;
    private final FileParser fileParser;


    private static final String REMOTE_DIR = "/";
    private static final String REMOTE_FILE = "VIPRSESLDTA_000-00.csv";

    // fajl sa storeName vrednostima (1 po liniji)
    private static final String STORES_FILE = "storeNames.txt";

    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    public MainThread() {
        ftpService = new FTPService("esl.netplanet.rs", "a1@netplanet.rs", "0YHEYak5U");
        filesService = new FilesService();
        bowtzAPIService = new BowtzAPIService("364047e909608461c0e761b57b48518f ", "A1");
        fileParser = new FileParser();

        ensureStoresFileExists();
    }

    @Override
    public void run() {
        try {
            File workFile = filesService.workFile(REMOTE_FILE);
            File snapshot = filesService.snapshotFile();

            String remotePath = normalizeRemotePath(REMOTE_DIR, REMOTE_FILE);

            // 1) ako remote nije noviji i imamo snapshot -> preskoci
            boolean remoteNewer = ftpService.isRemoteNewer(remotePath, workFile);
            if (!remoteNewer && snapshot.exists()) {
                System.out.println("[JOB] No changes detected.");
                return;
            }

            // 2) download
            System.out.println("[JOB] Downloading: " + remotePath);
            File downloaded = ftpService.downloadFile(remotePath, workFile);
            if (downloaded == null || !downloaded.exists()) {
                System.out.println("[JOB] Download failed.");
                return;
            }

            // 3) odredi sta saljes: full ili diffs
            List<ItemModel> itemsToSend;

            if (!snapshot.exists()) {
                itemsToSend = fileParser.parseToItemsList(downloaded);
                if (itemsToSend == null) itemsToSend = Collections.emptyList();
                System.out.println("[JOB] No snapshot -> FULL send. items=" + itemsToSend.size());
            } else {
                itemsToSend = findDifferentItems(downloaded, snapshot);
                System.out.println("[JOB] Diff send. diffs=" + itemsToSend.size());
            }

            if (itemsToSend.isEmpty()) {
                System.out.println("[JOB] Nothing to send.");
                filesService.archiveProcessed(downloaded, "NO_CHANGE");
                // update snapshot da ne vrti stalno
                FilesServiceCopySnapshot(downloaded, snapshot);
                return;
            }

            // 4) ucitaj prodavnice iz txt
            List<String> stores = loadStores();
            if (stores.isEmpty()) {
                System.out.println("[JOB] storeNames.txt empty -> abort.");
                return;
            }

            String ts = LocalDateTime.now().format(TS_FMT);
            System.out.println("[JOB] Sending to stores=" + stores.size() + " runTs=" + ts);

            // 5) salji ISTI paket svim prodavnicama
            for (String storeName : stores) {
                System.out.println("[SEND] -> " + storeName + " items=" + itemsToSend.size());
                // ovde storeName ide kao storeCodes, requestId ti se pravi unutar BowtzAPIService
                bowtzAPIService.sendItemsForStore(itemsToSend, storeName);
            }

            // 6) snapshot + arhiva
            FilesServiceCopySnapshot(downloaded, snapshot);
            filesService.archiveProcessed(downloaded, "SENT");

            System.out.println("[JOB] DONE.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ===================== DIFF =====================

    private List<ItemModel> findDifferentItems(File currentFile, File snapshotFile) {
        Map<String, ItemModel> current = fileParser.parseToItems(currentFile);
        Map<String, ItemModel> last = fileParser.parseToItems(snapshotFile);

        List<ItemModel> diffs = new ArrayList<>();
        if (current == null || current.isEmpty()) return diffs;

        if (last == null || last.isEmpty()) {
            diffs.addAll(current.values());
            return diffs;
        }

        for (Map.Entry<String, ItemModel> e : current.entrySet()) {
            String key = e.getKey();
            ItemModel now = e.getValue();
            ItemModel prev = last.get(key);

            if (prev == null || !Objects.equals(now.toString(), prev.toString())) {
                diffs.add(now);
            }
        }
        return diffs;
    }

    // ===================== STORES FILE =====================

    private void ensureStoresFileExists() {
        File f = new File(STORES_FILE);
        if (f.exists()) return;

        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(f), StandardCharsets.UTF_8))) {
            bw.write("# One storeName per line (exactly as it should be sent in storeCodes).");
            bw.newLine();
            bw.write("# Example:");
            bw.newLine();
            bw.write("# Presevo");
            bw.newLine();
        } catch (IOException ignored) {
        }

        System.out.println("[stores] Created template: " + f.getAbsolutePath());
    }

    private List<String> loadStores() {
        LinkedHashSet<String> set = new LinkedHashSet<>();
        File f = new File(STORES_FILE);
        if (!f.exists()) return Collections.emptyList();

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))) {

            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                set.add(line);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return new ArrayList<>(set);
    }

    // ===================== FILE HELPERS =====================

    private static String normalizeRemotePath(String remoteDir, String fileName) {
        String d = (remoteDir == null || remoteDir.trim().isEmpty()) ? "/" : remoteDir.trim();
        if (!d.startsWith("/")) d = "/" + d;
        if (d.endsWith("/")) d = d.substring(0, d.length() - 1);

        String f = fileName;
        if (f.startsWith("/")) f = f.substring(1);

        return d.equals("/") ? ("/" + f) : (d + "/" + f);
    }

    private void FilesServiceCopySnapshot(File source, File snapshot) {
        try {
            File parent = snapshot.getParentFile();
            if (parent != null && !parent.exists()) parent.mkdirs();
            java.nio.file.Files.copy(source.toPath(), snapshot.toPath(),
                    StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
