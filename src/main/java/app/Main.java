package app;

import java.nio.charset.Charset;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Scanner;

import controller.UsuarioController;
import dao.ConnectionFactory;
import view.UsuarioView;
import view.ViewCLI;

public class Main {

    public static void main(String[] args) throws SQLException {
        ConnectionFactory.criarTabelas();
        ConnectionFactory.popularDadosTesteSeVazio();

        //usa a codificação do terminal, para os acentos digitados serem lidos corretamente no Windows
        String codificacao = System.getProperty("stdin.encoding", Charset.defaultCharset().name());
        Scanner scanner = new Scanner(System.in, Charset.forName(codificacao));

        while (true) {
            System.out.println("\n=== Sistema Steam ===");
            System.out.println("1. Modo usuário");
            System.out.println("2. Modo administrador");
            System.out.println("0. Sair");
            System.out.print("Escolha uma opção: ");

            switch (scanner.nextLine().trim()) {
                case "1" -> {
                    try (Connection conexao = ConnectionFactory.getConnection()) {
                        new UsuarioView(scanner, new UsuarioController(conexao)).iniciar();
                    }
                }
                case "2" -> new ViewCLI(scanner).iniciar();
                case "0" -> {
                    return;
                }
                default -> System.out.println("Opção inválida!");
            }
        }
    }
}
