package model;

import java.time.LocalDate;

// tabela avaliacao: comentario pode ser null, nota vai de 1 a 5
public class Avaliacao {
    private int id_jogo;
    private int id_conta;
    private int nota;
    private String comentario;
    private LocalDate data_avaliacao;

    public Avaliacao() {
    }

    public Avaliacao(int id_jogo, int id_conta, int nota, String comentario, LocalDate data_avaliacao) {
        this.id_jogo = id_jogo;
        this.id_conta = id_conta;
        this.nota = nota;
        this.comentario = comentario;
        this.data_avaliacao = data_avaliacao;
    }

    public int getIdJogo() {
        return id_jogo;
    }

    public void setIdJogo(int id_jogo) {
        this.id_jogo = id_jogo;
    }

    public int getIdConta() {
        return id_conta;
    }

    public void setIdConta(int id_conta) {
        this.id_conta = id_conta;
    }

    public int getNota() {
        return nota;
    }

    public void setNota(int nota) {
        this.nota = nota;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }

    public LocalDate getDataAvaliacao() {
        return data_avaliacao;
    }

    public void setDataAvaliacao(LocalDate data_avaliacao) {
        this.data_avaliacao = data_avaliacao;
    }
}
