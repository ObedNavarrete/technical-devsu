package com.qk.mscuenta.controller;

import com.qk.mscuenta.dto.MovementDto;
import com.qk.mscuenta.dto.globals.SuccessResponse;
import com.qk.mscuenta.service.MovementTransactionalService;
import com.qk.mscuenta.service.impl.MovementServiceImpl;
import com.qk.mscuenta.util.StaticMethods;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/movimientos")
public class MovementsController {
    private final MovementTransactionalService movementTransactionalService;
    private final MovementServiceImpl movementService;

    public MovementsController(
            MovementTransactionalService movementTransactionalService,
            MovementServiceImpl movementService) {
        this.movementTransactionalService = movementTransactionalService;
        this.movementService = movementService;
    }

    @PostMapping
    public ResponseEntity<SuccessResponse> insertMovement(@RequestBody MovementDto movementDTO) {
        return StaticMethods.createdWithLocation(
                "", movementTransactionalService.registerMovement(movementDTO));
    }

    @GetMapping
    public ResponseEntity<SuccessResponse> getAllMovements() {
        return ResponseEntity.ok(movementService.getAllMovements());
    }
}
