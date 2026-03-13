package com.qk.mscliente.service.impl;

import com.qk.mscliente.dto.ClientDto;
import com.qk.mscliente.dto.globals.SuccessResponse;
import com.qk.mscliente.entity.Client;
import com.qk.mscliente.exception.ResourceNotFoundException;
import com.qk.mscliente.repository.ClientRepository;
import com.qk.mscliente.service.ClientAdminService;
import com.qk.mscliente.service.ClientCommandService;
import com.qk.mscliente.service.ClientQueryService;
import com.qk.mscliente.util.StaticsMethods;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.util.List;

import static com.qk.mscliente.util.StaticsMethods.clientEntityToDto;
import static com.qk.mscliente.util.StaticsMethods.clientDtoToEntity;

@Service
@Transactional(readOnly = true)
public class ClientServiceImpl implements ClientQueryService, ClientCommandService, ClientAdminService {
    private static final String REDIS_CLIENT_HASH = "clients";
    private final Logger log = LoggerFactory.getLogger(ClientServiceImpl.class);

    private final ClientRepository clientRepository;
    private final RedisTemplate<String, Object> redisTemplate;
    private final RabbitMQPublisher rabbitMQPublisher;

    public ClientServiceImpl(ClientRepository clientRepository, RedisTemplate<String, Object> redisTemplate, RabbitMQPublisher rabbitMQPublisher) {
        this.clientRepository = clientRepository;
        this.redisTemplate = redisTemplate;
        this.rabbitMQPublisher = rabbitMQPublisher;
    }

    @PostConstruct
    public void init() {
        log.info("Starting client cache warm-up");
        List<Client> clients = clientRepository.findAllClients();
        for (Client client : clients) {
            ClientDto clientDto = clientEntityToDto(client);
            redisTemplate.opsForHash().put(REDIS_CLIENT_HASH, String.valueOf(client.getId()),
                    StaticsMethods.toJsonString(clientDto));
        }
    }

    @Override
    @Transactional
    public Integer saveClient(ClientDto clientDto) {
        Assert.notNull(clientDto, "Client DTO must not be null");

        log.info("Saving client: {}", clientDto);
        Client client = clientDtoToEntity(clientDto);
        Client newClient = clientRepository.save(client);
        ClientDto event = clientEntityToDto(newClient);

        redisTemplate.opsForHash().put(REDIS_CLIENT_HASH, String.valueOf(newClient.getId()),
                        StaticsMethods.toJsonString(event));
        
        rabbitMQPublisher.sendClientUpdate(event);
        
        return event.id();
    }

    @Override
    public List<ClientDto> getAllClients() {
        log.info("Fetching all clients");
        List<Client> clients = clientRepository.findAll();
        return clients.stream()
                .map(StaticsMethods::clientEntityToDto)
                .toList();
    }

    @Override
    public ClientDto getClientById(Integer id) {
        log.info("Fetching client by id: {}", id);
        Client client = clientRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Client not found with id: " + id));
        return clientEntityToDto(client);
    }

    @Override
    @Transactional
    public Integer updateClient(Integer id, ClientDto clientDto) {
        log.info("Updating client with id: {}", id);
        Client existingClient = clientRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Client not found with id: " + id));

        existingClient.setName(clientDto.name());
        existingClient.setGender(clientDto.gender());
        existingClient.setAge(clientDto.age());
        existingClient.setIdentification(clientDto.identification());
        existingClient.setAddress(clientDto.address());
        existingClient.setPhone(clientDto.phone());
        existingClient.setPassword(clientDto.password());
        existingClient.setStatus(clientDto.status());

        clientRepository.save(existingClient);
        
        ClientDto updatedDto = clientEntityToDto(existingClient);

        redisTemplate.opsForHash().put(REDIS_CLIENT_HASH, String.valueOf(id),
                StaticsMethods.toJsonString(updatedDto));
        
        rabbitMQPublisher.sendClientUpdate(updatedDto);
        
        return updatedDto.id();
    }

    @Override
    @Transactional
    public Integer deleteClient(Integer id) {
        log.info("Deleting client with id: {}", id);
        Client existingClient = clientRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Client not found with id: " + id));

        clientRepository.delete(existingClient);
        
        redisTemplate.opsForHash().delete(REDIS_CLIENT_HASH, String.valueOf(id));
        return id;
    }
}
