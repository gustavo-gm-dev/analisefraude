package br.com.java.analisefraude.repository;

import br.com.java.analisefraude.model.Transacao;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransacaoRepository extends JpaRepository<Transacao, Long> {
}
