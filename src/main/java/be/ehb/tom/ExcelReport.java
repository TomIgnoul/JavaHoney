package be.ehb.tom;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;
import java.io.IOException;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;

public class ExcelReport {
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneId.of("Europe/Brussels"));

    public static void write(List<LoginAttempt> attempts, String fileName) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Attempts");

            // 1. header row: Time, IP, Username, Password, Score, Crack time
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("Time");
            header.createCell(1).setCellValue("IP");
            header.createCell(2).setCellValue("Username");
            header.createCell(3).setCellValue("Password");
            header.createCell(4).setCellValue("Score");
            header.createCell(5).setCellValue("Crack Time");

            int rowNr = 1;
            for (LoginAttempt attempt : attempts) {
                Row row = sheet.createRow(rowNr++);
                // 2. six cells, one per field of attempt
                row.createCell(0).setCellValue(TIME_FORMAT.format(attempt.time()));
                row.createCell(1).setCellValue(attempt.ip());
                row.createCell(2).setCellValue(attempt.username());
                row.createCell(3).setCellValue(attempt.password());
                row.createCell(4).setCellValue(attempt.score());
                row.createCell(5).setCellValue(attempt.crackTime());
            }

            try (FileOutputStream out = new FileOutputStream(fileName)) {
                workbook.write(out);
            }
        }
    }
}
