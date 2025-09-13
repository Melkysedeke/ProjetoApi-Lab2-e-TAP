package br.com.projectSpring.gestio.controller;

import br.com.projectSpring.gestio.model.Carteira;
import br.com.projectSpring.gestio.model.Divida;
import br.com.projectSpring.gestio.service.DividaService;
import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/gestioapi/dividas")
public class DividaController {

    @Autowired
    private DividaService dividaService;
    
    @PostMapping("/")
    public ResponseEntity<Divida> criarDivida( HttpSession session,@RequestBody Divida divida) {
    	Carteira carteiraSessao = getCarteiraDaSessao(session);
        Divida novaDivida = dividaService.criar(carteiraSessao.getId(), divida);
        return ResponseEntity.status(HttpStatus.CREATED).body(novaDivida);
    }

    @GetMapping("/carteira/{idCarteira}")
    public ResponseEntity<List<Divida>> listarPorCarteira(@PathVariable Long idCarteira) {
        List<Divida> dividas = dividaService.listarPorCarteira(idCarteira);
        return ResponseEntity.ok(dividas);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Divida> atualizarDivida(@PathVariable Long id, @RequestBody Divida divida) {
        Divida dividaAtualizada = dividaService.atualizar(id, divida);
        return ResponseEntity.ok(dividaAtualizada);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarDivida(@PathVariable Long id) {
        dividaService.deletar(id);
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