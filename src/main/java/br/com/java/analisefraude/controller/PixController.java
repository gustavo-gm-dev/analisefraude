package br.com.java.analisefraude.controller;

import br.com.java.analisefraude.controller.dto.PixRequestDTO;
import br.com.java.analisefraude.controller.dto.TransacaoResponseDTO;
import br.com.java.analisefraude.service.TransacaoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pix")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PixController {

    private final TransacaoService transacaoService;

    // Endpoint para "Cliquei no PIX"
    @PostMapping("/iniciar")
    public ResponseEntity<Void> iniciarPix(@RequestHeader("Authorization") String token) {
        // (Numa app real, você extrai o token do "Bearer ...")
        transacaoService.iniciarFluxoPix(token);
        return ResponseEntity.ok().build();
    }

    // Endpoint para "Confirmar Transação"
    @PostMapping("/confirmar")
    public ResponseEntity<TransacaoResponseDTO> confirmarPix(
            @RequestHeader("Authorization") String token,
            @RequestBody @Valid PixRequestDTO request
    ) {
        TransacaoResponseDTO response = transacaoService.realizarPix(token, request);

        if ("SUSPEITA".equals(response.status())) {
            // Retorna 400 Bad Request se for suspeita
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        return ResponseEntity.ok(response);
    }
}