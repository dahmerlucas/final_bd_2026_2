package dao;

import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.ItemPedido;

public class ItemPedidoDAO {

    private final Connection conexao;

    public ItemPedidoDAO(Connection conexao) {
        this.conexao = conexao;
    }

    public void inserir(ItemPedido item) {
        String sql = "insert into item_pedido (id_pedido, id_jogo, preco_pago) values (?, ?, ?)";
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, item.getIdPedido());
            stmt.setInt(2, item.getIdJogo());
            stmt.setBigDecimal(3, item.getPrecoPago());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir item do pedido.", e);
        }
    }

    public List<ItemPedido> listarPorPedido(int id_pedido) {
        String sql = "select * from item_pedido where id_pedido = ? order by id_jogo";
        List<ItemPedido> itens = new ArrayList<>();
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, id_pedido);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    itens.add(montar(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar itens do pedido.", e);
        }
        return itens;
    }

    private ItemPedido montar(ResultSet rs) throws SQLException {
        return new ItemPedido(
                rs.getInt("id_pedido"),
                rs.getInt("id_jogo"),
                rs.getBigDecimal("preco_pago").setScale(2, RoundingMode.HALF_UP));
    }
}
