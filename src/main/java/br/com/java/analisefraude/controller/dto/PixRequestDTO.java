package br.com.java.analisefraude.controller.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record PixRequestDTO(
        @NotNull BigDecimal valor,
        @NotBlank String chaveDestino,
        @Valid SensorDataDTO dadosSensor, // @Valid para validar o objeto aninhado
        Integer contagemContatos
) {
}
