package model;

public class Aluno extends Usuario {

    private String matricula;

    //construtor de aluno
    public Aluno(String nome, String email, String senha, String matricula) {
        super(nome, email, senha);
        this.matricula = matricula;
    }

    public String getMatricula(){
        return this.matricula;
    }

    //printa o boletim do aluno, precisa ser implementado
    public void visualizarBoletim(){
        System.out.println("Boletim(tem que implementar)" + getNome());
    }

    // Aluno paga 20% do preço
    @Override
    public double calcularPrecoTiquete(double precoBase) {
        return precoBase * 0.2;
    }
}