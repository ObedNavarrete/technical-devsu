package com.qk.mscuenta.service;

import com.qk.mscuenta.dto.AccountDto;
import com.qk.mscuenta.dto.globals.SuccessResponse;

public interface AccountCommandService {
    SuccessResponse createAccount(AccountDto accountDto);
    SuccessResponse changeAccountStatus(String accountNumber, Boolean status);
}
