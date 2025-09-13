package br.com.projectSpring.gestio.controller;

import br.com.projectSpring.gestio.model.Carteira;
import br.com.projectSpring.gestio.model.Usuario;
import br.com.projectSpring.gestio.service.CarteiraService;
import br.com.projectSpring.gestio.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/gestioapi/carteiras")
public class CarteiraController {

    @Autowired
    private CarteiraService carteiraService;

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping("/{idUsuario}")
    public ResponseEntity<List<Carteira>> listarCarteirasDoUsuario(@PathVariable Long idUsuario) {
        Usuario usuario = usuarioService.buscarPorId(idUsuario)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado."));
        
        List<Carteira> carteiras = carteiraService.listarPorUsuario(usuario);
        return ResponseEntity.ok(carteiras);
    }

    @PostMapping("/")
    public ResponseEntity<Carteira> criarCarteira(@RequestBody Carteira carteira, HttpSession session) {
        Usuario usuarioLogado = getUsuarioLogado(session);

        Carteira novaCarteira = carteiraService.criarParaUsuario(usuarioLogado.getId(), carteira);
        
        usuarioService.atualizarUltimaCarteira(usuarioLogado.getId(), novaCarteira.getId());
        
        session.setAttribute("carteiraSessao", novaCarteira);

        List<Carteira> carteirasAtualizadas = carteiraService.listarPorUsuario(usuarioLogado);
        session.setAttribute("carteiras", carteirasAtualizadas);

        usuarioLogado.setIdUltimaCarteira(novaCarteira.getId());
        session.setAttribute("usuarioLogado", usuarioLogado);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(novaCarteira);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Carteira> atualizarCarteira(@PathVariable Long id, @RequestBody Carteira carteiraRequest, HttpSession session) {
        Usuario usuarioLogado = getUsuarioLogado(session);
        Carteira carteiraAtualizada = carteiraService.atualizar(id, carteiraRequest.getNome());
    
        atualizarCarteirasNaSessao(session, usuarioLogado);
    
        return ResponseEntity.ok(carteiraAtualizada);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarCarteira(@PathVariable Long id, HttpSession session) {
        Usuario usuarioLogado = getUsuarioLogado(session);
        carteiraService.deletar(id);

        atualizarCarteirasNaSessao(session, usuarioLogado);

        return ResponseEntity.noContent().build();
    }
    
    private Usuario getUsuarioLogado(HttpSession session) {
        Usuario usuarioLogado = (Usuario) session.getAttribute("usuarioLogado");
        if (usuarioLogado == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utilizador não autenticado.");
        }
        return usuarioLogado;
    }
    
    private void atualizarCarteirasNaSessao(HttpSession session, Usuario usuario) {
        List<Carteira> carteirasAtualizadas = carteiraService.listarPorUsuario(usuario);
        session.setAttribute("carteiras", carteirasAtualizadas);

        Carteira carteiraSessaoAntiga = (Carteira) session.getAttribute("carteiraSessao");
        Long idAntigo = (carteiraSessaoAntiga != null) ? carteiraSessaoAntiga.getId() : null;

        if (carteirasAtualizadas.isEmpty()) {
            session.removeAttribute("carteiraSessao");
            usuarioService.atualizarUltimaCarteira(usuario.getId(), null);
        } else {
            Optional<Carteira> novaCarteiraSessaoOpt = carteirasAtualizadas.stream()
                .filter(c -> c.getId().equals(idAntigo))
                .findFirst();
            
            Carteira novaCarteiraSessao = novaCarteiraSessaoOpt.orElse(carteirasAtualizadas.get(0));
            session.setAttribute("carteiraSessao", novaCarteiraSessao);
            
            if (!novaCarteiraSessao.getId().equals(usuario.getIdUltimaCarteira())) {
                usuarioService.atualizarUltimaCarteira(usuario.getId(), novaCarteiraSessao.getId());
            }
        }
    }
}

