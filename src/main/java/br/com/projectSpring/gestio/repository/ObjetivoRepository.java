package br.com.projectSpring.gestio.repository;

import br.com.projectSpring.gestio.model.Carteira;
import br.com.projectSpring.gestio.model.Objetivo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ObjetivoRepository extends JpaRepository<Objetivo, Long> {
    List<Objetivo> findByCarteira(Carteira carteira);

    @Query("SELECT (SUM(o.valorAtual) * 100.0) / SUM(o.valorObjetivo) FROM Objetivo o WHERE o.carteira = :carteira")
    BigDecimal calcularProgressoTotal(@Param("carteira") Carteira carteira);
    
    List<Objetivo> findByCarteiraOrderByPrazoAsc(Carteira carteira);
}
