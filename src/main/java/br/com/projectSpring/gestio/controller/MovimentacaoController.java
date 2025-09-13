package br.com.projectSpring.gestio.controller;

import br.com.projectSpring.gestio.model.Carteira;
import br.com.projectSpring.gestio.model.Movimentacao;
import br.com.projectSpring.gestio.service.MovimentacaoService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/gestioapi/movimentacoes")
public class MovimentacaoController {

    @Autowired
    private MovimentacaoService movimentacaoService;

    @PostMapping("/")
    public ResponseEntity<Movimentacao> criarMovimentacao(@RequestBody Movimentacao movimentacao, HttpSession session) {
        Carteira carteiraSessao = getCarteiraDaSessao(session);
        Movimentacao novaMovimentacao = movimentacaoService.criar(carteiraSessao.getId(), movimentacao);
        return ResponseEntity.status(HttpStatus.CREATED).body(novaMovimentacao);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Movimentacao> atualizarMovimentacao(@PathVariable Long id, @RequestBody Movimentacao movimentacaoRequest, HttpSession session) {
        getCarteiraDaSessao(session);
        
        Movimentacao movimentacaoAtualizada = movimentacaoService.atualizar(id, movimentacaoRequest);
        return ResponseEntity.ok(movimentacaoAtualizada);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarMovimentacao(@PathVariable Long id) {
        movimentacaoService.deletar(id);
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

