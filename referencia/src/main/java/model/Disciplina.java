package model;
import java.util.*;

public class Disciplina {
    private String codigo;
    private String nome;
    private int creditos;
    private List<Disciplina> preRequisitos;

    public Disciplina (String codigo, String nome, int creditos, List<Disciplina> preRequisitos){
        this.nome = nome;
        this.creditos = creditos;
        this.codigo = codigo;

        if (preRequisitos == null){
            preRequisitos = new ArrayList<>();
        }
        else {
            this.preRequisitos = preRequisitos;
        }
    }

    public void adicionarPreRequisito(Disciplina disciplina){
        preRequisitos.add(disciplina);
    }
    public String getCodigo(){ return codigo; }
    public String getNome() { return nome; }
    public int getCreditos() { return creditos; }
    public List<Disciplina> getPreRequisitos() { return Collections.unmodifiableList(preRequisitos); } // retorna lista que não pode ser modificada
}