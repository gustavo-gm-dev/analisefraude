package br.com.java.analisefraude.controller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ClienteRequestDTO(
        @NotBlank String nome,

        @NotBlank @Size(min = 11, max = 11)
        String cpf,

        @NotBlank @Size(min = 4)
        String senha
) {
}
