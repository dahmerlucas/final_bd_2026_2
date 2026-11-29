package model;

import java.util.Collections;
import java.util.List;
import java.util.ArrayList;

public class Matricula {

    private EstadoMatricula estado;
    private Aluno aluno;
    private List<Avaliacao> avaliacoes;
    private double mediaFinal;

    //construtor aluno
    public Matricula(Aluno aluno){
        this.aluno = aluno;
        this.estado = EstadoMatricula.CURSANDO;
        this.avaliacoes = new ArrayList<>();        
    }

    
    // calculo da media é a soma dos pesos vezes as nostas de cada avaliacao dividido pela soma de pesos
    public double calcularMediaFinal(){

        if(avaliacoes.isEmpty()){
            return 0.0;
        }

        double somaNotasEPesos = 0.0;
        double somaPesos = 0.0;

        for(Avaliacao a : avaliacoes){
            somaNotasEPesos += a.getNota() * a.getPeso();
            somaPesos += a.getPeso();
        }

        if(somaPesos == 0){
            return 0.0;
        }

        this.mediaFinal = somaNotasEPesos / somaPesos;
        return this.mediaFinal;
    }

    public void atualizarEstado(){

        double media = calcularMediaFinal();

        if(media >= 6){

            this.estado = EstadoMatricula.APROVADO;
        }else {

            this.estado = EstadoMatricula.REPROVADO;
        }

    }

    public void adicionarAvaliacao(Avaliacao avaliacao){

        this.avaliacoes.add(avaliacao);

    }

    public Aluno getAluno(){
        return this.aluno;
    }

    public EstadoMatricula getEstado(){
        return this.estado;
    }
    
    public List<Avaliacao> getAvaliacoes(){
        return Collections.unmodifiableList(avaliacoes);
    } // retorna lista que não pode ser modificada

    public double getMedia(){

        return calcularMediaFinal();
    }
}
