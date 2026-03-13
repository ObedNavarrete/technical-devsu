package com.qk.mscuenta.repository;

import com.qk.mscuenta.entity.Account;
import lombok.NonNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<@NonNull Account, @NonNull String> {
    boolean existsByClientId(@NonNull Integer clienteId);
    Optional<Account> findAccountByAccountNumber(String accountNumber);
    List<Account> findAllByClientId(Integer clientId);
}
