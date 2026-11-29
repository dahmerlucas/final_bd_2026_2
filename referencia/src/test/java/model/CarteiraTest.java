package model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class CarteiraTest {

    //Testa construtor
    @Test
    public void deveLancarExcecaoAoCriarComSaldoNegativo() {
        assertThrows(IllegalArgumentException.class, () -> new Carteira(-10));
    }

    //Testa adicionarSaldo()
    @Test
    public void deveAdicionarSaldoNaCarteira(){
        Carteira carteira = new Carteira();

        carteira.adicionarSaldo(10);
        assertEquals(10, carteira.getSaldo());
    }

    @Test
    public void deveLancarExcecaoAoAdicionarSaldoNegativo() {
        Carteira carteira = new Carteira();
        assertThrows(IllegalArgumentException.class, () -> carteira.adicionarSaldo(-10));
    }

    //Testa debitarSaldo
    @Test
    public void deveLancarExcecaoAoDebitarSaldoNegativo() {
        Carteira carteira = new Carteira(100);
        assertThrows(IllegalArgumentException.class, () -> carteira.debitarSaldo(-10));
    }

    @Test
    public void deveLancarExcecaoAoDebitarSemSaldoSuficiente() {
        Carteira carteira = new Carteira(10);
        assertThrows(IllegalStateException.class, () -> carteira.debitarSaldo(11));
    }

}
