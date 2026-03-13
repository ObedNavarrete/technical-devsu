package com.qk.mscuenta.service.impl;

import com.qk.mscuenta.dto.AccountDto;
import com.qk.mscuenta.dto.globals.SuccessResponse;
import com.qk.mscuenta.entity.Account;
import com.qk.mscuenta.exception.ResourceNotFoundException;
import com.qk.mscuenta.repository.AccountRepository;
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
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountServiceImplTest {
    private static final String AHORRO_STR = "AHORRO";

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private HashOperations<String, Object, Object> hashOperations;

    @InjectMocks
    private AccountServiceImpl accountService;

    @Test
    @DisplayName("createAccount: Debe crear cuenta con saldo 0, estado true y validar cliente en Redis")
    void createAccount_Success() {
        try (MockedStatic<StaticMethods> staticMock = mockStatic(StaticMethods.class)) {
            Integer clientId = 10;
            String generatedAccNumber = "44445555";
            AccountDto inputDto = new AccountDto(null, AHORRO_STR, BigDecimal.ZERO, true, clientId);

            when(redisTemplate.opsForHash()).thenReturn(hashOperations);
            when(hashOperations.get("clients", String.valueOf(clientId))).thenReturn("exist");

            staticMock.when(StaticMethods::generateAccountNumber).thenReturn(generatedAccNumber);

            Account accountEntity = new Account();
            accountEntity.setClientId(clientId);
            staticMock.when(() -> StaticMethods.accountDtoToEntity(inputDto)).thenReturn(accountEntity);

            AccountDto responseDto = new AccountDto(generatedAccNumber, AHORRO_STR, BigDecimal.ZERO, true, clientId);
            staticMock.when(() -> StaticMethods.accountEntityToDto(any(Account.class))).thenReturn(responseDto);

            when(accountRepository.save(any(Account.class))).thenAnswer(i
                    -> i.getArguments()[0]);

            SuccessResponse response = accountService.createAccount(inputDto);

            assertNotNull(response);

            ArgumentCaptor<Account> accountCaptor = ArgumentCaptor.forClass(Account.class);
            verify(accountRepository).save(accountCaptor.capture());
            Account savedAccount = accountCaptor.getValue();

            assertEquals(generatedAccNumber, savedAccount.getAccountNumber());
            assertEquals(BigDecimal.ZERO, savedAccount.getBalance());
            assertTrue(savedAccount.getStatus());
        }
    }

    @Test
    @DisplayName("createAccount: Debe lanzar excepción si el cliente no existe en Redis")
    void createAccount_ClientNotFound() {
        try (MockedStatic<StaticMethods> staticMock = mockStatic(StaticMethods.class)) {
            Integer clientId = 99;
            AccountDto inputDto = new AccountDto(null, AHORRO_STR, null, null, clientId);

            when(redisTemplate.opsForHash()).thenReturn(hashOperations);
            when(hashOperations.get("clients", String.valueOf(clientId))).thenReturn(null);

            staticMock.when(StaticMethods::generateAccountNumber).thenReturn("123");

            ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> accountService.createAccount(inputDto));

            assertEquals("The client with ID: " + clientId + " does not exist", ex.getMessage());
            verify(accountRepository, never()).save(any());
        }
    }

    @Test
    @DisplayName("disableAllAccountsByClientId: Debe poner status=false a todas las cuentas del cliente")
    void disableAllAccountsByClientId_Success() {
        Integer clientId = 5;

        Account acc1 = new Account();
        acc1.setAccountNumber("111");
        acc1.setStatus(true);

        Account acc2 = new Account();
        acc2.setAccountNumber("222");
        acc2.setStatus(true);

        List<Account> accounts = Arrays.asList(acc1, acc2);

        when(accountRepository.existsByClientId(clientId)).thenReturn(true);
        when(accountRepository.findAllByClientId(clientId)).thenReturn(accounts);

        SuccessResponse response = accountService.disableAllAccountsByClientId(clientId);

        verify(accountRepository, times(2)).save(any(Account.class));

        assertFalse(acc1.getStatus(), "La cuenta 1 debería estar desactivada");
        assertFalse(acc2.getStatus(), "La cuenta 2 debería estar desactivada");

        assertTrue(response.data().toString().contains("deactivated successfully"));
    }

    @Test
    @DisplayName("changeAccountStatus: Debe lanzar RuntimeException si la cuenta no existe")
    void changeAccountStatus_NotFound() {
        String accNumber = "INVALID";
        when(accountRepository.findById(accNumber)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, ()
                -> accountService.changeAccountStatus(accNumber, false));

        assertTrue(ex.getMessage().contains("does not exist"));
        verify(accountRepository, never()).save(any());
    }

    @Test
    @DisplayName("deleteAccount: Debe marcar status false y llamar a delete")
    void deleteAccount_Success() {
        String accNumber = "TO_DELETE";
        Account account = new Account();
        account.setAccountNumber(accNumber);
        account.setStatus(true);

        when(accountRepository.findById(accNumber)).thenReturn(Optional.of(account));

        accountService.deleteAccount(accNumber);

        assertFalse(account.getStatus());
        verify(accountRepository).delete(account);
    }
}