package model;
import controller.ControleNota;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;

public class ControleNotaTest{

    private ControleNota controleNota;
    private Professor professor;
    private Disciplina disciplina;

    @BeforeEach
    public void criacaoObjetos(){
        this.controleNota = new ControleNota();
        this.professor = new Professor("Fred", "fred123@gmail.com", "senha123", "informatica");
        this.disciplina = new Disciplina("INF123123", "PAA", 4, null);
    }

    @Test 
    public void deveLancarExcecaoCasoAlunoNulo(){
        Avaliacao avaliacao = new Avaliacao("prova 1", 10.0, 0.3);
        Aluno aluno = null;
        Turma turma = new Turma(3.0, disciplina, professor);

        assertThrows(IllegalArgumentException.class, ()-> controleNota.lancarNota(turma, aluno, avaliacao));
    }
    
    @Test
    public void deveLancarExcecaoCasoTurmaNulo(){
        Avaliacao avaliacao = new Avaliacao("prova 1", 10.0, 0.3);
        Aluno aluno = new Aluno("Joao", "joaoUfrgs1923gmail.com","senha123", "00609682");;
        Turma turma = null;

        assertThrows(IllegalArgumentException.class, ()-> controleNota.lancarNota(turma, aluno, avaliacao));
    }

    @Test
    public void deveLancarExcecaoCasoAvaliacaoNulo(){
        Avaliacao avaliacao = null;
        Aluno aluno = new Aluno("Joao", "joaoUfrgs1923gmail.com","senha123", "00609682");;
        Turma turma = new Turma(3.0, disciplina, professor);

        assertThrows(IllegalArgumentException.class, ()-> controleNota.lancarNota(turma, aluno, avaliacao));
    }

    @Test
    public void deveLancarExcecaoCasoTurmaEstiverFechada(){
        Avaliacao avaliacao = new Avaliacao("prova 1", 10.0, 0.3);
        Aluno aluno = new Aluno("Joao", "joaoUfrgs1923gmail.com","senha123", "00609682");;
        Turma turma = new Turma(3.0, disciplina, professor);

        turma.fecharTurma();

        assertThrows(IllegalStateException.class, ()-> controleNota.lancarNota(turma, aluno, avaliacao));

    }

    @Test
    public void deveCalcularAMediaCorretamente(){

        Turma turma = new Turma(3.0, disciplina, professor);

        Aluno aluno = new Aluno("Joao", "joaoUfrgs1923gmail.com","senha123", "00609682");
        Matricula matricula = new Matricula(aluno);

        turma.matricular(matricula);

        matricula.adicionarAvaliacao(new Avaliacao("prova1", 7.0, 0.3));
        matricula.adicionarAvaliacao(new Avaliacao("prova2", 9.0, 0.7));

        controleNota.calcularMediaAluno(turma, aluno);
        assertEquals(8.4, matricula.getMedia());

    }
}
