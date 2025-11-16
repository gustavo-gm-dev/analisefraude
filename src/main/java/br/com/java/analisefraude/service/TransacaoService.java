package br.com.java.analisefraude.service;

import br.com.java.analisefraude.controller.dto.PixRequestDTO;
import br.com.java.analisefraude.controller.dto.TransacaoResponseDTO;
import br.com.java.analisefraude.model.AnaliseFraude;
import br.com.java.analisefraude.model.Conta;
import br.com.java.analisefraude.model.Sessao;
import br.com.java.analisefraude.model.Transacao;
import br.com.java.analisefraude.repository.ContaRepository;
import br.com.java.analisefraude.repository.SessaoRepository;
import br.com.java.analisefraude.repository.TransacaoRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class TransacaoService {

    private final TransacaoRepository transacaoRepository;
    private final SessaoRepository sessaoRepository;
    private final AnaliseFraudeService analiseFraudeService;
    private final ContaRepository contaRepository; // Para debitar o saldo

    // Método para o "Cliquei no PIX"
    @Transactional
    public void iniciarFluxoPix(String token) {
        Sessao sessao = sessaoRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Sessão inválida"));

        // Só marca o tempo do primeiro clique
        if (sessao.getDataInicioFluxoPix() == null) {
            sessao.setDataInicioFluxoPix(Instant.now());
            sessaoRepository.save(sessao);
        }
    }

    // Método para "Confirmar Transação"
    @Transactional
    public TransacaoResponseDTO realizarPix(String token, PixRequestDTO request) {
        Sessao sessao = sessaoRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Sessão inválida"));

        Conta conta = sessao.getCliente().getConta();

        // 1. Cria a Transação
        Transacao tx = new Transacao();
        tx.setContaOrigem(conta);
        tx.setValor(request.valor());
        tx.setChavePixDestino(request.chaveDestino());
        tx.setDataTransacao(Instant.now());
        tx.setStatus("PENDENTE"); // Começa como pendente

        // 2. CHAMA O MOTOR DE ANÁLISE
        AnaliseFraude analise = analiseFraudeService.analisar(sessao, request, tx);
        tx.setAnalise(analise);
        tx.setStatus(analise.getResultado()); // Status da transação = resultado da análise

        // 3. Salva a transação e a análise
        transacaoRepository.save(tx);

        // 4. Lógica de Saldo (Simplificada)
        if ("APROVADA".equals(tx.getStatus())) {
            if (conta.getSaldo().compareTo(tx.getValor()) < 0) {
                tx.setStatus("REJEITADA_SALDO");
                transacaoRepository.save(tx); // Atualiza status
                throw new RuntimeException("Saldo insuficiente");
            }
            conta.setSaldo(conta.getSaldo().subtract(tx.getValor()));
            contaRepository.save(conta);
        }

        return new TransacaoResponseDTO(tx.getId(), tx.getStatus(), analise.getRegrasDisparadas());
    }
}
