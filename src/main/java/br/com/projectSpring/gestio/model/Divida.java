package br.com.projectSpring.gestio.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "dividas")
public class Divida {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_divida")
    private Long id;

    @Column(nullable = false, length = 50)
    private String tipo;

    @Column(length = 255)
    private String descricao;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valor;

    @Column(name = "data_criacao", updatable = false)
    private LocalDate dataCriacao;

    @Column(name = "data_vencimento")
    private LocalDate dataVencimento; // Alterado

    @Column(name = "data_quitacao")
    private LocalDate dataQuitacao; // Alterado

    public enum StatusDivida {
        PENDENTE,
        PAGO
    }

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private StatusDivida status; // Alterado

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_carteira", nullable = false, referencedColumnName = "id_carteira")
    private Carteira carteira;

    @PrePersist
    protected void onCreate() {
        this.dataCriacao = LocalDate.now();
    }
    
    // Getters e Setters
    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }

    public LocalDate getDataCriacao() { return dataCriacao; }
    public void setDataCriacao(LocalDate dataCriacao) { this.dataCriacao = dataCriacao; }

    public LocalDate getDataVencimento() { return dataVencimento; }
    public void setDataVencimento(LocalDate dataVencimento) { this.dataVencimento = dataVencimento; }

    public LocalDate getDataQuitacao() { return dataQuitacao; }
    public void setDataQuitacao(LocalDate dataQuitacao) { this.dataQuitacao = dataQuitacao; }

    public StatusDivida getStatus() { return status; }
    public void setStatus(StatusDivida status) { this.status = status; }

    public Carteira getCarteira() { return carteira; }
    public void setCarteira(Carteira carteira) { this.carteira = carteira; }
}