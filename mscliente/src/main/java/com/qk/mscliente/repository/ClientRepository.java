package com.qk.mscliente.repository;

import com.qk.mscliente.entity.Client;
import lombok.NonNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClientRepository extends JpaRepository<@NonNull Client, @NonNull Integer> {
    @Query("SELECT c FROM Client c")
    List<Client> findAllClients();
}
