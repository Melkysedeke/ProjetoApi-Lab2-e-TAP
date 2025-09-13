package br.com.projectSpring.gestio.service;

import br.com.projectSpring.gestio.model.Carteira;
import br.com.projectSpring.gestio.model.Movimentacao;
import br.com.projectSpring.gestio.repository.MovimentacaoRepository;
import br.com.projectSpring.gestio.repository.CarteiraRepository;
import br.com.projectSpring.gestio.repository.CategoriaRepository; // Import necessário
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class MovimentacaoService {

    @Autowired
    private MovimentacaoRepository movimentacaoRepository;
    
    @Autowired
    private CarteiraRepository carteiraRepository;

    // Injetamos o CategoriaRepository para poder buscar as categorias
    @Autowired
    private CategoriaRepository categoriaRepository;

    @Transactional
    public Movimentacao criar(Long idCarteira, Movimentacao movimentacao) {
        Carteira carteira = carteiraRepository.findById(idCarteira)
                .orElseThrow(() -> new IllegalArgumentException("Carteira não encontrada."));
        
        // Buscamos a categoria completa para garantir a consistência dos dados
        categoriaRepository.findById(movimentacao.getCategoria().getId())
                .ifPresent(movimentacao::setCategoria);

        movimentacao.setCarteira(carteira);
        return movimentacaoRepository.save(movimentacao);
    }
    
    public List<Movimentacao> listarPorCarteira(Long idCarteira) {
        Carteira carteira = carteiraRepository.findById(idCarteira)
                .orElseThrow(() -> new IllegalArgumentException("Carteira não encontrada."));
        
        return movimentacaoRepository.findByCarteiraOrderByDataDesc(carteira);
    }
    
    @Transactional
    public Movimentacao atualizar(Long id, Movimentacao movimentacaoAtualizada) {
        return movimentacaoRepository.findById(id)
                .map(movimentacaoExistente -> {
                    movimentacaoExistente.setTipo(movimentacaoAtualizada.getTipo());
                    movimentacaoExistente.setDescricao(movimentacaoAtualizada.getDescricao());
                    movimentacaoExistente.setValor(movimentacaoAtualizada.getValor());
                    movimentacaoExistente.setData(movimentacaoAtualizada.getData());
                    movimentacaoExistente.setFormaPagamento(movimentacaoAtualizada.getFormaPagamento());
                    
                    categoriaRepository.findById(movimentacaoAtualizada.getCategoria().getId())
                        .ifPresent(movimentacaoExistente::setCategoria);

                    return movimentacaoRepository.save(movimentacaoExistente);
                })
                .orElseThrow(() -> new IllegalArgumentException("Movimentação não encontrada."));
    }

    @Transactional
    public void deletar(Long id) {
        movimentacaoRepository.deleteById(id);
    }

    public BigDecimal somarPorTipo(Long idCarteira, String tipo) {
        Carteira carteira = carteiraRepository.findById(idCarteira)
                .orElseThrow(() -> new IllegalArgumentException("Carteira não encontrada."));
        return movimentacaoRepository.somarPorTipo(carteira, tipo);
    }
}
