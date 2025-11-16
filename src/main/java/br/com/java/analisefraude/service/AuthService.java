package br.com.java.analisefraude.service;

import br.com.java.analisefraude.controller.dto.LoginRequestDTO;
import br.com.java.analisefraude.controller.dto.LoginResponseDTO;
import br.com.java.analisefraude.model.Cliente;
import br.com.java.analisefraude.model.Sessao;
import br.com.java.analisefraude.repository.ClienteRepository;
import br.com.java.analisefraude.repository.SessaoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor // (Lombok) para injeção de dependência
public class AuthService {

    private final ClienteRepository clienteRepository;
    private final SessaoRepository sessaoRepository;
    // private final PasswordEncoder passwordEncoder; // (Do Spring Security)

    public LoginResponseDTO login(LoginRequestDTO dto) {
        Cliente cliente = clienteRepository.findByCpf(dto.cpf())
                .orElseThrow(() -> new RuntimeException("Cliente não encontrado"));

        // Lógica de validação de senha (simples para o protótipo)
        if (!cliente.getSenha().equals(dto.senha())) {
            throw new RuntimeException("Senha inválida");
        }

        Sessao sessao = new Sessao();
        sessao.setCliente(cliente);
        sessao.setDataLogin(Instant.now());
        sessao.setMetodoLogin(dto.metodoLogin());
        sessao.setToken(UUID.randomUUID().toString()); // Token simples

        sessaoRepository.save(sessao);

        return new LoginResponseDTO(sessao.getToken());
    }
}
