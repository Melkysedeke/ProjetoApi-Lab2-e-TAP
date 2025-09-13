package br.com.projectSpring.gestio.service;

import br.com.projectSpring.gestio.model.Carteira;
import br.com.projectSpring.gestio.model.Usuario;
import br.com.projectSpring.gestio.repository.CarteiraRepository;
import br.com.projectSpring.gestio.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils; // Import necessário

import java.util.Optional;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private CarteiraRepository carteiraRepository;

    public Optional<Usuario> autenticar(String email, String senha) {
        return usuarioRepository.findByEmail(email)
                .filter(usuario -> usuario.getSenha().equals(senha));
    }

    @Transactional
    public Usuario cadastrar(Usuario usuario) {
        if (usuarioRepository.findByCpf(usuario.getCpf()).isPresent() || usuarioRepository.findByEmail(usuario.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Usuário com este CPF ou e-mail já existe.");
        }
        
        return usuarioRepository.save(usuario);
    }
    
    // CORRIGIDO: O método agora só atualiza a senha se uma nova for fornecida.
    @Transactional
    public Usuario atualizar(Usuario usuarioRequest) {
        return usuarioRepository.findById(usuarioRequest.getId())
                .map(usuarioExistente -> {
                    // Atualiza os campos que sempre mudam
                    usuarioExistente.setNome(usuarioRequest.getNome());
                    usuarioExistente.setEmail(usuarioRequest.getEmail());
                    
                    // Verifica se uma nova senha foi enviada no pedido
                    // StringUtils.hasText() verifica se a string não é nula e não está vazia
                    if (StringUtils.hasText(usuarioRequest.getSenha())) {
                        usuarioExistente.setSenha(usuarioRequest.getSenha());
                    }
                    
                    // Atualiza a última carteira, se fornecida
                    if (usuarioRequest.getIdUltimaCarteira() != null) {
                       usuarioExistente.setIdUltimaCarteira(usuarioRequest.getIdUltimaCarteira());
                    }

                    return usuarioRepository.save(usuarioExistente);
                })
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado para atualização."));
    }
    
    @Transactional
    public void atualizarUltimaCarteira(Long idUsuario, Long idCarteira) {
        usuarioRepository.findById(idUsuario)
            .ifPresent(usuario -> {
                usuario.setIdUltimaCarteira(idCarteira);
                usuarioRepository.save(usuario);
            });
    }

    @Transactional
    public void deletar(Long id) {
        usuarioRepository.deleteById(id);
    }
    
    public Optional<Usuario> buscarPorId(Long id) {
        return usuarioRepository.findById(id);
    }

    public Optional<Carteira> carregarCarteiraPrincipal(Usuario usuario) {
        return carteiraRepository.findByUsuario(usuario)
                .stream()
                .findFirst();
    }
}

