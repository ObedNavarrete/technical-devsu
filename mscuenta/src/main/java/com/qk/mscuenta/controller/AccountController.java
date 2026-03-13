package com.qk.mscuenta.controller;

import com.qk.mscuenta.dto.AccountDto;
import com.qk.mscuenta.dto.globals.SuccessResponse;
import com.qk.mscuenta.service.AccountAdminService;
import com.qk.mscuenta.service.AccountCommandService;
import com.qk.mscuenta.service.AccountQueryService;
import com.qk.mscuenta.util.StaticMethods;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/cuentas")
public class AccountController {
    private final AccountQueryService accountQueryService;
    private final AccountCommandService accountCommandService;
    private final AccountAdminService accountAdminService;

    public AccountController(AccountQueryService accountQueryService, AccountCommandService accountCommandService, AccountAdminService accountAdminService) {
        this.accountQueryService = accountQueryService;
        this.accountCommandService = accountCommandService;
        this.accountAdminService = accountAdminService;
    }

    @PostMapping
    public ResponseEntity<SuccessResponse> createAccount(
            @RequestBody AccountDto accountDto
    ) {
        return StaticMethods.createdWithLocation(
                "", accountCommandService.createAccount(accountDto));
    }

    @PatchMapping
    public ResponseEntity<SuccessResponse> changeAccountStatus(
            @RequestParam String accountNumber,
            @RequestParam Boolean newStatus) {
        return ResponseEntity.ok(accountCommandService.changeAccountStatus(accountNumber, newStatus));
    }

    @GetMapping
    public ResponseEntity<SuccessResponse> getAllAccounts() {
        return ResponseEntity.ok(accountQueryService.getAllAccounts());
    }

    @GetMapping(params = "accountNumber")
    public ResponseEntity<SuccessResponse> getAccountByAccountNumber(
            @RequestParam String accountNumber) {
        return ResponseEntity.ok(accountQueryService.getAccountByAccountNumber(accountNumber));
    }

    @DeleteMapping("/disableByClientId")
    public ResponseEntity<SuccessResponse> disableAllAccountsByClientId(
            @RequestParam Integer clientId) {
        return ResponseEntity.ok(accountAdminService.disableAllAccountsByClientId(clientId));
    }

    @DeleteMapping
    public ResponseEntity<SuccessResponse> deleteAccountByAccountNumber(
            @RequestParam String accountNumber) {
        return ResponseEntity.ok(accountAdminService.deleteAccount(accountNumber));
    }
}
