package model;

import java.time.LocalDate;

// avaliação com o username de quem avaliou (somente leitura): comentario pode ser null
public record AvaliacaoDetalhada(
        String username,
        int nota,
        String comentario,
        LocalDate data_avaliacao) {
}
