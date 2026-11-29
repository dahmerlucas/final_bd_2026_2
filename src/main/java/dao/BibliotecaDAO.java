package dao;

import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import model.Biblioteca;
import model.BibliotecaDetalhada;

public class BibliotecaDAO {

    private final Connection conexao;

    public BibliotecaDAO(Connection conexao) {
        this.conexao = conexao;
    }

    public void inserir(Biblioteca item) {
        String sql = "insert into biblioteca (horas_jogadas, ultima_sessao, id_conta, id_jogo) values (?, ?, ?, ?)";
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            preencher(stmt, item);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir jogo na biblioteca.", e);
        }
    }

    //retorna null se a conta não possuir o jogo
    public Biblioteca buscar(int id_conta, int id_jogo) {
        String sql = "select * from biblioteca where id_conta = ? and id_jogo = ?";
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, id_conta);
            stmt.setInt(2, id_jogo);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? montar(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar jogo na biblioteca.", e);
        }
    }

    public List<Biblioteca> listarPorConta(int id_conta) {
        String sql = "select * from biblioteca where id_conta = ? order by id_jogo";
        List<Biblioteca> itens = new ArrayList<>();
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, id_conta);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    itens.add(montar(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar biblioteca da conta.", e);
        }
        return itens;
    }

    //usa a visão biblioteca_detalhada
    public List<BibliotecaDetalhada> listarDetalhada(int id_conta) {
        String sql = "select * from biblioteca_detalhada where id_conta = ? order by titulo";
        List<BibliotecaDetalhada> itens = new ArrayList<>();
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, id_conta);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String ultima_sessao = rs.getString("ultima_sessao");
                    itens.add(new BibliotecaDetalhada(
                            rs.getInt("id_jogo"),
                            rs.getString("titulo"),
                            rs.getString("desenvolvedora"),
                            rs.getBigDecimal("horas_jogadas").setScale(2, RoundingMode.HALF_UP),
                            ultima_sessao == null ? null : LocalDate.parse(ultima_sessao)));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar biblioteca detalhada da conta.", e);
        }
        return itens;
    }

    //atualiza horas jogadas e última sessão
    public boolean atualizar(Biblioteca item) {
        String sql = "update biblioteca set horas_jogadas = ?, ultima_sessao = ? where id_conta = ? and id_jogo = ?";
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            preencher(stmt, item);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar biblioteca.", e);
        }
    }

    //inserir e atualizar usam os parâmetros na mesma ordem
    private void preencher(PreparedStatement stmt, Biblioteca item) throws SQLException {
        stmt.setBigDecimal(1, item.getHorasJogadas());
        stmt.setString(2, item.getUltimaSessao() == null ? null : item.getUltimaSessao().toString());
        stmt.setInt(3, item.getIdConta());
        stmt.setInt(4, item.getIdJogo());
    }

    private Biblioteca montar(ResultSet rs) throws SQLException {
        String ultima_sessao = rs.getString("ultima_sessao");
        return new Biblioteca(
                rs.getInt("id_conta"),
                rs.getInt("id_jogo"),
                rs.getBigDecimal("horas_jogadas").setScale(2, RoundingMode.HALF_UP),
                ultima_sessao == null ? null : LocalDate.parse(ultima_sessao));
    }
}
