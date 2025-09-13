package br.com.projectSpring.gestio.service;

import br.com.projectSpring.gestio.model.Carteira;
import br.com.projectSpring.gestio.model.Divida;
import br.com.projectSpring.gestio.repository.CarteiraRepository;
import br.com.projectSpring.gestio.repository.DividaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.util.List;

@Service
public class DividaService {

    @Autowired
    private DividaRepository dividaRepository;
    
    @Autowired
    private CarteiraRepository carteiraRepository;

    @Transactional
    public Divida criar(Long idCarteira, Divida divida) {
        Carteira carteira = carteiraRepository.findById(idCarteira)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Carteira não encontrada."));
        
        divida.setCarteira(carteira);
        return dividaRepository.save(divida);
    }
    
    public List<Divida> listarPorCarteira(Long idCarteira) {
        // Encontra a carteira
        Carteira carteira = carteiraRepository.findById(idCarteira)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Carteira não encontrada."));
        
        return dividaRepository.findByCarteiraOrderByDataCriacaoDesc(carteira);
    }
    
    @Transactional
    public Divida atualizar(Long id, Divida dividaAtualizada) {
        return dividaRepository.findById(id)
                .map(dividaExistente -> {
                    dividaExistente.setTipo(dividaAtualizada.getTipo());
                    dividaExistente.setDescricao(dividaAtualizada.getDescricao());
                    dividaExistente.setValor(dividaAtualizada.getValor());
                    dividaExistente.setDataVencimento(dividaAtualizada.getDataVencimento());
                    dividaExistente.setDataQuitacao(dividaAtualizada.getDataQuitacao());
                    dividaExistente.setStatus(dividaAtualizada.getStatus());
                    
                    return dividaRepository.save(dividaExistente);
                })
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Dívida não encontrada."));
    }

    @Transactional
    public void deletar(Long id) {
        if (!dividaRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Dívida não encontrada.");
        }
        dividaRepository.deleteById(id);
    }

    public BigDecimal somarDividasPendentes(Long idCarteira) {
        Carteira carteira = carteiraRepository.findById(idCarteira)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Carteira não encontrada."));
        
        BigDecimal total = dividaRepository.somarDividasPendentes(carteira);
        return total != null ? total : BigDecimal.ZERO;
    }
}