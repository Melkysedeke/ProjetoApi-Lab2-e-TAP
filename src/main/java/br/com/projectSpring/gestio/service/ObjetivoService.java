// Em service/ObjetivoService.java

package br.com.projectSpring.gestio.service;

import br.com.projectSpring.gestio.model.Carteira;
import br.com.projectSpring.gestio.model.Objetivo;
import br.com.projectSpring.gestio.repository.CarteiraRepository;
import br.com.projectSpring.gestio.repository.ObjetivoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class ObjetivoService {

    @Autowired
    private ObjetivoRepository objetivoRepository;
    
    @Autowired
    private CarteiraRepository carteiraRepository;

    @Transactional
    public Objetivo criar(Long idCarteira, Objetivo objetivo) {
        Carteira carteira = carteiraRepository.findById(idCarteira)
                .orElseThrow(() -> new IllegalArgumentException("Carteira não encontrada para o ID: " + idCarteira));
        
        objetivo.setCarteira(carteira);

        return objetivoRepository.save(objetivo);
    }
    
    public List<Objetivo> listarPorCarteira(Long idCarteira) {
        Carteira carteira = carteiraRepository.findById(idCarteira)
                .orElseThrow(() -> new IllegalArgumentException("Carteira não encontrada."));
        return objetivoRepository.findByCarteiraOrderByPrazoAsc(carteira);
    }
    
    @Transactional
    public Objetivo atualizar(Long id, Objetivo objetivoAtualizado) {
        Objetivo objetivoExistente = objetivoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Objetivo não encontrado."));

        objetivoExistente.setNome(objetivoAtualizado.getNome());
        objetivoExistente.setDescricao(objetivoAtualizado.getDescricao());
        objetivoExistente.setValorObjetivo(objetivoAtualizado.getValorObjetivo());
        objetivoExistente.setValorAtual(objetivoAtualizado.getValorAtual());
        objetivoExistente.setPrazo(objetivoAtualizado.getPrazo());
        objetivoExistente.setStatus(objetivoAtualizado.getStatus());
        
        return objetivoRepository.save(objetivoExistente);
    }
    
    public Double calcularProgressoTotal(Long idCarteira) {
        Carteira carteira = carteiraRepository.findById(idCarteira)
                .orElseThrow(() -> new IllegalArgumentException("Carteira não encontrada."));
        
        List<Objetivo> objetivos = objetivoRepository.findByCarteiraOrderByPrazoAsc(carteira);

        if (objetivos.isEmpty()) {
            return 0.0;
        }

        BigDecimal valorTotalAtual = objetivos.stream()
                .map(Objetivo::getValorAtual)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal valorTotalObjetivo = objetivos.stream()
                .map(Objetivo::getValorObjetivo)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (valorTotalObjetivo.compareTo(BigDecimal.ZERO) == 0) {
            return 0.0;
        }

        BigDecimal progresso = valorTotalAtual.divide(valorTotalObjetivo, 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"));

        return progresso.doubleValue();
    }

    @Transactional
    public void deletar(Long id) {
        if (!objetivoRepository.existsById(id)) {
            throw new IllegalArgumentException("Objetivo não encontrado para o ID: " + id);
        }
        objetivoRepository.deleteById(id);
    }
}