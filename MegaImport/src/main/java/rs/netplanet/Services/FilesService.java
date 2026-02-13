package rs.netplanet.Services;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Date;

public class FilesService {

    private static final String WORK_DIR = "work";
    private static final String STATE_DIR = "state";
    private static final String PROCESSED_DIR = "processed";

    // naziv CSV-a koji povlacis
    public static final String SOURCE_FILE_NAME = "VIPRSESLDTA_000-00.csv";

    public FilesService() {
        ensureDir(WORK_DIR);
        ensureDir(STATE_DIR);
        ensureDir(PROCESSED_DIR);
    }

    /** Lokalni work fajl za preuzeti CSV */
    public File workFile(String remoteFileName) {
        return new File(WORK_DIR + File.separator + remoteFileName);
    }

    /** Jedan snapshot za jedan CSV (globalno) */
    public File snapshotFile() {
        return new File(STATE_DIR + File.separator + "last_" + SOURCE_FILE_NAME);
    }

    /** Update snapshot (current -> snapshot) */
    public void updateSnapshot(File current) {
        File snapshot = snapshotFile();
        try {
            Files.copy(current.toPath(), snapshot.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /** Arhiviranje procesiranog fajla */
    public void archiveProcessed(File file, String tag) {
        try {
            String ts = new Date().toString()
                    .replaceAll(" ", "_")
                    .replaceAll(":", "-");

            File dest = new File(PROCESSED_DIR + File.separator +
                    tag + "_" + ts + "_" + file.getName());

            Files.copy(file.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // helpers
    private void ensureDir(String dirName) {
        File dir = new File(dirName);
        if (!dir.exists()) dir.mkdirs();
    }
}
