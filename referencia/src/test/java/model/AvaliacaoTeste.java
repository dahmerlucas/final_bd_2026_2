package model;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

public class AvaliacaoTeste {

    @Test 
    public void deveLancarExcecaoAoAdicionarNotaNegativa(){
        assertThrows(IllegalArgumentException.class, () -> new Avaliacao("prova1", -19, 4));
    }
    
    @Test 
    public void deveLancarExcecaoAoAdicionarPesoNegativo(){
        assertThrows(IllegalArgumentException.class, () -> new Avaliacao("prova1", 10, -4));
    }
}
