package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import model.Aluno;
import model.Usuario;

public class UsuarioDAOImpl implements UsuarioDAO {
    
    private Connection conexao;

    public UsuarioDAOImpl(Connection conexao) {
        this.conexao = conexao;
    }

    @Override
    public void salvar(Usuario usuario) {
        String sql = "INSERT INTO usuarios (id, nome, email, senha, tipo_usuario, matricula) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setString(1, usuario.getId().toString());
            stmt.setString(2, usuario.getNome());
            stmt.setString(3, usuario.getEmail());
            stmt.setString(4, usuario.getSenha()); 
            
            if (usuario instanceof Aluno) {
                Aluno aluno = (Aluno) usuario;
                stmt.setString(5, "ALUNO");
                stmt.setString(6, aluno.getMatricula());
            } else {
                // Preparado para quando criarem a classe Professor
                stmt.setString(5, "PROFESSOR");
                stmt.setNull(6, java.sql.Types.VARCHAR);
            }
            
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar usuário no banco", e);
        }
    }

    @Override
    public Usuario buscarPorEmail(String email) {
        String sql = "SELECT * FROM usuarios WHERE email = ?";
        
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setString(1, email);
            
            // ResultSet é a tabela virtual que o banco devolve com a resposta
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) { // Se encontrou uma linha
                    String tipo = rs.getString("tipo_usuario");
                    
                    if ("ALUNO".equals(tipo)) {
                        return new Aluno(
                            rs.getString("nome"),
                            rs.getString("email"),
                            rs.getString("senha"),
                            rs.getString("matricula")
                        );
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar usuário por email", e);
        }
        return null; // Retorna nulo se o email não existir no banco
    }
}