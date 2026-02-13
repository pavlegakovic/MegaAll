package rs.netplanet.Services;

import rs.netplanet.Models.ItemModel;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.UUID;

public class BowtzAPIService {

    private final String url = "http://46.62.129.1:8085/api/v1/item/sync";

    // isti za sve prodavnice
    private final String secret;
    private final String scenarioKey;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");

    public BowtzAPIService(String secret, String scenarioKey) {
        this.secret = secret;
        this.scenarioKey = scenarioKey;
        ensureRequestLogsDir();
    }

    // ===================== Helpers =====================

    private void ensureRequestLogsDir() {
        File requestLogDir = new File("RequestLogs");
        if (!requestLogDir.exists()) requestLogDir.mkdirs();
    }

    private String nowForFilename() {
        return new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(new Date());
    }

    private String buildLogPath(String storeCode, String requestId) {
        ensureRequestLogsDir();
        return "RequestLogs" + File.separator
                + "request_" + storeCode + "_" + requestId + "_" + nowForFilename() + ".txt";
    }

    /**
     * requestId mora biti uvek razlicit:
     * storeCode_yyyyMMdd_RANDOM8
     * npr: MegaMall_20260126_7A3F19BC
     */
    private String generateRequestId(String storeCode) {
        String date = LocalDate.now().format(DATE_FMT);
        String rnd = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        return storeCode + "_" + date + "_" + rnd;
    }

    private JSONObject makeRequestObject(String storeCode, String requestId) {
        JSONObject requestObject = new JSONObject();
        requestObject.put("scenarioKey", scenarioKey);
        requestObject.put("secret", secret);
        requestObject.put("storeCodes", storeCode);
        requestObject.put("requestId", requestId);
        return requestObject;
    }

    /**
     * Salje request i VRACA response body (i za 2xx i za 4xx/5xx),
     * plus loguje HTTP status da znas da li radi ili je odbijeno.
     */
    private String sendRequest(JSONObject reqJsonObject) {
        HttpURLConnection conn = null;
        try {
            URL u = new URL(this.url);
            conn = (HttpURLConnection) u.openConnection();

            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Accept", "application/json");
            conn.setDoOutput(true);

            // da nikad ne "visi"
            conn.setConnectTimeout(15_000);
            conn.setReadTimeout(30_000);

            byte[] input = reqJsonObject.toString().getBytes(StandardCharsets.UTF_8);
            try (OutputStream os = conn.getOutputStream()) {
                os.write(input);
            }

            int code = conn.getResponseCode();
            System.out.println("[API] HTTP " + code);

            InputStream is = (code >= 200 && code < 300) ? conn.getInputStream() : conn.getErrorStream();
            if (is == null) return "HTTP " + code + " (no body)";

            try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                StringBuilder sb = new StringBuilder();
                String row;
                while ((row = br.readLine()) != null) sb.append(row.trim());
                return sb.toString();
            }

        } catch (Exception e) {
            e.printStackTrace();
            return e.getMessage();
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private File createFileAndWrite(String path, String content) {
        File requestLogFile = new File(path);
        File parent = requestLogFile.getParentFile();
        if (parent != null && !parent.exists()) parent.mkdirs();

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(requestLogFile))) {
            bw.write(new Date().toString());
            bw.newLine();
            bw.write(content);
            bw.newLine();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return requestLogFile;
    }

    private File appendFile(File file, String content) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, true))) {
            bw.write(new Date().toString());
            bw.newLine();
            bw.write(content);
            bw.newLine();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return file;
    }

    // ===================== Public API =====================

    /**
     * Salje ceo fajl za JEDNU prodavnicu (storeCode),
     * sa batching-om na 10.000 itema.
     *
     * requestId je UVEK drugaciji za svaki batch/request.
     */
    public boolean sendWholeFileForStore(File file, FileParser fileParser, String storeCode) {

        List<ItemModel> itemsList = fileParser.parseToItemsList(file);
        if (itemsList == null) {
            System.out.println("[" + storeCode + "] Parse failed for file: " + file.getName());
            return false;
        }

        JSONArray itemsJson = new JSONArray();
        int itemCount = 0;
        String response;

        for (ItemModel itemModel : itemsList) {
            itemsJson.put(itemModel.parseToJSON());
            itemCount++;

            if (itemCount >= 10000) {
                String requestId = generateRequestId(storeCode);
                JSONObject requestObject = makeRequestObject(storeCode, requestId);
                requestObject.put("data", itemsJson);

                System.out.println("[" + storeCode + "] Sending batch items=" + itemsJson.length() +
                        " requestId=" + requestId);

                File logFile = createFileAndWrite(buildLogPath(storeCode, requestId), requestObject.toString());
                response = sendRequest(requestObject);
                appendFile(logFile, response);

                // reset batch
                itemsJson = new JSONArray();
                itemCount = 0;
            }
        }

        // last batch
        if (itemsJson.length() > 0) {
            String requestId = generateRequestId(storeCode);
            JSONObject requestObject = makeRequestObject(storeCode, requestId);
            requestObject.put("data", itemsJson);

            System.out.println("[" + storeCode + "] Sending last batch items=" + itemsJson.length() +
                    " requestId=" + requestId);

            File logFile = createFileAndWrite(buildLogPath(storeCode, requestId), requestObject.toString());
            response = sendRequest(requestObject);
            appendFile(logFile, response);
        }

        System.out.println("[" + storeCode + "] Transfer done! totalItems=" + itemsList.size());
        return true;
    }

    /**
     * Salje listu itema (razlike) za JEDNU prodavnicu (storeCode),
     * sa batching-om na 10.000 itema.
     *
     * requestId je UVEK drugaciji za svaki batch/request.
     */
    public boolean sendItemsForStore(List<ItemModel> items, String storeCode) {

        if (items == null || items.isEmpty()) {
            System.out.println("[" + storeCode + "] No items to send.");
            return true;
        }

        JSONArray itemsJson = new JSONArray();
        int itemCount = 0;
        String response;

        for (ItemModel itemModel : items) {
            itemsJson.put(itemModel.parseToJSON());
            itemCount++;

            if (itemCount >= 10000) {
                String requestId = generateRequestId(storeCode);
                JSONObject requestObject = makeRequestObject(storeCode, requestId);
                requestObject.put("data", itemsJson);

                System.out.println("[" + storeCode + "] Sending batch diffs=" + itemsJson.length() +
                        " requestId=" + requestId);

                File logFile = createFileAndWrite(buildLogPath(storeCode, requestId), requestObject.toString());
                response = sendRequest(requestObject);
                appendFile(logFile, response);

                // reset batch
                itemsJson = new JSONArray();
                itemCount = 0;
            }
        }

        if (itemsJson.length() > 0) {
            String requestId = generateRequestId(storeCode);
            JSONObject requestObject = makeRequestObject(storeCode, requestId);
            requestObject.put("data", itemsJson);

            System.out.println("[" + storeCode + "] Sending last batch diffs=" + itemsJson.length() +
                    " requestId=" + requestId);

            File logFile = createFileAndWrite(buildLogPath(storeCode, requestId), requestObject.toString());
            response = sendRequest(requestObject);
            appendFile(logFile, response);
        }

        System.out.println("[" + storeCode + "] Transfer done! totalDiffs=" + items.size());
        return true;
    }
}
