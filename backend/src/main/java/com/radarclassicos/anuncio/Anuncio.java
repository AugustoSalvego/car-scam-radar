package com.radarclassicos.anuncio;

import com.radarclassicos.risco.SinaisDoAnuncio;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entidade JPA: cada objeto vira uma linha na tabela "anuncio".
 */
@Entity
@Table(name = "anuncio")
public class Anuncio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 500)
    private String link;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Modelo modelo;

    @Column(nullable = false)
    private Integer ano;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal preco;

    @Column(nullable = false, length = 80)
    private String cidade;

    private Integer quilometragem;

    /** Vendedor pede sinal ou Pix antes de você ver o carro. */
    private boolean pedeSinal;

    /** Vendedor não deixa ver o carro pessoalmente nem levar para vistoria. */
    private boolean recusaVisita;

    /** Perfil do vendedor foi criado há pouco tempo. */
    private boolean contaNova;

    /** Fotos sem placa, tiradas da internet ou repetidas em outros anúncios. */
    private boolean fotosSuspeitas;

    @Column(nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    protected Anuncio() {
        // exigido pelo JPA
    }

    public Anuncio(String link, Modelo modelo, Integer ano, BigDecimal preco, String cidade) {
        this.link = link;
        this.modelo = modelo;
        this.ano = ano;
        this.preco = preco;
        this.cidade = cidade;
    }

    @PrePersist
    void aoCriar() {
        this.criadoEm = LocalDateTime.now();
    }

    /** Junta tudo o que a análise de risco precisa saber deste anúncio. */
    public SinaisDoAnuncio sinais() {
        return new SinaisDoAnuncio(modelo, ano, preco, quilometragem, link,
                pedeSinal, recusaVisita, contaNova, fotosSuspeitas);
    }

    public Long getId() { return id; }
    public String getLink() { return link; }
    public Modelo getModelo() { return modelo; }
    public Integer getAno() { return ano; }
    public BigDecimal getPreco() { return preco; }
    public String getCidade() { return cidade; }
    public Integer getQuilometragem() { return quilometragem; }
    public boolean isPedeSinal() { return pedeSinal; }
    public boolean isRecusaVisita() { return recusaVisita; }
    public boolean isContaNova() { return contaNova; }
    public boolean isFotosSuspeitas() { return fotosSuspeitas; }
    public LocalDateTime getCriadoEm() { return criadoEm; }

    public void setLink(String link) { this.link = link; }
    public void setModelo(Modelo modelo) { this.modelo = modelo; }
    public void setAno(Integer ano) { this.ano = ano; }
    public void setPreco(BigDecimal preco) { this.preco = preco; }
    public void setCidade(String cidade) { this.cidade = cidade; }
    public void setQuilometragem(Integer quilometragem) { this.quilometragem = quilometragem; }
    public void setPedeSinal(boolean pedeSinal) { this.pedeSinal = pedeSinal; }
    public void setRecusaVisita(boolean recusaVisita) { this.recusaVisita = recusaVisita; }
    public void setContaNova(boolean contaNova) { this.contaNova = contaNova; }
    public void setFotosSuspeitas(boolean fotosSuspeitas) { this.fotosSuspeitas = fotosSuspeitas; }
}
