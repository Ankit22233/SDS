package sdsUploader;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import static io.restassured.RestAssured.given;

public class FileUploader {

    public static Map<String, String> uploadFile(File file, String token) {
        RestAssured.baseURI = "https://uat.cciapp.net";

        System.out.println("📤 Uploading file: " + file.getName());

        Response response = given()
                .header("Authorization", token) // pass token dynamically
                .multiPart("file", file)
                .when()
                .post("/api/v2/upload/single")
                .then()
                .extract().response();

        Map<String, String> fileData = new HashMap<>();
        if (response.jsonPath().getBoolean("success")) {
            fileData.put("fileUrl", response.jsonPath().getString("data.fileUrl"));
            fileData.put("fileKey", response.jsonPath().getString("data.fileKey"));
            fileData.put("fileName", response.jsonPath().getString("data.fileName"));
            fileData.put("fileType", "pdf");
       //     System.out.println("✅ File uploaded successfully: " + file.getName() + " -> " + fileData.get("fileUrl"));
        } else {
            System.out.println("❌ File upload failed: " + file.getName());
            System.out.println(response.asPrettyString());
        }

        return fileData;
    }
}
