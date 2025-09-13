package br.com.projectSpring.gestio.controller;

import br.com.projectSpring.gestio.model.Carteira;
import br.com.projectSpring.gestio.model.Objetivo;
import br.com.projectSpring.gestio.service.ObjetivoService;
import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/gestioapi/objetivos")
public class ObjetivoController {

    @Autowired
    private ObjetivoService objetivoService;
    
    @PostMapping("/")
    public ResponseEntity<Objetivo> criarObjetivo(HttpSession session, @RequestBody Objetivo objetivo) {
    	Carteira carteiraSessao = getCarteiraDaSessao(session);
    	Objetivo novoObjetivo = objetivoService.criar(carteiraSessao.getId(), objetivo);
        return ResponseEntity.status(HttpStatus.CREATED).body(novoObjetivo);
    }

    @GetMapping("/carteira/{idCarteira}")
    public ResponseEntity<List<Objetivo>> listarPorCarteira(@PathVariable Long idCarteira) {
        List<Objetivo> objetivos = objetivoService.listarPorCarteira(idCarteira);
        return ResponseEntity.ok(objetivos);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Objetivo> atualizarObjetivo(@PathVariable Long id, @RequestBody Objetivo objetivo) {
        Objetivo objetivoAtualizado = objetivoService.atualizar(id, objetivo);
        return ResponseEntity.ok(objetivoAtualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarObjetivo(@PathVariable Long id) {
        objetivoService.deletar(id);
        return ResponseEntity.noContent().build();
    }
    
    private Carteira getCarteiraDaSessao(HttpSession session) {
        Carteira carteiraSessao = (Carteira) session.getAttribute("carteiraSessao");
        if (carteiraSessao == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nenhuma carteira selecionada.");
        }
        return carteiraSessao;
    }
}