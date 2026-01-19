package rs.netplanet.Services;

import rs.netplanet.Models.ItemModel;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.util.*;

public class FileParser {

    // Broj kolona koje ocekujemo (0..12 => 13)
    private static final int EXPECTED_COLS = 13;

    // Delimiter za Mega9.csv (iz tvog opisa)
    private static final String DELIMITER = ";";

    public Map<String, ItemModel> parseToItems(File file) {
        Map<String, ItemModel> items = new HashMap<>();

        // Ako znas encoding fajla, stavi ga ovde (npr. UTF-8). Ako ne znas, ostavi default.
        // Charset charset = StandardCharsets.UTF_8;
        Charset charset = Charset.defaultCharset();

        try (BufferedReader bufferedReader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), charset))) {

            // prva linija header
            String row = bufferedReader.readLine();

            int lineNo = 1; // header je 1
            while ((row = bufferedReader.readLine()) != null) {
                lineNo++;

                if (row.trim().isEmpty()) {
                    // prazan red
                    continue;
                }

                // Ako nema delimiter, split ce dati length=1 -> preskoci
                if (!row.contains(DELIMITER)) {
                    System.out.println("[" + file.getName() + "] Line " + lineNo +
                            " - nema delimiter '" + DELIMITER + "' -> preskacem: " + row);
                    continue;
                }

                // -1 cuva prazne kolone
                String[] values = row.split(DELIMITER, -1);

                if (values.length < EXPECTED_COLS) {
                    System.out.println("[" + file.getName() + "] Line " + lineNo +
                            " - premalo kolona (" + values.length + "/" + EXPECTED_COLS + ") -> preskacem: " + row);
                    continue;
                }

                ItemModel itemModel = new ItemModel();

                itemModel.setItem_code(safe(values, 0));
                itemModel.setSifra(safe(values, 1));
                itemModel.setItem_name(safe(values, 2));
                itemModel.setDobavljac(safe(values, 3));
                itemModel.setSkladiste(safe(values, 4));
                itemModel.setCijena(safe(values, 5));
                itemModel.setJedinicamjere(safe(values, 6));
                itemModel.setAkcijskaCijena(safe(values, 7));
                itemModel.setDatumAkcijeOd(safe(values, 8));
                itemModel.setDatumAkcijeDo(safe(values, 9));
                itemModel.setOpis(safe(values, 10));
                itemModel.setZbirnaJedinicaMjere(safe(values, 11));
                itemModel.setCijenaZbirneJedinice(safe(values, 12));

                // Ako item_code prazan, nemoj da ga stavljas u mapu
                if (itemModel.getItem_code() == null || itemModel.getItem_code().isEmpty()) {
                    System.out.println("[" + file.getName() + "] Line " + lineNo +
                            " - prazan item_code -> preskacem: " + row);
                    continue;
                }

                items.put(itemModel.getItem_code(), itemModel);
            }

            return items;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<ItemModel> parseToItemsList(File file) {
        List<ItemModel> items = new ArrayList<>();
        Charset charset = Charset.defaultCharset();

        try (BufferedReader bufferedReader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), charset))) {

            // header
            String row = bufferedReader.readLine();

            int lineNo = 1;
            while ((row = bufferedReader.readLine()) != null) {
                lineNo++;

                if (row.trim().isEmpty()) {
                    continue;
                }

                if (!row.contains(DELIMITER)) {
                    System.out.println("[" + file.getName() + "] Line " + lineNo +
                            " - nema delimiter '" + DELIMITER + "' -> preskacem: " + row);
                    continue;
                }

                String[] values = row.split(DELIMITER, -1);

                if (values.length < EXPECTED_COLS) {
                    System.out.println("[" + file.getName() + "] Line " + lineNo +
                            " - premalo kolona (" + values.length + "/" + EXPECTED_COLS + ") -> preskacem: " + row);
                    continue;
                }

                ItemModel itemModel = new ItemModel();
                itemModel.setItem_code(safe(values, 0));
                itemModel.setSifra(safe(values, 1));
                itemModel.setItem_name(safe(values, 2));
                itemModel.setDobavljac(safe(values, 3));
                itemModel.setSkladiste(safe(values, 4));
                itemModel.setCijena(safe(values, 5));
                itemModel.setJedinicamjere(safe(values, 6));
                itemModel.setAkcijskaCijena(safe(values, 7));
                itemModel.setDatumAkcijeOd(safe(values, 8));
                itemModel.setDatumAkcijeDo(safe(values, 9));
                itemModel.setOpis(safe(values, 10));
                itemModel.setZbirnaJedinicaMjere(safe(values, 11));
                itemModel.setCijenaZbirneJedinice(safe(values, 12));

                items.add(itemModel);
            }

            return items;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // Bezbedno uzimanje vrednosti + trim
    private String safe(String[] arr, int idx) {
        if (arr == null || idx < 0 || idx >= arr.length) return "";
        return arr[idx] == null ? "" : arr[idx].trim();
    }
}
