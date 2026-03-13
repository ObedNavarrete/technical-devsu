package com.qk.mscuenta.repository;

import com.qk.mscuenta.entity.Movement;
import lombok.NonNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Repository
public interface MovementRepository extends JpaRepository<@NonNull Movement, @NonNull Long> {
    @Query("SELECT m FROM Movement m WHERE m.account.accountNumber IN :accountNumbers and m.date BETWEEN :startDate AND :endDate ORDER BY m.date DESC")
    List<Movement> findAllByAccount_AccountNumberInAndDateBetween(
            @Param("accountNumbers") Collection<String> accountNumbers,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
}
