package br.com.java.analisefraude.controller;

import br.com.java.analisefraude.controller.dto.ClienteRequestDTO;
import br.com.java.analisefraude.controller.dto.ClienteResponseDTO;
import br.com.java.analisefraude.controller.dto.ClienteUpdateDTO;
import br.com.java.analisefraude.service.ClienteService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clientes") // Define o caminho base para todos os endpoints de cliente
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ClienteController {

    private final ClienteService clienteService;

    /**
     * [CREATE] Endpoint para criar um novo cliente.
     * HTTP 201 Created
     */
    @PostMapping
    public ResponseEntity<ClienteResponseDTO> criarCliente(@RequestBody @Valid ClienteRequestDTO dto) {
        ClienteResponseDTO novoCliente = clienteService.criarCliente(dto);
        // Retorna 201 Created com o cliente criado no corpo da resposta
        return ResponseEntity.status(HttpStatus.CREATED).body(novoCliente);
    }

    /**
     * [READ All] Endpoint para listar todos os clientes.
     * HTTP 200 OK
     */
    @GetMapping
    public ResponseEntity<List<ClienteResponseDTO>> listarClientes() {
        List<ClienteResponseDTO> clientes = clienteService.listarTodosClientes();
        return ResponseEntity.ok(clientes);
    }

    /**
     * [READ One] Endpoint para buscar um cliente pelo ID.
     * HTTP 200 OK
     */
    @GetMapping("/{id}")
    public ResponseEntity<ClienteResponseDTO> buscarClientePorId(@PathVariable Long id) {
        ClienteResponseDTO cliente = clienteService.buscarClientePorId(id);
        return ResponseEntity.ok(cliente);
    }

    /**
     * [UPDATE] Endpoint para atualizar o nome de um cliente.
     * HTTP 200 OK
     */
    @PutMapping("/{id}")
    public ResponseEntity<ClienteResponseDTO> atualizarCliente(@PathVariable Long id, @RequestBody @Valid ClienteUpdateDTO dto) {
        // Atualiza o serviço para aceitar o DTO (ou ajuste o DTO para enviar só a string)
        ClienteResponseDTO clienteAtualizado = clienteService.atualizarCliente(id, dto.nome());
        return ResponseEntity.ok(clienteAtualizado);
    }

    /**
     * [DELETE] Endpoint para deletar um cliente pelo ID.
     * HTTP 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarCliente(@PathVariable Long id) {
        clienteService.deletarCliente(id);
        // Retorna 204 No Content, indicando sucesso mas sem corpo de resposta
        return ResponseEntity.noContent().build();
    }

    // --- Tratamento de Exceções (Boa prática) ---
    // Isso converte exceções em respostas HTTP claras

    /**
     * Handler para EntidadeNãoEncontrada.
     * Retorna HTTP 404 Not Found.
     */
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<String> handleNotFound(EntityNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }

    /**
     * Handler para Argumentos Ilegais (ex: CPF duplicado).
     * Retorna HTTP 400 Bad Request.
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleBadRequest(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }
}
