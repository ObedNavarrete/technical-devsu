package com.qk.mscuenta.service.impl;

import com.qk.mscuenta.dto.AccountDto;
import com.qk.mscuenta.dto.globals.SuccessResponse;
import com.qk.mscuenta.entity.Account;
import com.qk.mscuenta.exception.AccountNotFoundException;
import com.qk.mscuenta.exception.InvalidOperationException;
import com.qk.mscuenta.exception.ResourceNotFoundException;
import com.qk.mscuenta.repository.AccountRepository;
import com.qk.mscuenta.service.AccountAdminService;
import com.qk.mscuenta.service.AccountCommandService;
import com.qk.mscuenta.service.AccountQueryService;
import com.qk.mscuenta.util.StaticMethods;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static com.qk.mscuenta.util.StaticMethods.accountEntityToDto;

@Service
@Transactional(readOnly = true)
public class AccountServiceImpl implements AccountQueryService, AccountCommandService, AccountAdminService {
    private final Logger logger = LoggerFactory.getLogger(AccountServiceImpl.class);

    private final AccountRepository accountRepository;
    private final RedisTemplate<String, Object> redisTemplate;

    public AccountServiceImpl(AccountRepository accountRepository, RedisTemplate<String, Object> redisTemplate) {
        this.accountRepository = accountRepository;
        this.redisTemplate = redisTemplate;
    }

    @Override
    @Transactional
    public SuccessResponse createAccount(AccountDto accountDto) {
        logger.info("Creating account for clientId: {}", accountDto.clientId());
        Integer clientId = accountDto.clientId();
        String accountNumber = StaticMethods.generateAccountNumber();
        boolean clientExist = redisTemplate.opsForHash().get("clients", String.valueOf(clientId)) != null;
        if (!clientExist) {
            throw new ResourceNotFoundException("The client with ID: " + clientId + " does not exist");
        }

        Account account = StaticMethods.accountDtoToEntity(accountDto);
        account.setAccountNumber(accountNumber);
        account.setStatus(true);

        if (account.getBalance() == null) {
            account.setBalance(BigDecimal.ZERO);
        }
        Account newAccount = accountRepository.save(account);
        return new SuccessResponse(accountEntityToDto(newAccount));
    }

    @Override
    @Transactional
    public SuccessResponse changeAccountStatus(String accountNumber, Boolean status) {
        Account account = accountRepository.findById(accountNumber)
                .orElseThrow(() -> new RuntimeException("changeAccountStatus: The account with number: " + accountNumber + " does not exist"));
        account.setStatus(status);
        Account updatedAccount = accountRepository.save(account);
        return new SuccessResponse(accountEntityToDto(updatedAccount));
    }

    @Override
    @Transactional
    public SuccessResponse disableAllAccountsByClientId(Integer clientId) {
        boolean accountExists = accountRepository.existsByClientId(clientId);
        if (!accountExists) {
            throw new ResourceNotFoundException("disableAllAccountsByClientId: No accounts found for client ID: " + clientId);
        }
        var accounts = accountRepository.findAllByClientId(clientId);
        for (Account account : accounts) {
            account.setStatus(false);
            accountRepository.save(account);
        }

        return new SuccessResponse("All accounts for client ID: " + clientId + " have been deactivated successfully");
    }

    @Override
    @Transactional
    public SuccessResponse deleteAccount(String accountNumber) {
        Account account = accountRepository.findById(accountNumber)
                .orElseThrow(() -> new RuntimeException("deleteAccount: Account not found with number: " + accountNumber));
        account.setStatus(false);
        accountRepository.delete(account);
        return new SuccessResponse("Account with number: " + accountNumber + " has been deleted successfully");
    }

    @Override
    public SuccessResponse getAccountByAccountNumber(String accountNumber) {
        Account account = accountRepository.findAccountByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Account not found with number: " + accountNumber));
        return new SuccessResponse(accountEntityToDto(account));
    }

    @Override
    public SuccessResponse getAllAccounts() {
        logger.info("Retrieving all accounts");
        List<Account> accounts = accountRepository.findAll();
        if (accounts.isEmpty()) {
            logger.warn("No accounts found in database");
        }
        List<com.qk.mscuenta.dto.AccountDto> accountDtos = accounts.stream()
                .map(StaticMethods::accountEntityToDto)
                .toList();
        return new SuccessResponse(accountDtos);
    }
}
