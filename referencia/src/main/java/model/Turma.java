package model;

import java.util.Collections;
import java.util.List;
import java.util.ArrayList;
import java.util.Objects;

public class Turma {

    private final Double semestre;
    private final Disciplina disciplina;
    private final List<Matricula> matriculas;
    private final Professor professor;
    private boolean aberta = true; 


    public Turma(Double semestre, Disciplina disciplina, Professor professor){

        this.semestre = semestre;
        this.disciplina = disciplina; //criar classe disciplina
        this.professor = professor; //professor ligado a turma(Responsável)
        this.matriculas =  new ArrayList<>();
    }

    public void matricular(Matricula matricula){

        if(!this.aberta){
            throw new IllegalStateException("A turma está fechada para matricula");
        }

        Objects.requireNonNull(matricula, "A matrícula não pode ser nula");

        for (Matricula m: this.matriculas) {
            if(m.getAluno().getMatricula().equals(matricula.getAluno().getMatricula())){
                throw new IllegalArgumentException("Aluno já matriculado");
            }

        }
        this.matriculas.add(matricula);
    }

    public Matricula buscarMatricula(String numeroMatricula){

        for(Matricula m: matriculas){
            if(m.getAluno().getMatricula().equals(numeroMatricula)){

                return m;
            }
        }
        throw new IllegalArgumentException("Aluno não matrículado nessa turma");
    }
    

    public double calcularMediaDaTurma(){

        if(matriculas.isEmpty()){
            return 0.0;
        }

        double somaMedias = 0.0;

        for(Matricula m : matriculas){
            somaMedias += m.calcularMediaFinal();
        }

        return somaMedias / matriculas.size();
    }

    public void fecharTurma(){

        if(!this.aberta){
            throw new IllegalStateException("A turma já está fechada");
        }

        for(Matricula m : this.matriculas){
            m.atualizarEstado();
        }

        this.aberta = false;
    }

    public boolean isAberta(){
        return this.aberta;
    }

    public Double getSemestre(){
        return this.semestre;
    }

    public Disciplina getDisciplina(){
        return this.disciplina;
    }

    public Professor getProfessor(){
        return this.professor;
    }

    public List<Matricula> getMatriculas() {
        return Collections.unmodifiableList(matriculas); // retorna lista não modificável
    }
    
}
