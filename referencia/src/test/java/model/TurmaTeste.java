package model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class TurmaTeste {

    @Test //testando a matricula de um aluno
    public void deveCadastrarAlunoNaTurma(){

        Disciplina calculo = new Disciplina("mat0111", "Calculo", 6, null);
        Professor professor = new Professor("Vinicius", "ViniciusUfrgs@gmal,com", "12345", "matematica");
        Turma turmaA1 = new Turma(3.0, calculo, professor);
        Aluno aluno1 = new Aluno("Jeff", "jeff1703@gmail,com", "12345", "0000064");

        Matricula matricula = new Matricula(aluno1);

        turmaA1.matricular(matricula);

        assertEquals(1.0, turmaA1.getMatriculas().size());
        assertTrue(turmaA1.getMatriculas().contains(matricula));

    }

    @Test //vendo se ao fechar a turma o aluno vai ter sua media final calculada
    public void deveConseguirFecharTurmaTambemAtualizarEstadoDeMatricula(){

        Disciplina calculo = new Disciplina("mat0111", "Calculo", 6, null);
        Professor professor = new Professor("Vinicius", "ViniciusUfrgs@gmal,com", "12345", "matematica");
        Turma turmaA1 = new Turma(3.0, calculo, professor);
        Aluno aluno1 = new Aluno("Jeff", "jeff1703@gmail,com", "12345", "0000064");

        Matricula matricula = new Matricula(aluno1);
        turmaA1.matricular(matricula);

        professor.fecharTurma(turmaA1);

        assertFalse(turmaA1.isAberta());
        assertEquals(EstadoMatricula.REPROVADO , matricula.getEstado());


    }

    @Test //o aluno nao deve poder se matricular em uma turma que ja está fechada
    public void deveLancarErroAoMatricularAlunoEmUmaTurmaFechada(){

        Disciplina calculo = new Disciplina("mat0111", "Calculo", 6, null);
        Professor professor = new Professor("Vinicius", "ViniciusUfrgs@gmal,com", "12345", "matematica");
        Turma turmaA1 = new Turma(3.0, calculo, professor);
        Aluno aluno1 = new Aluno("Jeff", "jeff1703@gmail,com", "12345", "0000064");

        Matricula matricula = new Matricula(aluno1);
        professor.fecharTurma(turmaA1);

        assertThrows(IllegalStateException.class, () -> turmaA1.matricular(matricula));


    }

    @Test // a turma nao pode ter um aluno duplicado
    public void deveLancarErroAoMatricularAlunoEmUmaTurmaOndeJaParticipa(){

        Disciplina calculo = new Disciplina("mat0111", "Calculo", 6, null);
        Professor professor = new Professor("Vinicius", "ViniciusUfrgs@gmal,com", "12345", "matematica");
        Turma turmaA1 = new Turma(3.0, calculo, professor);
        Aluno aluno1 = new Aluno("Jeff", "jeff1703@gmail,com", "12345", "0000064");

        Matricula matricula = new Matricula(aluno1);
        turmaA1.matricular(matricula);

        assertThrows(IllegalArgumentException.class, () -> turmaA1.matricular(matricula));
    }

    @Test 
    public void deveLancarErroAoMatricularAlunoComMatriculaNull(){

        Disciplina calculo = new Disciplina("mat0111", "Calculo", 6, null);
        Professor professor = new Professor("Vinicius", "ViniciusUfrgs@gmal,com", "12345", "matematica");
        Turma turmaA1 = new Turma(3.0, calculo, professor);

        Matricula matricula = new Matricula(null);
        turmaA1.matricular(matricula);

        assertThrows(NullPointerException.class, () -> turmaA1.matricular(matricula));
    }

    @Test
    public void deveCalcularMediaDaTurmaCorretamente(){

        Disciplina calculo = new Disciplina("mat0111", "Calculo", 6, null);
        Professor professor = new Professor("Vinicius", "ViniciusUfrgs@gmal,com", "12345", "matematica");
        Turma turmaA1 = new Turma(3.0, calculo, professor);


        Aluno aluno1 = new Aluno("Isadora", "Isadorapicapau1012@gmail,com", "12345", "6666666");
        Matricula matricula1 = new Matricula(aluno1);

        Avaliacao prova1 = new Avaliacao("Prova1", 7.0,0.3);//2,1
        Avaliacao prova2 = new Avaliacao("Prova2", 5.0,0.7);//3,5
        //5,6
        matricula1.adicionarAvaliacao(prova1);
        matricula1.adicionarAvaliacao(prova2);
        turmaA1.matricular(matricula1);


        Aluno aluno2 = new Aluno("Maria", "donaMaria0511@gmail,com", "12345", "9999999");
        Matricula matricula2 = new Matricula(aluno2);

        Avaliacao prova3 = new Avaliacao("Prova3", 10.0,0.3);//3,0
        Avaliacao prova4 = new Avaliacao("Prova4", 9.0,0.7);//6,3
        //9,3
        matricula2.adicionarAvaliacao(prova3);
        matricula2.adicionarAvaliacao(prova4);
        turmaA1.matricular(matricula2);


        Aluno aluno3 = new Aluno("Luis", "luisManhatam123@gmail,com", "12345", "7777777");
        Matricula matricula3 = new Matricula(aluno3);

        Avaliacao prova5 = new Avaliacao("Prova5", 5.0,0.3);//1,5
        Avaliacao prova6 = new Avaliacao("Prova6", 7.0,0.7);//4,9
        //6,4
        matricula3.adicionarAvaliacao(prova5);
        matricula3.adicionarAvaliacao(prova6);
        turmaA1.matricular(matricula3);

        assertEquals(7.1, turmaA1.calcularMediaDaTurma());
    }
    
}
