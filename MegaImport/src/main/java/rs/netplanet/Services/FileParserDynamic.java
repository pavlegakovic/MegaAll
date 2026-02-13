package rs.netplanet.Services;

import org.json.JSONObject;

import java.io.*;
import java.nio.charset.Charset;
import java.util.*;

public class FileParserDynamic {

    private static final String DELIMITER = ";";

    public List<JSONObject> parseToJsonList(File file) {
        List<JSONObject> out = new ArrayList<>();
        Charset charset = Charset.defaultCharset();

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), charset))) {

            String headerLine = br.readLine();
            if (headerLine == null) return out;

            String[] headers = headerLine.split(DELIMITER, -1);
            Map<String, Integer> idx = new HashMap<>();
            for (int i = 0; i < headers.length; i++) {
                String h = norm(headers[i]);
                if (!h.isEmpty()) idx.put(h, i);
            }

            String row;
            int lineNo = 1;

            while ((row = br.readLine()) != null) {
                lineNo++;
                if (row.trim().isEmpty()) continue;

                String[] values = row.split(DELIMITER, -1);

                JSONObject obj = new JSONObject();

                // ubaci sve kolone koje postoje u header-u
                for (int i = 0; i < headers.length; i++) {
                    String key = norm(headers[i]);
                    if (key.isEmpty()) continue;

                    String val = (i < values.length && values[i] != null) ? values[i].trim() : "";
                    obj.put(key, val);
                }

                // alias pravila za API
                String ean = obj.optString("ean", "");
                String sap = obj.optString("sap_name", "");

                obj.put("item_code", ean);     // ean -> item_code
                obj.put("item_name", sap);     // sap_name -> item_name

                // ako item_code prazan, mozes fallback:
                if (obj.optString("item_code", "").isEmpty()) {
                    String mm = obj.optString("mm", "");
                    String model = obj.optString("model", "");
                    String sapName = obj.optString("sap_name", "");
                    String fallback = (mm + "_" + model + "_" + sapName).trim();
                    if (!fallback.isEmpty()) obj.put("item_code", fallback);
                }

                out.add(obj);
            }

            return out;

        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    private String norm(String s) {
        return s == null ? "" : s.trim();
    }
}
