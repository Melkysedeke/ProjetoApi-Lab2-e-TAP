package br.com.projectSpring.gestio.controller;

import br.com.projectSpring.gestio.model.Carteira;
import br.com.projectSpring.gestio.model.Investimento;
import br.com.projectSpring.gestio.service.InvestimentoService;
import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/gestioapi/investimentos")
public class InvestimentoController {

    @Autowired
    private InvestimentoService investimentoService;
    
    @PostMapping("/{idCarteira}")
    public ResponseEntity<Investimento> criarInvestimento(HttpSession session, @RequestBody Investimento investimento) {
    	Carteira carteiraSessao = getCarteiraDaSessao(session);
    	Investimento novoInvestimento = investimentoService.criar(carteiraSessao.getId(), investimento);
        return ResponseEntity.status(HttpStatus.CREATED).body(novoInvestimento);
    }

    @GetMapping("/carteira/{idCarteira}")
    public ResponseEntity<List<Investimento>> listarPorCarteira(@PathVariable Long idCarteira) {
        List<Investimento> investimentos = investimentoService.listarPorCarteira(idCarteira);
        return ResponseEntity.ok(investimentos);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Investimento> atualizarInvestimento(@PathVariable Long id, @RequestBody Investimento investimento) {
        Investimento investimentoAtualizado = investimentoService.atualizar(id, investimento);
        return ResponseEntity.ok(investimentoAtualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarInvestimento(@PathVariable Long id) {
        investimentoService.deletar(id);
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