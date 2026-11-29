package dao;

import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import model.Jogo;

//jogos não podem ser deletados
public class JogoDAO {

    private final Connection conexao;

    public JogoDAO(Connection conexao) {
        this.conexao = conexao;
    }

    public void inserir(Jogo jogo) {
        String sql = "insert into jogo (id_desenvolvedora, titulo, preco) values (?, ?, ?)";
        try (PreparedStatement stmt = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencher(stmt, jogo);
            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                rs.next();
                jogo.setIdJogo(rs.getInt(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir jogo.", e);
        }
    }

    public Jogo buscarPorId(int id_jogo) {
        String sql = "select * from jogo where id_jogo = ?";
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, id_jogo);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? montar(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar jogo.", e);
        }
    }

    public List<Jogo> listar() {
        String sql = "select * from jogo order by titulo";
        List<Jogo> jogos = new ArrayList<>();
        try (PreparedStatement stmt = conexao.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                jogos.add(montar(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar jogos.", e);
        }
        return jogos;
    }

    //filtro da loja por gênero
    public List<Jogo> listarPorGenero(int id_genero) {
        String sql = "select j.* from jogo j join jogo_genero jg on jg.id_jogo = j.id_jogo "
                + "where jg.id_genero = ? order by j.titulo";
        List<Jogo> jogos = new ArrayList<>();
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, id_genero);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    jogos.add(montar(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar jogos por gênero.", e);
        }
        return jogos;
    }

    public boolean atualizar(Jogo jogo) {
        String sql = "update jogo set id_desenvolvedora = ?, titulo = ?, preco = ? where id_jogo = ?";
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            preencher(stmt, jogo);
            stmt.setInt(4, jogo.getIdJogo());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar jogo.", e);
        }
    }

    private void preencher(PreparedStatement stmt, Jogo jogo) throws SQLException {
        stmt.setInt(1, jogo.getIdDesenvolvedora());
        stmt.setString(2, jogo.getTitulo());
        stmt.setBigDecimal(3, jogo.getPreco());
    }

    private Jogo montar(ResultSet rs) throws SQLException {
        return new Jogo(
                rs.getInt("id_jogo"),
                rs.getInt("id_desenvolvedora"),
                rs.getString("titulo"),
                rs.getBigDecimal("preco").setScale(2, RoundingMode.HALF_UP));
    }
}
