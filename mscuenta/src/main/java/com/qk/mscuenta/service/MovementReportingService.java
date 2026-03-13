package com.qk.mscuenta.service;

import com.qk.mscuenta.dto.globals.SuccessResponse;

import java.time.LocalDateTime;

public interface MovementReportingService {
    SuccessResponse buildMovementsReportByParams(Integer clientId, LocalDateTime start, LocalDateTime end);
}
