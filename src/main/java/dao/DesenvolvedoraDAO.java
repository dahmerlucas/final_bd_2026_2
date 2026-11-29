package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import model.Desenvolvedora;

//desenvolvedoras não podem ser deletadas
public class DesenvolvedoraDAO {

    private final Connection conexao;

    public DesenvolvedoraDAO(Connection conexao) {
        this.conexao = conexao;
    }

    public void inserir(Desenvolvedora desenvolvedora) {
        String sql = "insert into desenvolvedora (nomed, pais) values (?, ?)";
        try (PreparedStatement stmt = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, desenvolvedora.getNomed());
            stmt.setString(2, desenvolvedora.getPais());
            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                rs.next();
                desenvolvedora.setIdDesenvolvedora(rs.getInt(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir desenvolvedora.", e);
        }
    }

    public Desenvolvedora buscarPorId(int id_desenvolvedora) {
        String sql = "select * from desenvolvedora where id_desenvolvedora = ?";
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, id_desenvolvedora);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? montar(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar desenvolvedora.", e);
        }
    }

    public List<Desenvolvedora> listar() {
        String sql = "select * from desenvolvedora order by nomed";
        List<Desenvolvedora> desenvolvedoras = new ArrayList<>();
        try (PreparedStatement stmt = conexao.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                desenvolvedoras.add(montar(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar desenvolvedoras.", e);
        }
        return desenvolvedoras;
    }

    private Desenvolvedora montar(ResultSet rs) throws SQLException {
        return new Desenvolvedora(
                rs.getInt("id_desenvolvedora"),
                rs.getString("nomed"),
                rs.getString("pais"));
    }
}
