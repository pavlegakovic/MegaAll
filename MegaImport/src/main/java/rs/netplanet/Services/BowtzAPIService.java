package rs.netplanet.Services;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import rs.netplanet.Models.ItemModel;

public class BowtzAPIService {

    String url = "http://37.27.183.134:8085/api/v1/item/sync";
    String secret, storeCodes, scenarioKey;

    public BowtzAPIService(String secret, String storeCodes, String scenarioKey) {
        this.secret = secret;
        this.storeCodes = storeCodes;
        this.scenarioKey = scenarioKey;
        ensureRequestLogsDir();
    }

    // ===================== Helpers =====================

    private void ensureRequestLogsDir() {
        File requestLogDir = new File("RequestLogs");
        if (!requestLogDir.exists()) requestLogDir.mkdirs();
    }

    private String nowForFilename() {
        // bez ':' i razmaka => radi svuda
        return new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(new Date());
    }

    private String buildLogPath() {
        ensureRequestLogsDir();
        return "RequestLogs" + File.separator + "request_" + nowForFilename() + ".txt";
    }

    // requestId kao timestamp (ms)
    private String generateRequestId() {
        return String.valueOf(System.currentTimeMillis());
    }

    private JSONObject makeRequestObject(String scenarioKey, String secret, String storeCodes) {
        JSONObject requestObject = new JSONObject();
        requestObject.put("scenarioKey", scenarioKey);
        requestObject.put("secret", secret);
        requestObject.put("storeCodes", storeCodes);
        requestObject.put("requestId", generateRequestId());
        return requestObject;
    }

    private String sendRequest(JSONObject requJsonObject) {
        try {
            URL url = new URL(this.url);
            HttpURLConnection urlConnection = (HttpURLConnection) url.openConnection();

            urlConnection.setRequestMethod("POST");
            urlConnection.setRequestProperty("Content-Type", "application/json");
            urlConnection.setRequestProperty("Accept", "application/json");
            urlConnection.setDoOutput(true);

            byte[] input = requJsonObject.toString().getBytes(StandardCharsets.UTF_8);
            try (OutputStream outputStream = urlConnection.getOutputStream()) {
                outputStream.write(input, 0, input.length);
            }

            try (BufferedReader bufferedReader = new BufferedReader(
                    new InputStreamReader(urlConnection.getInputStream(), StandardCharsets.UTF_8))) {

                StringBuilder sb = new StringBuilder();
                String row;
                while ((row = bufferedReader.readLine()) != null) {
                    sb.append(row.trim());
                }
                return sb.toString();
            }

        } catch (MalformedURLException e) {
            e.printStackTrace();
            return e.getMessage();
        } catch (IOException e) {
            e.printStackTrace();
            return e.getMessage();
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

    public boolean sendWholeFile(File file, FileParser fileParser) {

        JSONObject requestObject = makeRequestObject(scenarioKey, secret, storeCodes);
        JSONArray itemsJson = new JSONArray();

        List<ItemModel> itemsList = fileParser.parseToItemsList(file);

        int itemCount = 1;
        String response;

        for (ItemModel itemModel : itemsList) {

            if (itemCount > 10000) {
                // send batch
                requestObject.put("data", itemsJson);

                File logFile = createFileAndWrite(buildLogPath(), requestObject.toString());
                response = sendRequest(requestObject);
                appendFile(logFile, response);

                // reset
                itemCount = 1;
                itemsJson = new JSONArray();

                // NEW request object => NEW timestamp requestId
                requestObject = makeRequestObject(scenarioKey, secret, storeCodes);
            }

            itemsJson.put(itemModel.parseToJSON());
            itemCount++;
        }

        // last batch
        if (itemsJson.length() > 0) {
            requestObject.put("data", itemsJson);

            File logFile = createFileAndWrite(buildLogPath(), requestObject.toString());
            response = sendRequest(requestObject);
            appendFile(logFile, response);
        }

        return true;
    }

    public boolean sendItems(List<ItemModel> differentItems) {

        JSONObject requestObject = makeRequestObject(scenarioKey, secret, storeCodes);
        JSONArray itemsJson = new JSONArray();

        int itemCount = 1;
        String response;

        for (ItemModel itemModel : differentItems) {

            if (itemCount > 10000) {
                requestObject.put("data", itemsJson);

                File logFile = createFileAndWrite(buildLogPath(), requestObject.toString());
                response = sendRequest(requestObject);
                appendFile(logFile, response);

                itemCount = 1;
                itemsJson = new JSONArray();

                // NEW request object => NEW timestamp requestId
                requestObject = makeRequestObject(scenarioKey, secret, storeCodes);
            }

            itemsJson.put(itemModel.parseToJSON());
            itemCount++;
        }

        if (itemsJson.length() > 0) {
            requestObject.put("data", itemsJson);

            File logFile = createFileAndWrite(buildLogPath(), requestObject.toString());
            response = sendRequest(requestObject);
            appendFile(logFile, response);
        }

        System.out.println("Transfer done!");
        return true;
    }
}
