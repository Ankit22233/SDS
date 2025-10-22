package sdsUploader;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.FileInputStream;
import java.util.*;

public class ExcelReader {

    private static String getCellValueAsString(Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING: return cell.getStringCellValue().trim();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) return cell.getDateCellValue().toString();
                double value = cell.getNumericCellValue();
                return (value == Math.floor(value)) ? String.valueOf((long) value) : String.valueOf(value);
            case BOOLEAN: return String.valueOf(cell.getBooleanCellValue());
            case FORMULA: return cell.getCellFormula();
            default: return "";
        }
    }

    public static List<Map<String, String>> readSheet(String filePath, int startRow, int endRow) {
        List<Map<String, String>> dataList = new ArrayList<>();
        try (FileInputStream fis = new FileInputStream(filePath); Workbook workbook = new XSSFWorkbook(fis)) {
            Sheet sheet = workbook.getSheetAt(0);
            if (endRow > sheet.getLastRowNum()) endRow = sheet.getLastRowNum();

            for (int i = startRow-1; i <= endRow-1; i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                String manufacturer = getCellValueAsString(row.getCell(0));
                String productName = getCellValueAsString(row.getCell(1));
                String fileLink = getCellValueAsString(row.getCell(3));

                if (manufacturer.isEmpty() && productName.isEmpty() && fileLink.isEmpty()) continue;

                Map<String, String> data = new HashMap<>();
                data.put("rowNumber", String.valueOf(row.getRowNum() + 1));
                data.put("manufacturer", manufacturer);
                data.put("productName", productName);
                data.put("fileLink", fileLink);

             //   System.out.println("📖 Excel row " + (row.getRowNum() + 1) + " read: " + manufacturer + " - " + productName);

                dataList.add(data);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return dataList;
    }
}
