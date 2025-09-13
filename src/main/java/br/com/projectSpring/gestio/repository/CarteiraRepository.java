package br.com.projectSpring.gestio.repository;

import br.com.projectSpring.gestio.model.Carteira;
import br.com.projectSpring.gestio.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CarteiraRepository extends JpaRepository<Carteira, Long> {
    List<Carteira> findByUsuario(Usuario usuario);
}