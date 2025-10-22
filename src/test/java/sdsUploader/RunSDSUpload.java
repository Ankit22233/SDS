package sdsUploader;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RunSDSUpload {

    public static void main(String[] args) {

        try { ///SDS_Automation
        	   String projectDir = System.getProperty("user.dir");

               // --- Config file path relative to project ---
               String configPath = projectDir + "/src/test/resources/config.properties";

            // --- Load config ---
            Properties config = new Properties();
            FileInputStream fis = new FileInputStream(configPath);
            config.load(fis);

            // --- Fetch data from config ---
            int startRow = Integer.parseInt(config.getProperty("startRow", "60"));
            int endRow = Integer.parseInt(config.getProperty("endRow", "65"));
            String token = config.getProperty("token");
            String excelPath = config.getProperty("excelPath");
            String downloadDir = config.getProperty("downloadDir");

            // --- Set log file suffix BEFORE logger initialization ---
            System.setProperty("logFileSuffix", "rows_" + startRow + "_to_" + endRow);

            // --- Ensure log folder exists ---
            File logDir = new File("log");
            if (!logDir.exists()) {
                boolean created = logDir.mkdir();
                String msg = created ? "🔹 Created log folder: " + logDir.getAbsolutePath()
                                     : "⚠️ Failed to create log folder: " + logDir.getAbsolutePath();
                System.out.println(msg);
            }

            // --- Initialize logger AFTER setting system property ---
            Logger logger = LoggerFactory.getLogger(RunSDSUpload.class);

            logger.info("🔹 Processing Excel rows {} to {}", startRow, endRow);

            // --- Read Excel Sheet ---
            List<Map<String, String>> sheetData = ExcelReader.readSheet(excelPath, startRow, endRow);

            for (Map<String, String> row : sheetData) {
                String rowNumber = row.get("rowNumber");
                String manufacturer = row.get("manufacturer");
                String productName = row.get("productName");
                String fileLink = row.get("fileLink");

                logger.info("\n🔹 Processing row {}: {} - {}", rowNumber, manufacturer, productName);

                // 1️⃣ Download file
                File downloadedFile = FileDownloader.download(fileLink, downloadDir, fileLink, fileLink, fileLink);
                if (downloadedFile == null) {
                    logger.warn("⚠️ Download failed for row {}", rowNumber);
                    continue;
                }

                // 2️⃣ Upload file
                Map<String, String> fileData = FileUploader.uploadFile(downloadedFile, token);
                if (fileData.isEmpty()) {
                    logger.warn("⚠️ Upload failed for row {}", rowNumber);
                    continue;
                }

                // 3️⃣ Prepare payload
                Map<String, Object> entry = new HashMap<>();
                entry.put("manufacturer", manufacturer);
                entry.put("productName", productName);
                entry.put("file", fileData);

                // 4️⃣ Post one file at a time
                List<Map<String, Object>> singlePayloadList = new ArrayList<>();
                singlePayloadList.add(entry);
                SDSPoster.postSDS(singlePayloadList, token);

                // 5️⃣ Delete temp file
                if (downloadedFile.exists() && downloadedFile.delete()) {
                    logger.info("🗑️ Deleted temp file: {}", downloadedFile.getName());
                }
            }

            logger.info("\n✅ SDS processing complete.");

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("⚠️ Failed to load config or process SDS files.");
        }
    }
}
