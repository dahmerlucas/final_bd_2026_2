package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Amizade;
import model.StatusAmizade;

public class AmizadeDAO {

    private final Connection conexao;

    public AmizadeDAO(Connection conexao) {
        this.conexao = conexao;
    }

    public void inserir(Amizade amizade) {
        String sql = "insert into amizade (id_solicitante, id_destinatario, status) values (?, ?, ?)";
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, amizade.getIdSolicitante());
            stmt.setInt(2, amizade.getIdDestinatario());
            stmt.setString(3, paraBanco(amizade.getStatus()));
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir amizade.", e);
        }
    }

    //busca no sentido solicitante -> destinatário; retorna null se não existir
    public Amizade buscar(int id_solicitante, int id_destinatario) {
        String sql = "select * from amizade where id_solicitante = ? and id_destinatario = ?";
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, id_solicitante);
            stmt.setInt(2, id_destinatario);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? montar(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar amizade.", e);
        }
    }

    //pedidos enviados e recebidos pela conta que estão no status dado
    public List<Amizade> listarPorConta(int id_conta, StatusAmizade status) {
        String sql = "select * from amizade where (id_solicitante = ? or id_destinatario = ?) and status = ? "
                + "order by id_solicitante, id_destinatario";
        List<Amizade> amizades = new ArrayList<>();
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, id_conta);
            stmt.setInt(2, id_conta);
            stmt.setString(3, paraBanco(status));
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    amizades.add(montar(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar amizades da conta.", e);
        }
        return amizades;
    }

    //atualiza o status do pedido de amizade
    public boolean atualizar(Amizade amizade) {
        String sql = "update amizade set status = ? where id_solicitante = ? and id_destinatario = ?";
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setString(1, paraBanco(amizade.getStatus()));
            stmt.setInt(2, amizade.getIdSolicitante());
            stmt.setInt(3, amizade.getIdDestinatario());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar amizade.", e);
        }
    }

    public boolean deletar(int id_solicitante, int id_destinatario) {
        String sql = "delete from amizade where id_solicitante = ? and id_destinatario = ?";
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, id_solicitante);
            stmt.setInt(2, id_destinatario);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao deletar amizade.", e);
        }
    }

    //no banco o status é minúsculo ('pendente'), no enum é maiúsculo (PENDENTE)
    private String paraBanco(StatusAmizade status) {
        return status == null ? null : status.name().toLowerCase();
    }

    private Amizade montar(ResultSet rs) throws SQLException {
        return new Amizade(
                rs.getInt("id_solicitante"),
                rs.getInt("id_destinatario"),
                StatusAmizade.valueOf(rs.getString("status").toUpperCase()));
    }
}
