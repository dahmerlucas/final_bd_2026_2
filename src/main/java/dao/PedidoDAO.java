package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import model.Pedido;

public class PedidoDAO {

    private final Connection conexao;

    public PedidoDAO(Connection conexao) {
        this.conexao = conexao;
    }

    public void inserir(Pedido pedido) {
        String sql = "insert into pedido (id_conta, data_pedido) values (?, ?)";
        try (PreparedStatement stmt = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, pedido.getIdConta());
            stmt.setString(2, pedido.getDataPedido() == null ? null : pedido.getDataPedido().toString());
            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                rs.next();
                pedido.setIdPedido(rs.getInt(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir pedido.", e);
        }
    }

    public Pedido buscarPorId(int id_pedido) {
        String sql = "select * from pedido where id_pedido = ?";
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, id_pedido);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? montar(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar pedido.", e);
        }
    }

    //do mais recente para o mais antigo
    public List<Pedido> listarPorConta(int id_conta) {
        String sql = "select * from pedido where id_conta = ? order by data_pedido desc, id_pedido desc";
        List<Pedido> pedidos = new ArrayList<>();
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, id_conta);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    pedidos.add(montar(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar pedidos da conta.", e);
        }
        return pedidos;
    }

    private Pedido montar(ResultSet rs) throws SQLException {
        return new Pedido(
                rs.getInt("id_pedido"),
                rs.getInt("id_conta"),
                LocalDate.parse(rs.getString("data_pedido")));
    }
}
