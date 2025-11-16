package br.com.java.analisefraude.controller.dto;

public record LoginRequestDTO(
        String cpf,
        String senha,
        String metodoLogin) {
}
