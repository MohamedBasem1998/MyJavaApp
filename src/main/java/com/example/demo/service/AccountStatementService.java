package com.example.demo.service;

import com.example.demo.model.AccountStatement;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.List;

@Service
public class AccountStatementService {
    public List<AccountStatement> getAccountStatement(Long accountId) {
        // Mocked data
        List<AccountStatement> statements = new ArrayList<>();
        statements.add(new AccountStatement(accountId, LocalDate.now().minusDays(3), "Deposit", BigDecimal.valueOf(1500.00)));
        statements.add(new AccountStatement(accountId, LocalDate.now().minusDays(2), "ATM Withdrawal", BigDecimal.valueOf(-500.00)));
        statements.add(new AccountStatement(accountId, LocalDate.now().minusDays(1), "POS Purchase", BigDecimal.valueOf(-200.00)));
        return statements;
    }

    public byte[] generateFile(List<AccountStatement> statements, String fileType) throws Exception {
        switch (fileType.toLowerCase()) {
            case "pdf":
                return generatePdf(statements);
            case "csv":
                return generateCsv(statements);
            case "xlsx":
                return generateExcel(statements);
            default:
                throw new IllegalArgumentException("Unsupported file type: " + fileType);
        }
    }

    private byte[] generatePdf(List<AccountStatement> statements) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document();
        PdfWriter.getInstance(document, out);
        document.open();
        document.add(new Paragraph("Account Statement"));

        PdfPTable table = new PdfPTable(3);
        table.addCell("Date");
        table.addCell("Description");
        table.addCell("Amount");

        for (AccountStatement stmt : statements) {
            table.addCell(stmt.getDate().toString());
            table.addCell(stmt.getDescription());
            table.addCell(stmt.getAmount().toString());
        }
        document.add(table);
        document.close();
        return out.toByteArray();
    }

    private byte[] generateCsv(List<AccountStatement> statements) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintWriter writer = new PrintWriter(out);
        writer.println("Date,Description,Amount");
        for (AccountStatement stmt : statements) {
            writer.printf("%s,%s,%s%n",
                    stmt.getDate(), stmt.getDescription(), stmt.getAmount());
        }
        writer.flush();
        return out.toByteArray();
    }

    private byte[] generateExcel(List<AccountStatement> statements) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Statement");

        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("Date");
        header.createCell(1).setCellValue("Description");
        header.createCell(2).setCellValue("Amount");

        int rowIdx = 1;
        for (AccountStatement stmt : statements) {
            Row row = sheet.createRow(rowIdx++);
            row.createCell(0).setCellValue(stmt.getDate().toString());
            row.createCell(1).setCellValue(stmt.getDescription());
            row.createCell(2).setCellValue(stmt.getAmount().doubleValue());
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        workbook.write(out);
        workbook.close();
        return out.toByteArray();
    }
}
