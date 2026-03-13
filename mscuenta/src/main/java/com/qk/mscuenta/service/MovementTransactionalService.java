package com.qk.mscuenta.service;

import com.qk.mscuenta.dto.MovementDto;
import com.qk.mscuenta.dto.globals.SuccessResponse;

public interface MovementTransactionalService {
    SuccessResponse registerMovement(MovementDto movementDTO);
}
