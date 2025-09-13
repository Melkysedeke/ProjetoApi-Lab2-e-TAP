package br.com.projectSpring.gestio.repository;

import br.com.projectSpring.gestio.model.Carteira;
import br.com.projectSpring.gestio.model.Investimento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface InvestimentoRepository extends JpaRepository<Investimento, Long> {

    List<Investimento> findByCarteiraOrderByDataCriacaoDesc(Carteira carteira);

    @Query("SELECT SUM(i.valor * i.quantidade) FROM Investimento i WHERE i.carteira = :carteira")
    BigDecimal somarInvestimentos(@Param("carteira") Carteira carteira);
}