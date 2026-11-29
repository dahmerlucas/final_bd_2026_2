package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import model.Avaliacao;
import model.AvaliacaoDetalhada;

public class AvaliacaoDAO {

    private final Connection conexao;

    public AvaliacaoDAO(Connection conexao) {
        this.conexao = conexao;
    }

    //só funciona se a conta possuir o jogo na biblioteca (chave estrangeira)
    public void inserir(Avaliacao avaliacao) {
        String sql = "insert into avaliacao (nota, comentario, data_avaliacao, id_jogo, id_conta) values (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            preencher(stmt, avaliacao);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir avaliação.", e);
        }
    }

    //retorna null se a conta não avaliou o jogo
    public Avaliacao buscar(int id_jogo, int id_conta) {
        String sql = "select * from avaliacao where id_jogo = ? and id_conta = ?";
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, id_jogo);
            stmt.setInt(2, id_conta);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? montar(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar avaliação.", e);
        }
    }

    //da mais recente para a mais antiga
    public List<Avaliacao> listarPorJogo(int id_jogo) {
        String sql = "select * from avaliacao where id_jogo = ? order by data_avaliacao desc, id_conta";
        List<Avaliacao> avaliacoes = new ArrayList<>();
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, id_jogo);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    avaliacoes.add(montar(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar avaliações do jogo.", e);
        }
        return avaliacoes;
    }

    //como listarPorJogo, mas com o username de quem avaliou
    public List<AvaliacaoDetalhada> listarDetalhadaPorJogo(int id_jogo) {
        String sql = "select c.username, a.nota, a.comentario, a.data_avaliacao from avaliacao a "
                + "join conta c on c.id_conta = a.id_conta "
                + "where a.id_jogo = ? order by a.data_avaliacao desc, a.id_conta";
        List<AvaliacaoDetalhada> avaliacoes = new ArrayList<>();
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, id_jogo);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    avaliacoes.add(new AvaliacaoDetalhada(
                            rs.getString("username"),
                            rs.getInt("nota"),
                            rs.getString("comentario"),
                            LocalDate.parse(rs.getString("data_avaliacao"))));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar avaliações detalhadas do jogo.", e);
        }
        return avaliacoes;
    }

    public boolean atualizar(Avaliacao avaliacao) {
        String sql = "update avaliacao set nota = ?, comentario = ?, data_avaliacao = ? where id_jogo = ? and id_conta = ?";
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            preencher(stmt, avaliacao);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar avaliação.", e);
        }
    }

    public boolean deletar(int id_jogo, int id_conta) {
        String sql = "delete from avaliacao where id_jogo = ? and id_conta = ?";
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, id_jogo);
            stmt.setInt(2, id_conta);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao deletar avaliação.", e);
        }
    }

    //inserir e atualizar usam os parâmetros na mesma ordem
    private void preencher(PreparedStatement stmt, Avaliacao avaliacao) throws SQLException {
        stmt.setInt(1, avaliacao.getNota());
        stmt.setString(2, avaliacao.getComentario());
        stmt.setString(3, avaliacao.getDataAvaliacao() == null ? null : avaliacao.getDataAvaliacao().toString());
        stmt.setInt(4, avaliacao.getIdJogo());
        stmt.setInt(5, avaliacao.getIdConta());
    }

    private Avaliacao montar(ResultSet rs) throws SQLException {
        return new Avaliacao(
                rs.getInt("id_jogo"),
                rs.getInt("id_conta"),
                rs.getInt("nota"),
                rs.getString("comentario"),
                LocalDate.parse(rs.getString("data_avaliacao")));
    }
}
