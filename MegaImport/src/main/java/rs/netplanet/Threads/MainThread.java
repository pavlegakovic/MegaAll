package rs.netplanet.Threads;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.TimerTask;

import rs.netplanet.Models.ItemModel;
import rs.netplanet.Services.BowtzAPIService;
import rs.netplanet.Services.FTPService;
import rs.netplanet.Services.FileParser;
import rs.netplanet.Services.FilesService;

public class MainThread extends TimerTask {

    FTPService ftpService;
    FilesService filesService; // može da ostane ako ga koristiš negde drugo
    BowtzAPIService bowtzAPIService;
    FileParser fileParser;

    File mainFile;
    List<ItemModel> differentItems;

    String fileName = "Mega9.csv";

    // Snapshot fajl (uvek isti), cross-platform putanja
    File lastSnapshot = new File("state" + File.separator + "last_" + fileName);

    public MainThread() {
        ftpService = new FTPService("esl.netplanet.rs", "mega@esl.netplanet.rs", "TFdVBdB4fKwjmSEFmnBG");
        filesService = new FilesService();
        bowtzAPIService = new BowtzAPIService("0df8d9fc9f656d127a7483e08885ec98", "Mega 9 - Bulevar",
                "MegaPromet");
        fileParser = new FileParser();
    }

    private void ensureStateDir() {
        File dir = new File("state");
        if (!dir.exists()) dir.mkdirs();
    }

    private void updateSnapshot() {
        try {
            ensureStateDir();
            Files.copy(mainFile.toPath(), lastSnapshot.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private boolean safeEq(String a, String b) {
        if (a == null) a = "";
        if (b == null) b = "";
        return a.equals(b);
    }

    private List<ItemModel> findDifferentItems(File currentFile, File snapshotFile) {
        final Map<String, ItemModel> currentItems = fileParser.parseToItems(currentFile);
        final Map<String, ItemModel> lastItems = fileParser.parseToItems(snapshotFile);

        List<ItemModel> diffs = new ArrayList<>();

        if (currentItems == null) return diffs;
        if (lastItems == null) {
            // ako snapshot ne može da se parsira, tretiraj sve kao novo
            diffs.addAll(currentItems.values());
            return diffs;
        }

        currentItems.forEach((itemCode, item) -> {
            ItemModel lastItem = lastItems.get(itemCode);

            if (lastItem == null) {
                diffs.add(item);
                return;
            }

            // ako je bilo šta drugačije
            if (!safeEq(lastItem.getSifra(), item.getSifra()) ||
                    !safeEq(lastItem.getDobavljac(), item.getDobavljac()) ||
                    !safeEq(lastItem.getSkladiste(), item.getSkladiste()) ||
                    !safeEq(lastItem.getItem_name(), item.getItem_name()) ||
                    !safeEq(lastItem.getJedinicamjere(), item.getJedinicamjere()) ||
                    !safeEq(lastItem.getAkcijskaCijena(), item.getAkcijskaCijena()) ||
                    !safeEq(lastItem.getDatumAkcijeOd(), item.getDatumAkcijeOd()) ||
                    !safeEq(lastItem.getDatumAkcijeDo(), item.getDatumAkcijeDo()) ||
                    !safeEq(lastItem.getOpis(), item.getOpis()) ||
                    !safeEq(lastItem.getZbirnaJedinicaMjere(), item.getZbirnaJedinicaMjere()) ||
                    !safeEq(lastItem.getCijenaZbirneJedinice(), item.getCijenaZbirneJedinice()) ||
                    !safeEq(lastItem.getCijena(), item.getCijena())) {

                diffs.add(item);
            }
        });

        return diffs;
    }

    void manageFiles() {
        // processed folder (ako ne postoji)
        File processedDir = new File("processed");
        if (!processedDir.exists()) processedDir.mkdirs();

        String destinationFileName = "processed" + File.separator + "Mega9_"
                + (new Date()).toString().replaceAll(" ", "_").replaceAll(":", "-") + ".txt";

        File destinationCopy = new File(destinationFileName);

        try {
            Files.copy(mainFile.toPath(), destinationCopy.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e1) {
            e1.printStackTrace();
        }
    }

    @Override
    public void run() {
        try {
            ensureStateDir();

            System.out.println("\nChecking last updated time");
            if (ftpService.checkIfFileChanged(fileName)) {
                System.out.println("Remote file changed");
                System.out.println("Downloading file");

                mainFile = ftpService.downloadFile(fileName);

                if (!lastSnapshot.exists()) {
                    System.out.println("No snapshot found. Sending whole file.");
                    bowtzAPIService.sendWholeFile(mainFile, fileParser);
                    updateSnapshot();
                    manageFiles();
                    return;
                }

                differentItems = findDifferentItems(mainFile, lastSnapshot);

                if (!differentItems.isEmpty()) {
                    System.out.println("Found differences (" + differentItems.size() + "), calling API");
                    bowtzAPIService.sendItems(differentItems);
                    updateSnapshot();
                } else {
                    System.out.println("No differences found.");
                }

                manageFiles();
            } else {
                System.out.println("Remote file not changed");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
