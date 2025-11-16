package br.com.java.analisefraude.controller.dto;

import jakarta.validation.constraints.NotBlank;

public record ClienteUpdateDTO(
        @NotBlank String nome
) {
}
