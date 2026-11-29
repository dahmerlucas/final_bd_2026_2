package view;

import java.util.Scanner;

import controller.ControleAutenticador;
import model.Usuario;

public class LoginView {
    private ControleAutenticador ControleAutenticador;
    private Scanner scanner;

    public LoginView(ControleAutenticador ControleAutenticador) {
        this.ControleAutenticador = ControleAutenticador;
        this.scanner = new Scanner(System.in);
    }

    public void exibirTelaLogin() {
        System.out.println("--- Login do Sistema Universitário ---");
        System.out.print("E-mail: ");
        String email = scanner.nextLine();
        
        System.out.print("Senha: ");
        String senha = scanner.nextLine();

        try {
            // A View envia os dados capturados para o Controller processar
            Usuario usuarioLogado = ControleAutenticador.processarLogin(email, senha);
            System.out.println("Sucesso! Bem-vindo(a), " + usuarioLogado.getNome());
            
            // Aqui o sistema segue para o Menu Principal
        } catch (IllegalArgumentException e) {
            // Captura a exceção de "Credenciais inválidas" lançada pelo UsuarioService
            System.err.println("Falha no login: " + e.getMessage());
        }
    }
}
