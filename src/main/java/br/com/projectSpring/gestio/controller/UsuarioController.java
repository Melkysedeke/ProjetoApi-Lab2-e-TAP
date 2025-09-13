package br.com.projectSpring.gestio.controller;

import br.com.projectSpring.gestio.model.Carteira;
import br.com.projectSpring.gestio.model.Usuario;
import br.com.projectSpring.gestio.service.CarteiraService;
import br.com.projectSpring.gestio.service.UsuarioService;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;


@RestController
@RequestMapping("/gestioapi/usuarios")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;
    
    @Autowired
    private CarteiraService carteiraService;

    @PostMapping("/")
    public ResponseEntity<Usuario> cadastrar(@RequestBody Usuario usuario) {
        Usuario novoUsuario = usuarioService.cadastrar(usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(novoUsuario);
    }

    @PostMapping("/login")
    public ResponseEntity<Usuario> login(@RequestBody Usuario usuarioLogin, HttpSession session) {
        
        Usuario usuario = usuarioService.autenticar(usuarioLogin.getEmail(), usuarioLogin.getSenha())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "E-mail ou senha inválidos."));

        session.setAttribute("usuarioLogado", usuario);

        List<Carteira> carteiras = carteiraService.listarPorUsuario(usuario);
        session.setAttribute("carteiras", carteiras);

        Carteira carteiraPrincipal = null;
        if (!carteiras.isEmpty()) {
            Optional<Carteira> ultimaCarteiraOpt = carteiras.stream()
                .filter(c -> c.getId().equals(usuario.getIdUltimaCarteira()))
                .findFirst();

            carteiraPrincipal = ultimaCarteiraOpt.orElse(carteiras.get(0));
        }
        
        session.setAttribute("carteiraSessao", carteiraPrincipal);

        return ResponseEntity.ok(usuario);
    }

    @PostMapping("/selecionar-carteira/{idCarteira}")
    public ResponseEntity<Void> selecionarCarteira(@PathVariable Long idCarteira, HttpSession session) {
        Usuario usuarioLogado = (Usuario) session.getAttribute("usuarioLogado");
        if (usuarioLogado == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        usuarioService.atualizarUltimaCarteira(usuarioLogado.getId(), idCarteira);

        carteiraService.buscarPorId(idCarteira).ifPresent(carteira -> {
            session.setAttribute("carteiraSessao", carteira);
        });

        return ResponseEntity.ok().build();
    }


    @GetMapping("/{id}")
    public ResponseEntity<Usuario> buscarPorId(@PathVariable Long id) {
        Usuario usuario = usuarioService.buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado."));
        return ResponseEntity.ok(usuario);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Usuario> atualizar(@PathVariable Long id, @RequestBody Usuario usuarioRequest, HttpSession session) {
        usuarioRequest.setId(id); 

        Usuario usuarioAtualizado = usuarioService.atualizar(usuarioRequest);

        session.setAttribute("usuarioLogado", usuarioAtualizado);

        return ResponseEntity.ok(usuarioAtualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        usuarioService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}