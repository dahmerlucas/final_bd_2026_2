package model;

public class Avaliacao {
    
    private String descricao;
    private double nota;
    private double peso;

    //construtor de uma avaliacao
    public Avaliacao(String descricao, double nota, double peso){

        if (nota > 10.0){
            throw new IllegalArgumentException("a nota não pode ser maior que 10");
        }
        
        if (nota < 0.0){
            throw new IllegalArgumentException("a nota não pode ser negativa");
        }

        if(peso < 0){
            throw new IllegalArgumentException("o peso não pode ser negativo");
        }

        this.descricao = descricao;
        this.nota = nota;
        this.peso = peso;
    }

    public String getDescricao(){
        return descricao;
    }

    public double getNota(){
        return this.nota;
    }

    public double getPeso(){
        return this.peso;
    }
}