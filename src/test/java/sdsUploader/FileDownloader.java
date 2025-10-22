package sdsUploader;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.*;

public class FileDownloader {

    public static File download(String fileUrl, String downloadDir, String rowNumber, String manufacturer, String productName) {
        try {
            // ✅ Convert Google Drive "view" link to direct download
            if (fileUrl.contains("drive.google.com")) {
                String fileId = extractDriveFileId(fileUrl);
                if (!fileId.isEmpty()) {
                    fileUrl = "https://drive.google.com/uc?export=download&id=" + fileId;
                }
            }

            URL url = new URL(fileUrl);
            String fileName = Paths.get(url.getPath()).getFileName().toString();

            // Handle query params in filename
            if (fileName.contains("uc")) {
                fileName = fileName + ".pdf";
            }

            File outFile = new File(downloadDir + File.separator + fileName);

            // Open connection
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestProperty("User-Agent", "Mozilla/5.0"); // avoid 403
            conn.connect();

            try (InputStream in = conn.getInputStream()) {
                Files.copy(in, outFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }

       //     System.out.println("📥 Downloaded row " + rowNumber + ": " + manufacturer + " - " + productName + " → " + fileName);
            return outFile;

        } catch (Exception e) {
            System.out.println("❌ Failed to download row " + rowNumber + ": " + manufacturer + " - " + productName + " → " + fileUrl);
            e.printStackTrace();
            return null;
        }
    }

    // Extracts the Google Drive file ID from any typical share link
    private static String extractDriveFileId(String url) {
        try {
            if (url.contains("/d/")) {
                return url.split("/d/")[1].split("/")[0];
            } else if (url.contains("id=")) {
                return url.split("id=")[1].split("&")[0];
            } else {
                return "";
            }
        } catch (Exception e) {
            return "";
        }
    }
}
