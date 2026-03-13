package com.qk.mscuenta.service.impl;

import com.qk.mscuenta.dto.MovementDto;
import com.qk.mscuenta.dto.globals.SuccessResponse;
import com.qk.mscuenta.entity.Account;
import com.qk.mscuenta.entity.Movement;
import com.qk.mscuenta.exception.InsufficientFoundsException;
import com.qk.mscuenta.exception.ResourceNotFoundException;
import com.qk.mscuenta.repository.AccountRepository;
import com.qk.mscuenta.repository.MovementRepository;
import com.qk.mscuenta.service.MovementReportingService;
import com.qk.mscuenta.service.MovementTransactionalService;
import com.qk.mscuenta.util.StaticMethods;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static com.qk.mscuenta.util.StaticMethods.movementEntityToDto;

@Service
@Transactional(readOnly = true)
public class MovementServiceImpl implements MovementTransactionalService, MovementReportingService {
    private static final Logger log = LoggerFactory.getLogger(MovementServiceImpl.class);
    private final AccountRepository accountRepository;
    private final MovementRepository movementRepository;
    private final RedisTemplate<String, Object> redisTemplate;

    public MovementServiceImpl(AccountRepository accountRepository,
                               MovementRepository movementRepository,
                               RedisTemplate<String, Object> redisTemplate) {
        this.accountRepository = accountRepository;
        this.movementRepository = movementRepository;
        this.redisTemplate = redisTemplate;
    }

    @Override
    @Transactional
    public SuccessResponse registerMovement(MovementDto movementDTO) {
        Account account = accountRepository.findAccountByAccountNumber(movementDTO.accountNumber())
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with number: " + movementDTO.accountNumber()));

        if (Boolean.FALSE.equals(account.getStatus())) {
            throw new ResourceNotFoundException("Account with number: " + movementDTO.accountNumber() + " is inactive");
        }

        boolean existClient = redisTemplate.opsForHash()
                .get("clients", String.valueOf(account.getClientId())) != null;
        if (!existClient) {
            throw new ResourceNotFoundException("Client with ID: " + account.getClientId() + " does not exist");
        }

        BigDecimal currentBalance = account.getBalance();
        BigDecimal movementAmount = movementDTO.amount(); // Changed to amount()

        if (account.getAccountType().equalsIgnoreCase("SAVINGS") &&
                currentBalance.add(movementAmount).compareTo(BigDecimal.ZERO) < 0) {
            throw new InsufficientFoundsException("Insufficient funds for withdrawal in SAVINGS account");
        }

        BigDecimal newBalance = currentBalance.add(movementAmount);

        account.setBalance(newBalance);
        accountRepository.save(account);

        Movement movement = Movement.builder()
                .date(LocalDateTime.now())
                .movementType(movementAmount.compareTo(BigDecimal.ZERO) > 0 ? "DEPOSIT" : "WITHDRAWAL")
                .amount(movementAmount)
                .balance(newBalance)
                .account(account)
                .build();

        Movement newRow = movementRepository.save(movement);
        return new SuccessResponse(movementEntityToDto(newRow));
    }

    @Override
    public SuccessResponse buildMovementsReportByParams(
            Integer clientId,
            LocalDateTime startDate,
            LocalDateTime endDate) {
        String clientRaw = (String) redisTemplate.opsForHash()
                .get("clients", String.valueOf(clientId));
        if (clientRaw == null) {
            throw new ResourceNotFoundException("Client with ID: " + clientId + " does not exist");
        }

        Map<String, Object> clientMap = StaticMethods.convert(clientRaw);
        List<Account> accounts = accountRepository.findAllByClientId(clientId);
        List<String> accountNumbers = accounts.stream().map(Account::getAccountNumber).toList();
        List<Movement> movements = movementRepository.findAllByAccount_AccountNumberInAndDateBetween(
                accountNumbers, startDate, endDate
        );
        log.info("Found {} accounts and {} movements for clientId: {} between {} and {}",
                accounts.size(), movements.size(), clientId, startDate, endDate);

        List<com.qk.mscuenta.dto.AccountDto> accountsDto = accounts
                .stream()
                .map(StaticMethods::accountEntityToDto)
                .toList();
        List<MovementDto> movementsDtos = movements
                .stream()
                .map(StaticMethods::movementEntityToDto)
                .toList();

        Map<String, Object> result = Map.of(
                "client", clientMap,
                "accounts", accountsDto,
                "movements", movementsDtos
        );
        return new SuccessResponse(result);
    }

    public SuccessResponse getAllMovements() {
        log.info("Retrieving all movements");
        List<Movement> movements = movementRepository.findAll();
        if (movements.isEmpty()) {
            log.warn("No movements found in database");
        }
        List<MovementDto> movementDtos = movements
                .stream()
                .map(StaticMethods::movementEntityToDto)
                .toList();
        return new SuccessResponse(movementDtos);
    }
}
