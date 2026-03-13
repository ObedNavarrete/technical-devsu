package com.qk.mscuenta.service;

import com.qk.mscuenta.dto.globals.SuccessResponse;

public interface AccountQueryService {
    SuccessResponse getAccountByAccountNumber(String accountNumber);
    SuccessResponse getAllAccounts();
}
