package dao;

import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import model.Conta;

public class ContaDAO {

    private final Connection conexao;

    public ContaDAO(Connection conexao) {
        this.conexao = conexao;
    }

    //o banco gera o id, que é gravado de volta no objeto
    public void inserir(Conta conta) {
        String sql = "insert into conta (username, email, senha, data_nascimento, pais, saldo) values (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencher(stmt, conta);
            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                rs.next();
                conta.setIDConta(rs.getInt(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir conta.", e);
        }
    }

    //retorna null se a conta não existir
    public Conta buscarPorId(int id_conta) {
        String sql = "select * from conta where id_conta = ?";
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, id_conta);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? montar(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar conta por id.", e);
        }
    }

    //retorna null se a conta não existir
    public Conta buscarPorEmail(String email) {
        String sql = "select * from conta where email = ?";
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? montar(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar conta por email.", e);
        }
    }

    public List<Conta> listar() {
        String sql = "select * from conta order by id_conta";
        List<Conta> contas = new ArrayList<>();
        try (PreparedStatement stmt = conexao.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                contas.add(montar(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar contas.", e);
        }
        return contas;
    }

    //contas com amizade aceita, tanto se a conta enviou quanto se recebeu o pedido
    public List<Conta> listarAmigos(int id_conta) {
        String sql = "select distinct c.* from amizade a "
                + "join conta c on c.id_conta = case when a.id_solicitante = ? then a.id_destinatario else a.id_solicitante end "
                + "where a.status = 'aceita' and ? in (a.id_solicitante, a.id_destinatario) order by c.username";
        List<Conta> amigos = new ArrayList<>();
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, id_conta);
            stmt.setInt(2, id_conta);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    amigos.add(montar(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar amigos da conta.", e);
        }
        return amigos;
    }

    //contas que enviaram um pedido de amizade ainda pendente para a conta
    public List<Conta> listarSolicitantesPendentes(int id_conta) {
        String sql = "select c.* from amizade a join conta c on c.id_conta = a.id_solicitante "
                + "where a.id_destinatario = ? and a.status = 'pendente' order by c.username";
        List<Conta> solicitantes = new ArrayList<>();
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, id_conta);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    solicitantes.add(montar(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar pedidos de amizade da conta.", e);
        }
        return solicitantes;
    }

    //retorna false se a conta não existir
    public boolean atualizar(Conta conta) {
        String sql = "update conta set username = ?, email = ?, senha = ?, data_nascimento = ?, pais = ?, saldo = ? where id_conta = ?";
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            preencher(stmt, conta);
            stmt.setInt(7, conta.getIDConta());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar conta.", e);
        }
    }

    //o que está atrelado à conta é deletado junto (on delete cascade)
    public boolean deletar(int id_conta) {
        String sql = "delete from conta where id_conta = ?";
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, id_conta);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao deletar conta.", e);
        }
    }

    private void preencher(PreparedStatement stmt, Conta conta) throws SQLException {
        stmt.setString(1, conta.getUsername());
        stmt.setString(2, conta.getEmail());
        stmt.setString(3, conta.getSenha());
        stmt.setString(4, conta.getDataNascimento() == null ? null : conta.getDataNascimento().toString());
        stmt.setString(5, conta.getPais());
        stmt.setBigDecimal(6, conta.getSaldo());
    }

    private Conta montar(ResultSet rs) throws SQLException {
        return new Conta(
                rs.getInt("id_conta"),
                rs.getString("username"),
                rs.getString("email"),
                rs.getString("senha"),
                LocalDate.parse(rs.getString("data_nascimento")),
                rs.getString("pais"),
                rs.getBigDecimal("saldo").setScale(2, RoundingMode.HALF_UP));
    }
}
