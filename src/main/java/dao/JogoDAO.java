package dao;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import model.FiltroLoja;
import model.Jogo;
import model.JogoLoja;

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

    //jogos que atendem ao filtro, com desenvolvedora, gêneros, resumo das avaliações e se a conta já possui
    public List<JogoLoja> listarLoja(int id_conta, FiltroLoja filtro) {
        //só entram no where os filtros preenchidos; os valores vão sempre como parâmetros
        List<String> condicoes = new ArrayList<>();
        List<Object> parametros = new ArrayList<>();
        parametros.add(id_conta);
        if (filtro.preco_minimo() != null) {
            condicoes.add("j.preco >= ?");
            parametros.add(filtro.preco_minimo().doubleValue());
        }
        if (filtro.preco_maximo() != null) {
            condicoes.add("j.preco <= ?");
            parametros.add(filtro.preco_maximo().doubleValue());
        }
        if (filtro.genero() != null) {
            condicoes.add("exists (select 1 from jogo_genero jg where jg.id_jogo = j.id_jogo and jg.id_genero = ?)");
            parametros.add(filtro.genero().getIdGenero());
        }
        if (filtro.desenvolvedora() != null) {
            condicoes.add("j.id_desenvolvedora = ?");
            parametros.add(filtro.desenvolvedora().getIdDesenvolvedora());
        }
        if (filtro.nota_minima() != null) {
            //mesma média arredondada que a loja mostra; jogos sem avaliação ficam de fora
            condicoes.add("(select round(avg(a.nota), 1) from avaliacao a where a.id_jogo = j.id_jogo) >= ?");
            parametros.add(filtro.nota_minima().doubleValue());
        }
        String where = condicoes.isEmpty() ? "" : "where " + String.join(" and ", condicoes) + "\n";

        String sql = """
            select j.id_jogo, j.titulo, d.nomed as desenvolvedora, j.preco,
                   (select group_concat(g.nomeg, ', ' order by g.nomeg)
                      from jogo_genero jg
                      join genero g on g.id_genero = jg.id_genero
                     where jg.id_jogo = j.id_jogo) as generos,
                   (select avg(a.nota) from avaliacao a where a.id_jogo = j.id_jogo) as nota_media,
                   (select count(*) from avaliacao a where a.id_jogo = j.id_jogo) as total_avaliacoes,
                   exists (select 1 from biblioteca b
                            where b.id_jogo = j.id_jogo and b.id_conta = ?) as possui
            from jogo j
            join desenvolvedora d on d.id_desenvolvedora = j.id_desenvolvedora
            """ + where + "order by j.titulo";
        List<JogoLoja> jogos = new ArrayList<>();
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            for (int i = 0; i < parametros.size(); i++) {
                stmt.setObject(i + 1, parametros.get(i));
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    BigDecimal nota_media = rs.getBigDecimal("nota_media");
                    jogos.add(new JogoLoja(
                            rs.getInt("id_jogo"),
                            rs.getString("titulo"),
                            rs.getString("desenvolvedora"),
                            rs.getString("generos"),
                            rs.getBigDecimal("preco").setScale(2, RoundingMode.HALF_UP),
                            nota_media == null ? null : nota_media.setScale(1, RoundingMode.HALF_UP),
                            rs.getInt("total_avaliacoes"),
                            rs.getBoolean("possui")));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar a loja.", e);
        }
        return jogos;
    }

    //jogos da loja que a conta ainda não tem na biblioteca
    public List<Jogo> listarNaoPossuidos(int id_conta) {
        String sql = "select j.* from jogo j where not exists "
                + "(select 1 from biblioteca b where b.id_jogo = j.id_jogo and b.id_conta = ?) order by j.titulo";
        List<Jogo> jogos = new ArrayList<>();
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, id_conta);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    jogos.add(montar(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar jogos disponíveis para a conta.", e);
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
