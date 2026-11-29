package model;

import java.math.BigDecimal;

// jogo como aparece na loja (somente leitura): generos e nota_media são null se o jogo não tiver nenhum(a)
public record JogoLoja(
        int id_jogo,
        String titulo,
        String desenvolvedora,
        String generos,
        BigDecimal preco,
        BigDecimal nota_media,
        int total_avaliacoes,
        boolean possui) {
}
