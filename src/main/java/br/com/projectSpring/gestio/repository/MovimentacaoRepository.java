package br.com.projectSpring.gestio.repository;

import br.com.projectSpring.gestio.model.Carteira;
import br.com.projectSpring.gestio.model.Movimentacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface MovimentacaoRepository extends JpaRepository<Movimentacao, Long> {
    List<Movimentacao> findByCarteiraOrderByDataDesc(Carteira carteira);

    @Query("SELECT SUM(m.valor) FROM Movimentacao m WHERE m.carteira = :carteira AND m.tipo = :tipo")
    BigDecimal somarPorTipo(@Param("carteira") Carteira carteira, @Param("tipo") String tipo);
}