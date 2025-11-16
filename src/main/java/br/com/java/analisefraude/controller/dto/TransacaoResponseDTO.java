package br.com.java.analisefraude.controller.dto;

public record TransacaoResponseDTO(
        Long transacaoId,
        String status,
        String motivo) {
}
