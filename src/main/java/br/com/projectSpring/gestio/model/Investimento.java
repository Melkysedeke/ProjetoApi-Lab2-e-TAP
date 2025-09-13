package br.com.projectSpring.gestio.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate; // Import correto

@Entity
@Table(name = "investimentos")
public class Investimento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_investimento")
    private Long id;

    @Column(nullable = false, length = 100)
    private String tipo;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valor;

    @Column(nullable = false, precision = 10, scale = 4)
    private BigDecimal quantidade;

    @Column(name = "data_criacao", nullable = false, updatable = false)
    private LocalDate dataCriacao;

    @Column(name = "data_vencimento")
    private LocalDate dataVencimento;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_carteira", nullable = false, referencedColumnName = "id_carteira")
    private Carteira carteira;
    
    public Investimento() {}


    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }

    public BigDecimal getQuantidade() { return quantidade; } // ALTERADO
    public void setQuantidade(BigDecimal quantidade) { this.quantidade = quantidade; } // ALTERADO

    public LocalDate getDataCriacao() { return dataCriacao; } // ALTERADO
    public void setDataCriacao(LocalDate dataCriacao) { this.dataCriacao = dataCriacao; } // ALTERADO

    public LocalDate getDataVencimento() { return dataVencimento; } // ALTERADO
    public void setDataVencimento(LocalDate dataVencimento) { this.dataVencimento = dataVencimento; } // ALTERADO

    public Carteira getCarteira() { return carteira; }
    public void setCarteira(Carteira carteira) { this.carteira = carteira; }
}