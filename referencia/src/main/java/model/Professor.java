package model;

public class Professor extends Usuario {

    private String departamento;

    public Professor(String nome, String email, String senha, String departamento) {
        super(nome, email, senha);
        this.departamento = departamento;
    }

    public String getDepartamento() {
        return this.departamento;
    }

    public void fecharTurma(Turma turma) {

        if (turma != null) {
            turma.fecharTurma();// professor fecha a turma atualizando os status de todos
        }

    }

    // Professor paga o preço integral do tiquete
    @Override
    public double calcularPrecoTiquete(double precoBase) {
        return precoBase;
    }

}