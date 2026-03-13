package com.qk.mscuenta.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.qk.mscuenta.dto.AccountDto;
import com.qk.mscuenta.dto.MovementDto;
import com.qk.mscuenta.dto.globals.SuccessResponse;
import com.qk.mscuenta.entity.Account;
import com.qk.mscuenta.entity.Movement;
import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.Map;
import java.util.Random;

public class StaticMethods {
    private static final ObjectMapper mapper = new ObjectMapper();
    private static final Random RANDOM = new Random();

    private StaticMethods() {
        throw new IllegalStateException("Utility class");
    }

    public static String generateAccountNumber() {
        StringBuilder accountNumber = new StringBuilder();
        for (int i = 0; i < 10; i++) {
            int digit = RANDOM.nextInt() * 10;
            accountNumber.append(digit);
        }
        return accountNumber.toString();
    }

    public static ResponseEntity<SuccessResponse> createdWithLocation(Object resourceId, SuccessResponse successResponse) {
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(resourceId)
                .toUri();
        return ResponseEntity.created(location).body(successResponse);
    }

    public static Map<String, Object> convert(String json) {
        try {
            return mapper.readValue(json, new TypeReference<>() {
            });
        } catch (Exception e) {
            throw new RuntimeException("Error reading JSON string", e);
        }
    }

    public static MovementDto movementEntityToDto(Movement movement) {
        return new MovementDto(
                movement.getId(),
                movement.getDate(),
                movement.getMovementType(),
                movement.getAmount(),
                movement.getBalance(),
                movement.getAccount() != null ? movement.getAccount().getAccountNumber() : null
        );
    }

    public static AccountDto accountEntityToDto(Account account) {
        return new AccountDto(
                account.getAccountNumber(),
                account.getAccountType(),
                account.getBalance(),
                account.getStatus(),
                account.getClientId()
        );
    }

    public static Account accountDtoToEntity(AccountDto accountDto) {
        return Account.builder()
                .accountNumber(accountDto.accountNumber())
                .accountType(accountDto.accountType())
                .balance(accountDto.balance())
                .status(accountDto.status())
                .clientId(accountDto.clientId())
                .build();
    }
}
