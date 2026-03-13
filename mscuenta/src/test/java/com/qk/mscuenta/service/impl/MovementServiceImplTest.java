package com.qk.mscuenta.service.impl;

import com.qk.mscuenta.dto.MovementDto;
import com.qk.mscuenta.dto.globals.SuccessResponse;
import com.qk.mscuenta.entity.Account;
import com.qk.mscuenta.entity.Movement;
import com.qk.mscuenta.exception.InsufficientFoundsException;
import com.qk.mscuenta.exception.ResourceNotFoundException;
import com.qk.mscuenta.repository.AccountRepository;
import com.qk.mscuenta.repository.MovementRepository;
import com.qk.mscuenta.util.StaticMethods;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MovementServiceImplTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private MovementRepository movementRepository;

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private HashOperations<String, Object, Object> hashOperations;

    @InjectMocks
    private MovementServiceImpl movementService;

    @Test
    @DisplayName("registerMovement: Should throw error if SAVINGS account and insufficient funds")
    void registerMovement_InsufficientFunds() {
        String accNumber = "123456";
        Integer clientId = 1;

        MovementDto dto = new MovementDto(null, null, "WITHDRAWAL", new BigDecimal("-500.00"), null, accNumber);

        Account account = new Account();
        account.setAccountNumber(accNumber);
        account.setAccountType("SAVINGS");
        account.setBalance(new BigDecimal("100.00"));
        account.setStatus(true);
        account.setClientId(clientId);

        when(accountRepository.findAccountByAccountNumber(accNumber)).thenReturn(Optional.of(account));
        when(redisTemplate.opsForHash()).thenReturn(hashOperations);
        when(hashOperations.get("clients", String.valueOf(clientId))).thenReturn("{json_client}");

        InsufficientFoundsException exception = assertThrows(InsufficientFoundsException.class, ()
                -> movementService.registerMovement(dto));

        assertTrue(exception.getMessage().contains("Insufficient funds"));
        verify(accountRepository, never()).save(any());
        verify(movementRepository, never()).save(any());
    }

    @Test
    @DisplayName("registerMovement: Should perform deposit, update balance and save movement")
    void registerMovement_Deposit_Success() {
        try (MockedStatic<StaticMethods> staticMock = mockStatic(StaticMethods.class)) {
            // ARRANGE
            String accNumber = "999999";
            Integer clientId = 5;
            BigDecimal initialBalance = new BigDecimal("200.00");
            BigDecimal depositValue = new BigDecimal("100.00");
            BigDecimal expectedValue = new BigDecimal("300.00");

            MovementDto dtoInput = new MovementDto(null, null, null, depositValue, null, accNumber);

            Account account = new Account();
            account.setAccountNumber(accNumber);
            account.setAccountType("CHECKING");
            account.setBalance(initialBalance);
            account.setStatus(true);
            account.setClientId(clientId);

            when(accountRepository.findAccountByAccountNumber(accNumber)).thenReturn(Optional.of(account));
            when(redisTemplate.opsForHash()).thenReturn(hashOperations);
            when(hashOperations.get("clients", String.valueOf(clientId))).thenReturn("exists");

            when(movementRepository.save(any(Movement.class))).thenAnswer(i -> i.getArguments()[0]);

            MovementDto dtoResponse = new MovementDto(1, null, "DEPOSIT", depositValue, expectedValue, accNumber);
            staticMock.when(() -> StaticMethods.movementEntityToDto(any(Movement.class))).thenReturn(dtoResponse);

            SuccessResponse response = movementService.registerMovement(dtoInput);

            assertNotNull(response);

            assertEquals(expectedValue, account.getBalance());
            verify(accountRepository).save(account);

            ArgumentCaptor<Movement> movementCaptor = ArgumentCaptor.forClass(Movement.class);
            verify(movementRepository).save(movementCaptor.capture());

            Movement savedMovement = movementCaptor.getValue();
            assertEquals("DEPOSIT", savedMovement.getMovementType()); // Changed to English
            assertNotNull(savedMovement.getDate());
        }
    }

    @Test
    @DisplayName("registerMovement: Should fail if client does not exist in Redis")
    void registerMovement_ClientNotFoundInRedis() {
        String accNumber = "5555";
        Integer clientId = 99;
        MovementDto dto = new MovementDto(null, null, "DEPOSIT", BigDecimal.TEN, null, accNumber);

        Account account = new Account();
        account.setAccountNumber(accNumber);
        account.setStatus(true);
        account.setClientId(clientId);

        when(accountRepository.findAccountByAccountNumber(accNumber)).thenReturn(Optional.of(account));
        when(redisTemplate.opsForHash()).thenReturn(hashOperations);

        when(hashOperations.get("clients", String.valueOf(clientId))).thenReturn(null);

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, ()
                -> movementService.registerMovement(dto));

        assertTrue(ex.getMessage().contains("Client with ID: " + clientId + " does not exist"));
        verify(accountRepository, never()).save(any());
    }
}
