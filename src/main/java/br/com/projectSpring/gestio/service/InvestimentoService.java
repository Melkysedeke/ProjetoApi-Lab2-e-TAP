package br.com.projectSpring.gestio.service;

import br.com.projectSpring.gestio.model.Carteira;
import br.com.projectSpring.gestio.model.Investimento;
import br.com.projectSpring.gestio.repository.CarteiraRepository;
import br.com.projectSpring.gestio.repository.InvestimentoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.util.List;

@Service
public class InvestimentoService {

    @Autowired
    private InvestimentoRepository investimentoRepository;
    
    @Autowired
    private CarteiraRepository carteiraRepository;

    @Transactional
    public Investimento criar(Long idCarteira, Investimento investimento) {
        Carteira carteira = carteiraRepository.findById(idCarteira)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Carteira não encontrada."));
        investimento.setCarteira(carteira);
        return investimentoRepository.save(investimento);
    }
   
    public List<Investimento> listarPorCarteira(Long idCarteira) {
        Carteira carteira = carteiraRepository.findById(idCarteira)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Carteira não encontrada."));
        return investimentoRepository.findByCarteiraOrderByDataCriacaoDesc(carteira);
    }
    
    @Transactional
    public Investimento atualizar(Long id, Investimento investimentoAtualizado) {
        return investimentoRepository.findById(id)
                .map(investimentoExistente -> {
                    investimentoExistente.setTipo(investimentoAtualizado.getTipo());
                    investimentoExistente.setValor(investimentoAtualizado.getValor());
                    investimentoExistente.setQuantidade(investimentoAtualizado.getQuantidade());
                    investimentoExistente.setDataVencimento(investimentoAtualizado.getDataVencimento());
                    
                    return investimentoRepository.save(investimentoExistente);
                })
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Investimento não encontrado."));
    }

    @Transactional
    public void deletar(Long id) {
        if (!investimentoRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Investimento não encontrado.");
        }
        investimentoRepository.deleteById(id);
    }

    public BigDecimal somarInvestimentos(Long idCarteira) {
        Carteira carteira = carteiraRepository.findById(idCarteira)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Carteira não encontrada."));
        
        BigDecimal total = investimentoRepository.somarInvestimentos(carteira);
        return total != null ? total : BigDecimal.ZERO;
    }
}