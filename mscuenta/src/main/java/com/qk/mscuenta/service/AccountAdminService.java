package com.qk.mscuenta.service;

import com.qk.mscuenta.dto.globals.SuccessResponse;

public interface AccountAdminService {
    SuccessResponse deleteAccount(String accountNumber);
    SuccessResponse disableAllAccountsByClientId(Integer clientId);
}
