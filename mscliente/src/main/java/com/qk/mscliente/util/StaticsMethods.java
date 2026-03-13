package com.qk.mscliente.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.qk.mscliente.dto.ClientDto;
import com.qk.mscliente.dto.globals.SuccessResponse;
import com.qk.mscliente.entity.Client;
import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

/**
 * Utility class providing static methods for common operations.
 * Handles object mapping, serialization, and entity-DTO conversions.
 * This class cannot be instantiated.
 */
public class StaticsMethods {
    private static final ObjectMapper mapper = new ObjectMapper();

    private StaticsMethods() {
        throw new IllegalStateException("Utility class");
    }

    public static String toJsonString(Object value) {
        try {
            return mapper.writeValueAsString(value);
        } catch (Exception e) {
            throw new RuntimeException("Error converting to JSON string", e);
        }
    }

    public static ClientDto clientEntityToDto(Client client) {
        return new ClientDto(
                client.getId(),
                client.getName(),
                client.getGender(),
                client.getAge(),
                client.getIdentification(),
                client.getAddress(),
                client.getPhone(),
                client.getPassword(),
                client.getStatus()
        );
    }

    public static Client clientDtoToEntity(ClientDto clientDto) {
        return new Client(
                clientDto.id(),
                clientDto.name(),
                clientDto.gender(),
                clientDto.age(),
                clientDto.identification(),
                clientDto.address(),
                clientDto.phone(),
                clientDto.password(),
                clientDto.status()
        );
    }

    public static ResponseEntity<SuccessResponse> createdWithLocation(Object resourceId, SuccessResponse successResponse) {
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(resourceId)
                .toUri();
        return ResponseEntity.created(location).body(successResponse);
    }
}
