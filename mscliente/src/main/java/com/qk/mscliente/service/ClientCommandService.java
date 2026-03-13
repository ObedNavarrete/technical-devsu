package com.qk.mscliente.service;

import com.qk.mscliente.dto.ClientDto;

public interface ClientCommandService {
    Integer saveClient(ClientDto clientDto);
    Integer updateClient(Integer id, ClientDto clientDto);
}
