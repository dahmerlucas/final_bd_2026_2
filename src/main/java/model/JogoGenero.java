package model;

// tabela jogo_genero
public class JogoGenero {
    private int id_jogo;
    private int id_genero;

    public JogoGenero() {
    }

    public JogoGenero(int id_jogo, int id_genero) {
        this.id_jogo = id_jogo;
        this.id_genero = id_genero;
    }

    public int getIdJogo() {
        return id_jogo;
    }

    public void setIdJogo(int id_jogo) {
        this.id_jogo = id_jogo;
    }

    public int getIdGenero() {
        return id_genero;
    }

    public void setIdGenero(int id_genero) {
        this.id_genero = id_genero;
    }
}
