package model;

import java.math.BigDecimal;

// filtros da loja, que podem ser combinados: um campo null significa que aquele filtro não é aplicado
public record FiltroLoja(
        BigDecimal preco_minimo,
        BigDecimal preco_maximo,
        Genero genero,
        Desenvolvedora desenvolvedora,
        BigDecimal nota_minima) {

    public static final FiltroLoja NENHUM = new FiltroLoja(null, null, null, null, null);

    public FiltroLoja comPreco(BigDecimal minimo, BigDecimal maximo) {
        return new FiltroLoja(minimo, maximo, genero, desenvolvedora, nota_minima);
    }

    public FiltroLoja comGenero(Genero novo) {
        return new FiltroLoja(preco_minimo, preco_maximo, novo, desenvolvedora, nota_minima);
    }

    public FiltroLoja comDesenvolvedora(Desenvolvedora nova) {
        return new FiltroLoja(preco_minimo, preco_maximo, genero, nova, nota_minima);
    }

    public FiltroLoja comNotaMinima(BigDecimal nova) {
        return new FiltroLoja(preco_minimo, preco_maximo, genero, desenvolvedora, nova);
    }
}
