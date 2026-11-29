package model;

// tabela desenvolvedora
public class Desenvolvedora {

    private int id_desenvolvedora;
    private String nomed;
    private String pais;

    public Desenvolvedora() {
    }

    // sem id: para inserções, em que o banco gera a chave
    public Desenvolvedora(String nomed, String pais) {
        this.nomed = nomed;
        this.pais = pais;
    }

    public Desenvolvedora(int id_desenvolvedora, String nomed, String pais) {
        this.id_desenvolvedora = id_desenvolvedora;
        this.nomed = nomed;
        this.pais = pais;
    }

    public int getIdDesenvolvedora() {
        return id_desenvolvedora;
    }

    public void setIdDesenvolvedora(int id_desenvolvedora) {
        this.id_desenvolvedora = id_desenvolvedora;
    }

    public String getNomed() {
        return nomed;
    }

    public void setNomed(String nomed) {
        this.nomed = nomed;
    }

    public String getPais() {
        return pais;
    }

    public void setPais(String pais) {
        this.pais = pais;
    }
}
