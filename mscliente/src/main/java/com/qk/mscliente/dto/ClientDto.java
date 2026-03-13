package com.qk.mscliente.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.io.Serializable;

public record ClientDto(
    Integer id,
    @NotBlank(message = "Name cannot be empty") String name,
    @NotBlank(message = "Gender cannot be empty") String gender,
    @NotNull(message = "Age cannot be null") @Positive(message = "Age must be greater than zero") Integer age,
    @NotBlank(message = "Identification cannot be empty") String identification,
    String address,
    String phone,
    @NotBlank(message = "Password cannot be empty") String password,
    @NotNull(message = "Status cannot be null") Boolean status
) implements Serializable {
}
