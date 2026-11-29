package model;

import java.math.BigDecimal;
import java.time.LocalDate;

// linha da visão biblioteca_detalhada (somente leitura): ultima_sessao é null se o jogo nunca foi jogado
public record BibliotecaDetalhada(
        int id_jogo,
        String titulo,
        String desenvolvedora,
        BigDecimal horas_jogadas,
        LocalDate ultima_sessao) {
}
