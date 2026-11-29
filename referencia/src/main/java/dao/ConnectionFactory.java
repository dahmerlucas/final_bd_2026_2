package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class ConnectionFactory {
    // Cria o arquivo de banco de dados na raiz do projeto
    private static final String URL = "jdbc:sqlite:sistema_universitario.db";

    // cria a tabela apenas uma vez, quando o codigo eh carregado.
    static {
        criarTabelas();
    }

    //conexao db
    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(URL);
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao conectar com o banco de dados SQLite", e);
        }
    }

    private static void criarTabelas() {
        String sqlUsuarios = """
            CREATE TABLE IF NOT EXISTS usuarios (
                id VARCHAR(36) PRIMARY KEY,
                nome VARCHAR(100) NOT NULL,
                email VARCHAR(100) NOT NULL UNIQUE,
                senha VARCHAR(100) NOT NULL,
                tipo_usuario VARCHAR(20) NOT NULL,
                matricula VARCHAR(20),
                departamento VARCHAR(50)
            );
        """;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            stmt.execute(sqlUsuarios);
            // adicionar futuramente aqui o CREATE TABLE para as tabelas de TiqueteRU, Turmas, etc.
            
        } catch (SQLException e) {
            System.err.println("Erro crítico ao inicializar o banco de dados: " + e.getMessage());
        }
    }
}