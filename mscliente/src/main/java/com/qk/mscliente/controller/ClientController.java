package com.qk.mscliente.controller;

import com.qk.mscliente.dto.ClientDto;
import com.qk.mscliente.dto.globals.SuccessResponse;
import com.qk.mscliente.service.ClientAdminService;
import com.qk.mscliente.service.ClientCommandService;
import com.qk.mscliente.service.ClientQueryService;
import com.qk.mscliente.util.StaticsMethods;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/clientes")
public class ClientController {
    private final ClientQueryService clientQueryService;
    private final ClientCommandService clientCommandService;
    private final ClientAdminService clientAdminService;

    public ClientController(
            ClientQueryService clientQueryService,
            ClientCommandService clientCommandService,
            ClientAdminService clientAdminService) {
        this.clientQueryService = clientQueryService;
        this.clientCommandService = clientCommandService;
        this.clientAdminService = clientAdminService;
    }

    @PostMapping
    public ResponseEntity<SuccessResponse> saveClient(@Validated @RequestBody ClientDto clientDto) {
        Integer id = clientCommandService.saveClient(clientDto);
        return StaticsMethods.createdWithLocation(id, new SuccessResponse(id));
    }

    @GetMapping
    public ResponseEntity<SuccessResponse> getAllClients() {
        return ResponseEntity.ok(new SuccessResponse(clientQueryService.getAllClients()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SuccessResponse> getClientById(@PathVariable Integer id) {
        return ResponseEntity.ok(new SuccessResponse(clientQueryService.getClientById(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SuccessResponse> updateClient(@PathVariable Integer id, @Validated @RequestBody ClientDto clientDto) {
        return ResponseEntity.ok(new SuccessResponse(clientCommandService.updateClient(id, clientDto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<SuccessResponse> deleteClient(@PathVariable Integer id) {
        return ResponseEntity.ok(new SuccessResponse(clientAdminService.deleteClient(id)));
    }
}
