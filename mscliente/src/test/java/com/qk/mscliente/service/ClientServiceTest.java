package com.qk.mscliente.service;

import com.qk.mscliente.dto.ClientDto;
import com.qk.mscliente.entity.Client;
import com.qk.mscliente.exception.ResourceNotFoundException;
import com.qk.mscliente.repository.ClientRepository;
import com.qk.mscliente.service.impl.ClientServiceImpl;
import com.qk.mscliente.service.impl.RabbitMQPublisher;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClientServiceTest {

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private HashOperations<String, Object, Object> hashOperations;

    @Mock
    private RabbitMQPublisher rabbitMQPublisher;

    @InjectMocks
    private ClientServiceImpl clientServiceImpl;

    @Test
    @DisplayName("updateClient: Should update DB, Redis and publish event when client exists")
    void updateClient_Success() {
        Integer clientId = 1;

        ClientDto updateDto = new ClientDto(
                clientId, "Obed New", "Male", 28, "ID-123", "Managua", "88888888", "pass123", true
        );

        // Create existing client entity
        Client existingClient = new Client();
        existingClient.setId(clientId);
        existingClient.setName("Obed Old");
        existingClient.setAge(25);
        existingClient.setGender("Male");
        existingClient.setIdentification("ID-123");
        existingClient.setAddress("Old Address");
        existingClient.setPhone("11111111");
        existingClient.setPassword("oldpass");
        existingClient.setStatus(true);

        when(clientRepository.findById(clientId)).thenReturn(Optional.of(existingClient));

        when(clientRepository.save(any(Client.class))).thenAnswer(invocation -> invocation.getArgument(0));

        when(redisTemplate.opsForHash()).thenReturn(hashOperations);

        clientServiceImpl.updateClient(clientId, updateDto);

        verify(clientRepository).findById(clientId);

        assertEquals("Obed New", existingClient.getName());
        assertEquals(28, existingClient.getAge());

        verify(clientRepository).save(existingClient);

        verify(hashOperations).put(eq("clients"), eq(String.valueOf(clientId)), anyString());

        verify(rabbitMQPublisher).sendClientUpdate(any(ClientDto.class));
    }

    @Test
    @DisplayName("updateClient: Should throw exception if ID does not exist")
    void updateClient_NotFound() {
        Integer nonExistentId = 99;
        ClientDto dto = new ClientDto(nonExistentId, "Test", "M", 20, "ID", "Addr", "Phone", "Pass", false);

        when(clientRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                clientServiceImpl.updateClient(nonExistentId, dto));

        verify(clientRepository, times(0)).save(any());
        verify(redisTemplate, times(0)).opsForHash();
        verify(rabbitMQPublisher, times(0)).sendClientUpdate(any());
    }
}
