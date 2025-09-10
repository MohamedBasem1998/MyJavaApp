package com.example.demo.controller;

import com.example.demo.model.AccountStatement;
import com.example.demo.service.AccountStatementService;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/statements")
public class AccountStatementController {

    private final AccountStatementService accountStatementService;

    public AccountStatementController(AccountStatementService accountStatementService) {
        this.accountStatementService = accountStatementService;
    }

    @GetMapping("/{accountId}")
    public ResponseEntity<byte[]> getAccountStatement(
            @PathVariable Long accountId,
            @RequestParam(defaultValue = "pdf") String fileType) throws Exception {

        List<AccountStatement> statements = accountStatementService.getAccountStatement(accountId);
        byte[] fileData = accountStatementService.generateFile(statements, fileType);

        String fileName = "account-statement-" + accountId + "." + fileType.toLowerCase();

        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileName);

        if (fileType.equalsIgnoreCase("pdf")) {
            headers.setContentType(MediaType.APPLICATION_PDF);
        } else if (fileType.equalsIgnoreCase("csv")) {
            headers.setContentType(MediaType.TEXT_PLAIN);
        } else if (fileType.equalsIgnoreCase("xlsx")) {
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        } else {
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        }

        return ResponseEntity.ok()
                .headers(headers)
                .body(fileData);
    }
}
