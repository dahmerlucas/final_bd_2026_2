package model;

import java.math.BigDecimal;
import java.time.LocalDate;

// tabela biblioteca: ultima_sessao é null se o jogo nunca foi jogado
public class Biblioteca {
    private int id_conta;
    private int id_jogo;
    private BigDecimal horas_jogadas = BigDecimal.ZERO;
    private LocalDate ultima_sessao;

    public Biblioteca() {
    }

    public Biblioteca(int id_conta, int id_jogo, BigDecimal horas_jogadas, LocalDate ultima_sessao) {
        this.id_conta = id_conta;
        this.id_jogo = id_jogo;
        this.horas_jogadas = horas_jogadas;
        this.ultima_sessao = ultima_sessao;
    }

    public int getIdConta() {
        return id_conta;
    }

    public void setIdConta(int id_conta) {
        this.id_conta = id_conta;
    }

    public int getIdJogo() {
        return id_jogo;
    }

    public void setIdJogo(int id_jogo) {
        this.id_jogo = id_jogo;
    }

    public BigDecimal getHorasJogadas() {
        return horas_jogadas;
    }

    public void setHorasJogadas(BigDecimal horas_jogadas) {
        this.horas_jogadas = horas_jogadas;
    }

    public LocalDate getUltimaSessao() {
        return ultima_sessao;
    }

    public void setUltimaSessao(LocalDate ultima_sessao) {
        this.ultima_sessao = ultima_sessao;
    }
}
