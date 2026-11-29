package model;

// tabela genero
public class Genero {

    private int id_genero;
    private String nomeg;

    public Genero() {
    }

    // sem id: para inserções, em que o banco gera a chave
    public Genero(String nomeg) {
        this.nomeg = nomeg;
    }

    public Genero(int id_genero, String nomeg) {
        this.id_genero = id_genero;
        this.nomeg = nomeg;
    }

    public int getIdGenero() {
        return id_genero;
    }

    public void setIdGenero(int id_genero) {
        this.id_genero = id_genero;
    }

    public String getNomeg() {
        return nomeg;
    }

    public void setNomeg(String nomeg) {
        this.nomeg = nomeg;
    }
}



    