package br.com.projectSpring.gestio.repository;

import br.com.projectSpring.gestio.model.Carteira;
import br.com.projectSpring.gestio.model.Divida;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface DividaRepository extends JpaRepository<Divida, Long> {
    List<Divida> findByCarteiraOrderByDataCriacaoDesc(Carteira carteira);

    @Query("SELECT SUM(d.valor) FROM Divida d WHERE d.carteira = :carteira AND d.status = 'pendente'")
    BigDecimal somarDividasPendentes(@Param("carteira") Carteira carteira);
}