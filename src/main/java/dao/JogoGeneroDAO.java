package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.JogoGenero;

public class JogoGeneroDAO {

    private final Connection conexao;

    public JogoGeneroDAO(Connection conexao) {
        this.conexao = conexao;
    }

    public void inserir(JogoGenero jogoGenero) {
        String sql = "insert into jogo_genero (id_jogo, id_genero) values (?, ?)";
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, jogoGenero.getIdJogo());
            stmt.setInt(2, jogoGenero.getIdGenero());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao associar gênero ao jogo.", e);
        }
    }

    public List<JogoGenero> listarPorJogo(int id_jogo) {
        String sql = "select * from jogo_genero where id_jogo = ? order by id_genero";
        List<JogoGenero> generos = new ArrayList<>();
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, id_jogo);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    generos.add(new JogoGenero(rs.getInt("id_jogo"), rs.getInt("id_genero")));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar gêneros do jogo.", e);
        }
        return generos;
    }

    public boolean deletar(int id_jogo, int id_genero) {
        String sql = "delete from jogo_genero where id_jogo = ? and id_genero = ?";
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, id_jogo);
            stmt.setInt(2, id_genero);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao remover gênero do jogo.", e);
        }
    }
}
