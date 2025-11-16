package br.com.java.analisefraude.repository;

import br.com.java.analisefraude.model.Conta;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContaRepository extends JpaRepository<Conta, Long> {
}
