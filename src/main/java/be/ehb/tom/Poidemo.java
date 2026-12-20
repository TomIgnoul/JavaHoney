package be.ehb.tom;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;
import java.io.IOException;

public class Poidemo {
    static void main() throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Attempts");

            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("Username");
            header.createCell(1).setCellValue("Password");
            Row row1 = sheet.createRow(1);
            row1.createCell(0).setCellValue("admin");
            row1.createCell(1).setCellValue("12345");

            try (FileOutputStream out = new FileOutputStream("demo.xlsx")) {
                workbook.write(out);
            }
        }
    }
}
