package com.qk.mscuenta.controller;

import com.qk.mscuenta.dto.globals.SuccessResponse;
import com.qk.mscuenta.service.MovementReportingService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/reportes")
public class ReportController {
    private final MovementReportingService movementReportingService;

    public ReportController(MovementReportingService movementReportingService) {
        this.movementReportingService = movementReportingService;
    }

    @GetMapping
    public ResponseEntity<SuccessResponse> buildReport(
            @RequestParam Integer clientId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate
    ) {
        return ResponseEntity.ok(movementReportingService.buildMovementsReportByParams(clientId, startDate, endDate));
    }
}
