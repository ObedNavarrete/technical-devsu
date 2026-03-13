package com.qk.mscliente.service;

import com.qk.mscliente.dto.ClientDto;

import java.util.List;

public interface ClientQueryService {
    List<ClientDto> getAllClients();
    ClientDto getClientById(Integer id);
}
