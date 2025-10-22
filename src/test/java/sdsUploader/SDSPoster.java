package sdsUploader;

import static io.restassured.RestAssured.given;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.Gson;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SDSPoster {

    private static final Logger logger = LoggerFactory.getLogger(SDSPoster.class);

    /**
     * Posts a list of SDS entries to the API as a JSON array.
     * Ensures each entry matches exactly the required payload format.
     */
    public static void postSDS(List<Map<String, Object>> payloadList, String token) {
        RestAssured.baseURI = "https://dev.cciapp.net";
        Gson gson = new Gson();

        List<Map<String, Object>> formattedPayloadList = new ArrayList<>();

        // Prepare all entries
        for (Map<String, Object> entry : payloadList) {
            try {
                String manufacturer = (String) entry.get("manufacturer");
                String productName = (String) entry.get("productName");
                Map<String, Object> fileInput = (Map<String, Object>) entry.get("file");

                if (manufacturer == null || productName == null || fileInput == null) {
                    System.out.println("❌ Missing required fields, skipping entry: " + entry);
                    logger.warn("❌ Missing required fields, skipping entry: {}", entry);
                    continue;
                }

                // Build file object with all required fields
                Map<String, Object> file = new HashMap<>();
                file.put("fileName", fileInput.getOrDefault("fileName", ""));
                file.put("fileUrl", fileInput.getOrDefault("fileUrl", ""));
                file.put("fileKey", fileInput.getOrDefault("fileKey", ""));
                file.put("fileId", fileInput.getOrDefault("fileId", "")); // always include
                file.put("fileType", fileInput.getOrDefault("fileType", ""));

                // Build full payload object
                Map<String, Object> payload = new HashMap<>();
                payload.put("productName", productName);
                payload.put("manufacturer", manufacturer);
                payload.put("file", file);

                formattedPayloadList.add(payload);

            } catch (Exception e) {
                System.out.println("❌ Error preparing entry: " + entry);
                e.printStackTrace();
                logger.error("❌ Error preparing entry: {}", entry, e);
            }
        }

        // Convert entire list to JSON array
        String payloadJson = gson.toJson(formattedPayloadList);
 //       System.out.println("📝 Payload JSON Array:\n" + payloadJson);
 //       logger.info("📝 Payload JSON Array:\n{}", payloadJson);

        // Send POST request
        try {
            Response response = given()
                    .header("Content-Type", "application/json")
                    .header("Authorization", token)
                    .body(payloadJson)
                    .when()
                    .post("/api/v2/regulation/safety-data-sheet")
                    .then()
                    .extract()
                    .response();

 //           System.out.println("📤 SDS Post HTTP Status: " + response.getStatusCode());
 ////           System.out.println("📤 SDS Post Response Body:\n" + response.asPrettyString());
 //           System.out.println("*****************************************************************************************************************");

            logger.info("📤 SDS Post HTTP Status: {}", response.getStatusCode());
            logger.info("📤 SDS Post Response Body:\n{}", response.asPrettyString());
            logger.info("*****************************************************************************************************************");

        } catch (Exception e) {
            System.out.println("❌ Error posting SDS payload array");
            e.printStackTrace();
            logger.error("❌ Error posting SDS payload array", e);
        }
    }
}
