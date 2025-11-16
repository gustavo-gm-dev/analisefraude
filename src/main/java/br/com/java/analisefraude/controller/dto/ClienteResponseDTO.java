package br.com.java.analisefraude.controller.dto;

import br.com.java.analisefraude.model.Cliente;

public record ClienteResponseDTO(
        Long id,
        String nome,
        String cpf,
        String numeroConta
) {
    // Construtor auxiliar para facilitar a conversão da entidade
    public ClienteResponseDTO(Cliente cliente) {
        this(
                cliente.getId(),
                cliente.getNome(),
                cliente.getCpf(),
                cliente.getConta() != null ? cliente.getConta().getNumero() : null
        );
    }
}
