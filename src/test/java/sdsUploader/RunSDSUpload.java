package sdsUploader;

import java.io.File;
import java.util.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RunSDSUpload {

    public static void main(String[] args) {

        // --- Parse row range first ---
        int startRow = args.length > 0 ? Integer.parseInt(args[0]) : 2;
        int endRow = args.length > 1 ? Integer.parseInt(args[1]) : 3;

        // --- Set system property BEFORE logger initialization ---
        System.setProperty("logFileSuffix", "rows_" + startRow + "_to_" + endRow);

        // --- Ensure log folder exists ---
        File logDir = new File("log");
        if (!logDir.exists()) {
            boolean created = logDir.mkdir();
            String msg = created ? "🔹 Created log folder: " + logDir.getAbsolutePath()
                                 : "⚠️ Failed to create log folder: " + logDir.getAbsolutePath();
            System.out.println(msg);
        }

        // ✅ Initialize logger AFTER setting system property
        Logger logger = LoggerFactory.getLogger(RunSDSUpload.class);

        // --- Paths and token ---
        String excelPath = "C:\\Users\\ankitk_shjintl\\SDS\\MASTER DIRECTORY.xlsx";
        String downloadDir = "C:\\Users\\ankitk_shjintl\\SDS\\Temp\\";
        String token = "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpZCI6IjY3YTIwMDY5ZTk0YWE4NWExMGMxODdmNSIsInBlcm1pc3Npb24iOiJBZG1pbiIsImFjY2VzcyI6IkludGVybmFsIiwiaWF0IjoxNzYxMTE2Mjg5LCJleHAiOjE3NjExNDUwODl9.XSbdhQ8SEw9xnbChlCYhLuxEtnFGMwrlbKwMd9h5Uns";

        String startMsg = "🔹 Processing Excel rows " + startRow + " to " + endRow;
        logger.info(startMsg);

        // --- Read Excel Sheet ---
        List<Map<String, String>> sheetData = ExcelReader.readSheet(excelPath, startRow, endRow);

        for (Map<String, String> row : sheetData) {
            String rowNumber = row.get("rowNumber");
            String manufacturer = row.get("manufacturer");
            String productName = row.get("productName");
            String fileLink = row.get("fileLink");

            String rowMsg = "\n🔹 Processing row " + rowNumber + ": " + manufacturer + " - " + productName;
            logger.info(rowMsg);

            // 1️⃣ Download file
            File downloadedFile = FileDownloader.download(fileLink, downloadDir, fileLink, fileLink, fileLink);
            if (downloadedFile == null) {
                String failMsg = "⚠️ Download failed for row " + rowNumber;
                System.out.println(failMsg);
                logger.warn(failMsg);
                continue;
            }

            // 2️⃣ Upload file
            Map<String, String> fileData = FileUploader.uploadFile(downloadedFile, token);
            if (fileData.isEmpty()) {
                String failMsg = "⚠️ Upload failed for row " + rowNumber;
                System.out.println(failMsg);
                logger.warn(failMsg);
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
            if (downloadedFile.exists()) {
                boolean deleted = downloadedFile.delete();
                if (deleted) {
                    logger.info("🗑️ Deleted temp file: {}", downloadedFile.getName());
                }
            }
        }

        String doneMsg = "\n✅ SDS processing complete.";
        System.out.println(doneMsg);
        logger.info(doneMsg);
    }
}
