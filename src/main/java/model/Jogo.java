package model;

import java.math.BigDecimal;

// tabela jogo
public class Jogo {
    private int id_jogo;
    private int id_desenvolvedora;
    private String titulo;
    private BigDecimal preco;

    public Jogo() {
    }

    // sem id: para inserções, em que o banco gera a chave
    public Jogo(int id_desenvolvedora, String titulo, BigDecimal preco) {
        this.id_desenvolvedora = id_desenvolvedora;
        this.titulo = titulo;
        this.preco = preco;
    }

    public Jogo(int id_jogo, int id_desenvolvedora, String titulo, BigDecimal preco) {
        this.id_jogo = id_jogo;
        this.id_desenvolvedora = id_desenvolvedora;
        this.titulo = titulo;
        this.preco = preco;
    }

    public int getIdJogo() {
        return id_jogo;
    }

    public void setIdJogo(int id_jogo) {
        this.id_jogo = id_jogo;
    }

    public int getIdDesenvolvedora() {
        return id_desenvolvedora;
    }

    public void setIdDesenvolvedora(int id_desenvolvedora) {
        this.id_desenvolvedora = id_desenvolvedora;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public void setPreco(BigDecimal preco) {
        this.preco = preco;
    }
}
