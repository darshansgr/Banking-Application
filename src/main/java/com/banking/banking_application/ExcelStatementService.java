package com.banking.banking_application;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;

@Service
public class ExcelStatementService {

    private final TransactionHistoryRepository transactionHistoryRepository;
    private final MessageSource messageSource;

    public ExcelStatementService(
            TransactionHistoryRepository transactionHistoryRepository,
            MessageSource messageSource) {
        this.transactionHistoryRepository = transactionHistoryRepository;
        this.messageSource = messageSource;
    }

    public byte[] generateExcel(int userId, String lang) throws IOException {
        List<TransactionHistory> transactions =
                transactionHistoryRepository.findByUserIdOrderByCreatedAtDesc(userId);

        Locale locale = Locale.forLanguageTag(lang);
        Workbook workbook = new XSSFWorkbook();
        CellStyle rightAlignStyle = workbook.createCellStyle();
        rightAlignStyle.setAlignment(HorizontalAlignment.RIGHT);

        String sheetName = messageSource.getMessage("excel.sheetName", null, locale);
        String typeHeader = messageSource.getMessage("excel.type", null, locale);
        String amountHeader = messageSource.getMessage("excel.amount", null, locale);
        String balanceHeader = messageSource.getMessage("excel.balance", null, locale);
        String dateHeader = messageSource.getMessage("excel.dateTime", null, locale);

        Sheet sheet = workbook.createSheet(sheetName);
        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue(typeHeader);
        header.createCell(1).setCellValue(amountHeader);
        header.createCell(2).setCellValue(balanceHeader);
        header.createCell(3).setCellValue(dateHeader);

        int rowNumber = 1;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm", locale);

        for (TransactionHistory transaction : transactions) {
            Row row = sheet.createRow(rowNumber++);
            String type = transaction.getType();

            if ("DEPOSIT".equals(type)) {
                type = messageSource.getMessage("transaction.deposit", null, locale);
            } else if ("WITHDRAW".equals(type)) {
                type = messageSource.getMessage("transaction.withdraw", null, locale);
            }

            row.createCell(0).setCellValue(type);

            Cell amountCell = row.createCell(1);
            amountCell.setCellValue(String.format(locale, "₹%.2f", transaction.getAmount()));
            amountCell.setCellStyle(rightAlignStyle);

            Cell balanceCell = row.createCell(2);
            balanceCell.setCellValue(String.format(locale, "₹%.2f", transaction.getBalance()));
            balanceCell.setCellStyle(rightAlignStyle);

            if (transaction.getCreatedAt() != null) {
                row.createCell(3).setCellValue(transaction.getCreatedAt().format(formatter));
            } else {
                row.createCell(3).setCellValue(
                        messageSource.getMessage("common.notAvailable", null, locale));
            }
        }

        sheet.setColumnWidth(0, 20 * 256);
        sheet.setColumnWidth(1, 15 * 256);
        sheet.setColumnWidth(2, 15 * 256);
        sheet.setColumnWidth(3, 25 * 256);

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();

        return outputStream.toByteArray();
    }
}