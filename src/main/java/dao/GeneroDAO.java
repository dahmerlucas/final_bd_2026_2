package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import model.Genero;

public class GeneroDAO {

    private final Connection conexao;

    public GeneroDAO(Connection conexao) {
        this.conexao = conexao;
    }

    public void inserir(Genero genero) {
        String sql = "insert into genero (nomeg) values (?)";
        try (PreparedStatement stmt = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, genero.getNomeg());
            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                rs.next();
                genero.setIdGenero(rs.getInt(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir gênero.", e);
        }
    }

    public Genero buscarPorId(int id_genero) {
        String sql = "select * from genero where id_genero = ?";
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, id_genero);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? montar(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar gênero.", e);
        }
    }

    public List<Genero> listar() {
        String sql = "select * from genero order by nomeg";
        List<Genero> generos = new ArrayList<>();
        try (PreparedStatement stmt = conexao.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                generos.add(montar(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar gêneros.", e);
        }
        return generos;
    }

    private Genero montar(ResultSet rs) throws SQLException {
        return new Genero(
                rs.getInt("id_genero"),
                rs.getString("nomeg"));
    }
}
