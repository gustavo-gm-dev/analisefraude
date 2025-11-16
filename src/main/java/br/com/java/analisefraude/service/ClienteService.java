package br.com.java.analisefraude.service;

import br.com.java.analisefraude.controller.dto.ClienteRequestDTO;
import br.com.java.analisefraude.controller.dto.ClienteResponseDTO;
import br.com.java.analisefraude.model.Cliente;
import br.com.java.analisefraude.model.Conta;
import br.com.java.analisefraude.repository.ClienteRepository;
import br.com.java.analisefraude.repository.ContaRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor // (Lombok) Cria um construtor com os campos 'final'
public class ClienteService {

    // Injeção de dependências
    private final ClienteRepository clienteRepository;
    private final ContaRepository contaRepository;

    /**
     * CREATE: Cria um novo Cliente e sua respectiva Conta.
     */
    @Transactional
    public ClienteResponseDTO criarCliente(ClienteRequestDTO dto) {
        // 1. Validação de negócio (ex: CPF já existe)
        if (clienteRepository.findByCpf(dto.cpf()).isPresent()) {
            throw new IllegalArgumentException("CPF já cadastrado.");
        }

        // 2. Cria a entidade Cliente
        Cliente cliente = new Cliente();
        cliente.setNome(dto.nome());
        cliente.setCpf(dto.cpf());

        // Use o encoder para salvar a senha
        // cliente.setSenha(passwordEncoder.encode(dto.senha()));

        // Para o protótipo (sem security):
        cliente.setSenha(dto.senha());

        // 3. Cria a entidade Conta associada
        Conta conta = new Conta();
        conta.setAgencia("0001");
        conta.setNumero("1" + dto.cpf().substring(0, 5)); // Lógica simples para número de conta
        conta.setSaldo(BigDecimal.ZERO); // Saldo inicial

        // 4. Associa as duas entidades (relação OneToOne)
        cliente.setConta(conta);
        conta.setCliente(cliente);

        // 5. Salva o cliente (Devido ao CascadeType.ALL, a conta será salva junto)
        Cliente clienteSalvo = clienteRepository.save(cliente);

        return new ClienteResponseDTO(clienteSalvo);
    }

    /**
     * READ (All): Retorna uma lista de todos os clientes.
     */
    public List<ClienteResponseDTO> listarTodosClientes() {
        return clienteRepository.findAll()
                .stream()
                .map(ClienteResponseDTO::new) // Converte cada Cliente para ClienteResponseDTO
                .collect(Collectors.toList());
    }

    /**
     * READ (One): Busca um cliente específico pelo ID.
     */
    public ClienteResponseDTO buscarClientePorId(Long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Cliente não encontrado com ID: " + id));

        return new ClienteResponseDTO(cliente);
    }

    /**
     * UPDATE: Atualiza os dados de um cliente (ex: nome).
     */
    @Transactional
    public ClienteResponseDTO atualizarCliente(Long id, String novoNome) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Cliente não encontrado com ID: " + id));

        // Atualiza apenas os campos permitidos
        if (novoNome != null && !novoNome.isEmpty()) {
            cliente.setNome(novoNome);
        }

        Cliente clienteAtualizado = clienteRepository.save(cliente);
        return new ClienteResponseDTO(clienteAtualizado);
    }

    /**
     * DELETE: Remove um cliente do banco de dados.
     */
    @Transactional
    public void deletarCliente(Long id) {
        if (!clienteRepository.existsById(id)) {
            throw new EntityNotFoundException("Cliente não encontrado com ID: " + id);
        }

        // O CascadeType.ALL na entidade Cliente deve cuidar de remover a Conta.
        // As outras referências (Sessao, Transacao) podem precisar de tratamento
        // manual se não tiverem ON DELETE CASCADE no banco.
        clienteRepository.deleteById(id);
    }
}
