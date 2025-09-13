package br.com.projectSpring.gestio.service;

import br.com.projectSpring.gestio.model.Carteira;
import br.com.projectSpring.gestio.model.Usuario;
import br.com.projectSpring.gestio.repository.CarteiraRepository;
import br.com.projectSpring.gestio.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CarteiraService {

    @Autowired
    private CarteiraRepository carteiraRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    public List<Carteira> listarPorUsuario(Usuario usuario) {
        return carteiraRepository.findByUsuario(usuario);
    }
    
    @Transactional
    public Carteira criarParaUsuario(Long idUsuario, Carteira carteira) {
        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado"));

        carteira.setUsuario(usuario);
        return carteiraRepository.save(carteira);
    }

    
    @Transactional
    public Carteira atualizar(Long id, String novoNome) {
        return carteiraRepository.findById(id)
                .map(carteira -> {
                    carteira.setNome(novoNome);
                    return carteiraRepository.save(carteira);
                })
                .orElseThrow(() -> new IllegalArgumentException("Carteira não encontrada."));
    }
    
    @Transactional
    public void deletar(Long id) {
        carteiraRepository.deleteById(id);
    }

    public Optional<Carteira> buscarPorId(Long id) {
        return carteiraRepository.findById(id);
    }
}