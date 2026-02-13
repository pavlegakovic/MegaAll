package rs.netplanet.Services;

import rs.netplanet.Models.ItemModel;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.util.*;

/**
 * Parser za VIPRSESLDTA_000-00.csv
 * Separator: ';'
 *
 * Napomene:
 * - Ne preskace redove samo zato sto fali 1 kolona (dopuni praznim stringovima).
 * - Ne preskace redove ako je ean prazan -> koristi fallback key za mapu.
 */
public class FileParser {

    private static final String DELIMITER = ";";

    // Kolone koje si naveo: 49 komada
    private static final int EXPECTED_COLS = 49;

    public Map<String, ItemModel> parseToItems(File file) {
        Map<String, ItemModel> items = new LinkedHashMap<>();
        Charset charset = Charset.defaultCharset();

        try (BufferedReader bufferedReader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), charset))) {

            // header
            String row = bufferedReader.readLine();

            int lineNo = 1;
            while ((row = bufferedReader.readLine()) != null) {
                lineNo++;

                if (row.trim().isEmpty()) continue;

                // -1 cuva prazne kolone
                String[] values = row.split(DELIMITER, -1);

                // ako fali kolona -> dopuni praznim (ne preskaci)
                if (values.length < EXPECTED_COLS) {
                    values = Arrays.copyOf(values, EXPECTED_COLS);
                    for (int i = 0; i < EXPECTED_COLS; i++) {
                        if (values[i] == null) values[i] = "";
                    }
                }

                // ako ih ima vise, ignorisemo visak (uzimamo prvih EXPECTED_COLS)
                if (values.length > EXPECTED_COLS) {
                    values = Arrays.copyOf(values, EXPECTED_COLS);
                }

                ItemModel m = mapRow(values);

                // kljuc za mapu (EAN ako postoji, inace fallback)
                String key = buildKey(m);

                if (key.isEmpty() || key.equals("__") || key.equals("___")) {
                    System.out.println("[" + file.getName() + "] Line " + lineNo +
                            " - ne mogu da napravim key -> preskacem: " + row);
                    continue;
                }

                items.put(key, m);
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

                if (row.trim().isEmpty()) continue;

                String[] values = row.split(DELIMITER, -1);

                if (values.length < EXPECTED_COLS) {
                    values = Arrays.copyOf(values, EXPECTED_COLS);
                    for (int i = 0; i < EXPECTED_COLS; i++) {
                        if (values[i] == null) values[i] = "";
                    }
                }

                if (values.length > EXPECTED_COLS) {
                    values = Arrays.copyOf(values, EXPECTED_COLS);
                }

                ItemModel m = mapRow(values);

                // Ne preskacemo ako je ean prazan (to je poenta fix-a).
                // Ali ako je bas sve prazno (nema nikakav identifikator), preskoci.
                String key = buildKey(m);
                if (key.isEmpty() || key.equals("__") || key.equals("___")) {
                    System.out.println("[" + file.getName() + "] Line " + lineNo +
                            " - ne mogu da napravim key -> preskacem: " + row);
                    continue;
                }

                items.add(m);
            }

            return items;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // ===================== Mapping =====================

    private ItemModel mapRow(String[] v) {
        ItemModel m = new ItemModel();

        // redosled tacno kao sto si naveo:
        // ean;mm;product_hierarhy;brand;model;sap_name;focus_tariff_name;focus_tariff_monthly_fee;
        // standalone_price;price_in_focus_tariff;installment_HW_price_in_recommended_tariff_devided_by_24;
        // sum_of_recommended_tariff_monthly_fee_and_installment;price_in_focus_tariff_with_10_discount;
        // old_price;os;display;front_camera;back_camera;processor;memory;batery;short_characteristics_router;
        // template;focus_tariff_name_with_uz;cameras;price_in_focus_tariff_with_din;focus_tariff_monthly_fee_with_din;
        // bottom_text_1_din;sum_of_recommended_tariff_monthly_fee_and_installment_with_din;bottom_text_not_1_din;
        // router_text_1;router_text_2;router_text_3;router_text_4;router_text_5;bottom_text_not_1_din_promo;
        // bottom_text_1_din_promo;discount_monetary;discounted_price;discounted_installment;discounted_all_for;
        // old_price_with_din;old_sum_of_recommended_tariff_monthly_fee_and_installment_with_din;link;acc_condition;
        // upfront;ecorating;five_g

        m.setEan(safe(v, 0));
        m.setMm(safe(v, 1));
        m.setProduct_hierarhy(safe(v, 2));
        m.setBrand(safe(v, 3));
        m.setModel(safe(v, 4));
        m.setSap_name(safe(v, 5));
        m.setFocus_tariff_name(safe(v, 6));
        m.setFocus_tariff_monthly_fee(safe(v, 7));
        m.setStandalone_price(safe(v, 8));
        m.setPrice_in_focus_tariff(safe(v, 9));
        m.setInstallment_HW_price_in_recommended_tariff_devided_by_24(safe(v, 10));
        m.setSum_of_recommended_tariff_monthly_fee_and_installment(safe(v, 11));
        m.setPrice_in_focus_tariff_with_10_discount(safe(v, 12));
        m.setOld_price(safe(v, 13));
        m.setOs(safe(v, 14));
        m.setDisplay(safe(v, 15));
        m.setFront_camera(safe(v, 16));
        m.setBack_camera(safe(v, 17));
        m.setProcessor(safe(v, 18));
        m.setMemory(safe(v, 19));
        m.setBatery(safe(v, 20));
        m.setShort_characteristics_router(safe(v, 21));
        m.setTemplate(safe(v, 22));
        m.setFocus_tariff_name_with_uz(safe(v, 23));
        m.setCameras(safe(v, 24));
        m.setPrice_in_focus_tariff_with_din(safe(v, 25));
        m.setFocus_tariff_monthly_fee_with_din(safe(v, 26));
        m.setBottom_text_1_din(safe(v, 27));
        m.setSum_of_recommended_tariff_monthly_fee_and_installment_with_din(safe(v, 28));
        m.setBottom_text_not_1_din(safe(v, 29));
        m.setRouter_text_1(safe(v, 30));
        m.setRouter_text_2(safe(v, 31));
        m.setRouter_text_3(safe(v, 32));
        m.setRouter_text_4(safe(v, 33));
        m.setRouter_text_5(safe(v, 34));
        m.setBottom_text_not_1_din_promo(safe(v, 35));
        m.setBottom_text_1_din_promo(safe(v, 36));
        m.setDiscount_monetary(safe(v, 37));
        m.setDiscounted_price(safe(v, 38));
        m.setDiscounted_installment(safe(v, 39));
        m.setDiscounted_all_for(safe(v, 40));
        m.setOld_price_with_din(safe(v, 41));
        m.setOld_sum_of_recommended_tariff_monthly_fee_and_installment_with_din(safe(v, 42));
        m.setLink(safe(v, 43));
        m.setAcc_condition(safe(v, 44));
        m.setUpfront(safe(v, 45));
        m.setEcorating(safe(v, 46));
        m.setFive_g(safe(v, 47));

        // Ako ti stvarno imas 49 kolona, a ovde smo mapirali do 47,
        // onda ti u listi postoji jos JEDNA koja nije pomenuta ili se podrazumeva.
        // Ako imas 48 kolona (0..47), EXPECTED_COLS treba da bude 48.
        // Ako imas 49 kolona (0..48), reci mi koja je 49-ta pa da dodam.
        //
        // Za sad ostavljam v[48] ignorisano ako postoji.

        return m;
    }

    /**
     * Key za diff/map:
     * - ako postoji EAN -> EAN
     * - inace -> mm_model_sapName (stabilno)
     */
    private String buildKey(ItemModel m) {
        String ean = safeStr(m.getEan());
        if (!ean.isEmpty()) return ean;

        String mm = safeStr(m.getMm());
        String model = safeStr(m.getModel());
        String sap = safeStr(m.getSap_name());

        String key = (mm + "_" + model + "_" + sap).trim();
        return key.replaceAll("\\s+", " ");
    }

    // ===================== Safe helpers =====================

    private String safe(String[] arr, int idx) {
        if (arr == null || idx < 0 || idx >= arr.length) return "";
        return arr[idx] == null ? "" : arr[idx].trim();
    }

    private String safeStr(String s) {
        return s == null ? "" : s.trim();
    }
}
