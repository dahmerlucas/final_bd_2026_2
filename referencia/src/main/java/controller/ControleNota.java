package controller;

import model.Aluno;
import model.Avaliacao;
import model.Turma;
import model.Matricula;

public class ControleNota{

    public void lancarNota(Turma turma, Aluno aluno, Avaliacao avaliacao){
        if (turma == null || aluno == null || avaliacao == null){
            throw new IllegalArgumentException("Turma, aluno e avaliação não podem ser nulos.");
        }
    
        if(!turma.isAberta()){
            throw new IllegalStateException("Não é possível lançar notas pois a turma já está fechada.");
        }

        Matricula matricula = turma.buscarMatricula(aluno.getMatricula());
        matricula.adicionarAvaliacao(avaliacao);
    }

    public void calcularMediaAluno(Turma turma, Aluno aluno){

        if(turma == null || aluno == null){
            throw new IllegalArgumentException("Aluno e turma não podem ser nulos.");
        }

        Matricula matricula = turma.buscarMatricula(aluno.getMatricula());
        matricula.calcularMediaFinal();
    }

}
