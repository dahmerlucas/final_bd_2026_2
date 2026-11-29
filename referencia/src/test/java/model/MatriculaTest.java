package model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;


public class MatriculaTest {

    //teste para calcular media ff
    @Test 
    public void deveClassificarAlunoComoAprovado(){

        Aluno aluno = new Aluno("Joao", "joaoUfrgs1923gmail.com","senha123", "00609682");
        Matricula matricula = new Matricula(aluno);

        matricula.adicionarAvaliacao(new Avaliacao("prova1", 7.0, 0.3));
        matricula.adicionarAvaliacao(new Avaliacao("prova2", 9.0, 0.7));

        matricula.atualizarEstado();

        assertEquals(EstadoMatricula.APROVADO, matricula.getEstado());
    }

    @Test 
    public void deveClassificarAlunoComoReprovado(){

        Aluno aluno = new Aluno("Joao", "joaoUfrgs1923gmail.com","senha123", "00609682");
        Matricula matricula = new Matricula(aluno);

        matricula.adicionarAvaliacao(new Avaliacao("prova1", 7.0, 0.3));
        matricula.adicionarAvaliacao(new Avaliacao("prova2", 5.0, 0.7));

        matricula.atualizarEstado();

        assertEquals(EstadoMatricula.REPROVADO, matricula.getEstado());
    }

    @Test
    public void deveConstarComoCursandoOAlunoNovo(){

        Aluno aluno = new Aluno("Joao", "joaoUfrgs1923gmail.com","senha123", "00609682");
        Matricula matricula = new Matricula(aluno);

        assertEquals(EstadoMatricula.CURSANDO, matricula.getEstado());
    }

    @Test 
    public void deveAdicionarAvaliacoesNoPortifolioDoAluno(){

        Aluno aluno = new Aluno("Joao", "joaoUfrgs1923gmail.com","senha123", "00609682");
        Matricula matricula = new Matricula(aluno);

        Avaliacao prova1 = new Avaliacao("Prova1", 7.0,0.3);
        Avaliacao prova2 = new Avaliacao("Prova2", 5.0,0.7);

        matricula.adicionarAvaliacao(prova1);
        matricula.adicionarAvaliacao(prova2);

        List<Avaliacao> esperadas = List.of(prova1,prova2);

        assertEquals(esperadas, matricula.getAvaliacoes());
    }

    @Test
    public void deveCalcularAMediaCorretamente(){

        Aluno aluno = new Aluno("Joao", "joaoUfrgs1923gmail.com","senha123", "00609682");
        Matricula matricula = new Matricula(aluno);

        matricula.adicionarAvaliacao(new Avaliacao("prova1", 7.0, 0.3));
        matricula.adicionarAvaliacao(new Avaliacao("prova2", 9.0, 0.7));

        matricula.atualizarEstado();

        assertEquals(8.4, matricula.getMedia());

    }


    
}
