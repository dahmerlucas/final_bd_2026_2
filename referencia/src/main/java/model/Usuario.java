package model;
import java.util.UUID;

public abstract class Usuario {
    private UUID id;
    private String nome;
    private String email;
    private String senha; 
    private Carteira carteira;

    public Usuario(String nome, String email, String senha) {
        this.id = UUID.randomUUID();
        this.nome = nome;
        this.email = email;
        this.senha = senha;
        this.carteira = new Carteira();
    }

    public boolean autenticar(String senhaTentativa, String emailTentativa){
        return this.senha.equals(senhaTentativa) && this.email.equals(emailTentativa);
    }

    public Carteira getCarteira() { 
         return carteira;
    }
    public UUID getId(){
        return id;
    }
    public String getNome() { 
        return nome; 
    }
    public String getEmail() {
         return email; 
    }
    public String getSenha() {
        return senha;
    }

    // Calcula o preço do tíquete do RU conforme a categoria do usuário.
    public abstract double calcularPrecoTiquete(double precoBase);

}