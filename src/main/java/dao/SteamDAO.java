package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

public class SteamDAO {

    // =========================================================================
    // 1. CONSULTAS SEM PARÂMETRO (Parte II) - Usando Statement
    // =========================================================================

    public void executarConsultaSemParametro(int numeroConsulta) {
        String titulo;
        String sql;

        switch (numeroConsulta) {
            case 1 -> {
                titulo = "1. Popularidade de cada gênero (VISÃO + GROUP BY + LEFT JOIN)";
                sql = """
                    select g.nomeg as genero,
                           count(distinct v.id_conta) as jogadores,
                           coalesce(sum(v.horas_jogadas), 0.00) as total_horas
                    from genero g
                    left join jogo_genero jg on jg.id_genero = g.id_genero
                    left join biblioteca_detalhada v on v.id_jogo = jg.id_jogo
                    group by g.id_genero, g.nomeg
                    order by total_horas desc
                    """;
            }
            case 2 -> {
                titulo = "2. Desenvolvedoras bem avaliadas (>= 2 avaliações e média >= 4)";
                sql = """
                    select d.nomed as desenvolvedora,
                           count(*) as avaliacoes,
                           round(avg(a.nota), 2) as nota_media
                    from desenvolvedora d
                    join jogo j on j.id_desenvolvedora = d.id_desenvolvedora
                    join avaliacao a on a.id_jogo = j.id_jogo
                    group by d.id_desenvolvedora, d.nomed
                    having count(*) >= 2 and avg(a.nota) >= 4
                    order by nota_media desc
                    """;
            }
            case 3 -> {
                titulo = "3. Faturamento da loja por país";
                sql = """
                    select c.pais,
                           count(distinct c.id_conta) as compradores,
                           count(distinct p.id_pedido) as pedidos,
                           sum(j.preco) as total_gasto
                    from conta c
                    join pedido p on p.id_conta = c.id_conta
                    join item_pedido ip on ip.id_pedido = p.id_pedido
                    join jogo j on j.id_jogo = ip.id_jogo
                    group by c.pais
                    order by total_gasto desc
                    """;
            }
            case 4 -> {
                titulo = "4. Recomendações de jogos para 'ana', com base na lista de amigos (VISÃO + anti-join)";
                sql = """
                    select v.username as amigo,
                           v.titulo,
                           v.desenvolvedora,
                           v.horas_jogadas as horas_do_amigo,
                           v.preco
                    from conta c
                    join amizade a on a.status = 'aceita'
                         and c.id_conta in (a.id_solicitante, a.id_destinatario)
                    join biblioteca_detalhada v
                         on v.id_conta = case when a.id_solicitante = c.id_conta
                                              then a.id_destinatario
                                              else a.id_solicitante end
                    left join biblioteca b on b.id_conta = c.id_conta
                         and b.id_jogo = v.id_jogo
                    where c.username = 'ana'
                      and b.id_jogo is null
                    order by v.horas_jogadas desc
                    """;
            }
            case 5 -> {
                titulo = "5. Jogadores dedicados (horas > média do jogo - Subconsulta correlacionada)";
                sql = """
                    select c.username,
                           j.titulo,
                           b.horas_jogadas,
                           (select round(avg(b2.horas_jogadas), 2)
                            from biblioteca b2
                            where b2.id_jogo = b.id_jogo) as media_do_jogo
                    from biblioteca b
                    join conta c on c.id_conta = b.id_conta
                    join jogo j on j.id_jogo = b.id_jogo
                    where b.horas_jogadas > (select avg(b2.horas_jogadas)
                                             from biblioteca b2
                                             where b2.id_jogo = b.id_jogo)
                    order by j.titulo, c.username
                    """;
            }
            case 6 -> {
                titulo = "6. Jogo mais caro de cada gênero (Subconsulta correlacionada com MAX)";
                sql = """
                    select g.nomeg as genero,
                           j.titulo,
                           j.preco
                    from genero g
                    join jogo_genero jg on jg.id_genero = g.id_genero
                    join jogo j on j.id_jogo = jg.id_jogo
                    where j.preco = (select max(j2.preco)
                                     from jogo j2
                                     join jogo_genero jg2 on jg2.id_jogo = j2.id_jogo
                                     where jg2.id_genero = g.id_genero)
                    order by g.nomeg, j.titulo
                    """;
            }
            case 7 -> {
                titulo = "7. Colecionadores (TODOS os jogos de uma desenvolvedora - EXCEPT)";
                sql = """
                    select c.username,
                           d.nomed as desenvolvedora
                    from conta c
                    cross join desenvolvedora d
                    where not exists (
                        select j.id_jogo
                        from jogo j
                        where j.id_desenvolvedora = d.id_desenvolvedora
                        except
                        select b.id_jogo
                        from biblioteca b
                        where b.id_conta = c.id_conta
                    )
                    order by c.username, d.nomed
                    """;
            }
            case 8 -> {
                titulo = "8. Amigos com jogos em comum";
                sql = """
                    select c1.username as conta_1,
                           c2.username as conta_2,
                           count(*) as jogos_em_comum,
                           group_concat(j.titulo, ', ') as titulos
                    from amizade a
                    join conta c1 on c1.id_conta = a.id_solicitante
                    join conta c2 on c2.id_conta = a.id_destinatario
                    join biblioteca b1 on b1.id_conta = a.id_solicitante
                    join biblioteca b2 on b2.id_conta = a.id_destinatario
                         and b2.id_jogo = b1.id_jogo
                    join jogo j on j.id_jogo = b1.id_jogo
                    where a.status = 'aceita'
                    group by a.id_solicitante, a.id_destinatario, c1.username, c2.username
                    order by jogos_em_comum desc, conta_1
                    """;
            }
            case 9 -> {
                titulo = "9. Avaliações pouco confiáveis (< 20h jogadas ou sem posse)";
                sql = """
                    select c.username,
                           j.titulo,
                           a.nota,
                           b.horas_jogadas,
                           case when b.id_conta is null then 'não possui o jogo'
                                else 'jogou pouco' end as situacao
                    from avaliacao a
                    join conta c on c.id_conta = a.id_conta
                    join jogo j on j.id_jogo = a.id_jogo
                    left join biblioteca b on b.id_conta = a.id_conta
                         and b.id_jogo = a.id_jogo
                    where b.id_conta is null
                       or b.horas_jogadas < 20
                    order by case when b.horas_jogadas is null then 0 else 1 end,
                             b.horas_jogadas
                    """;
            }
            case 10 -> {
                titulo = "10. Histórico de atividades da conta 'bruno' (UNION ALL)";
                sql = """
                    select p.data_pedido as data,
                           'compra' as atividade,
                           j.titulo,
                           'R$ ' || j.preco as detalhe
                    from conta c
                    join pedido p on p.id_conta = c.id_conta
                    join item_pedido ip on ip.id_pedido = p.id_pedido
                    join jogo j on j.id_jogo = ip.id_jogo
                    where c.username = 'bruno'

                    union all

                    select a.data_avaliacao,
                           'avaliação',
                           j.titulo,
                           'nota ' || a.nota
                    from conta c
                    join avaliacao a on a.id_conta = c.id_conta
                    join jogo j on j.id_jogo = a.id_jogo
                    where c.username = 'bruno'

                    order by data desc
                    """;
            }
            default -> {
                System.out.println("Consulta inválida! Escolha um número de 1 a 10.");
                return;
            }
        }

        System.out.println("\n--- " + titulo + " ---");
        try (Connection conn = ConnectionFactory.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            imprimirResultSet(rs);

        } catch (SQLException e) {
            System.err.println("Erro ao executar consulta " + numeroConsulta + ": " + e.getMessage());
        }
    }

    // =========================================================================
    // 2. CONSULTAS COM PARÂMETRO (Parte III) - Usando PreparedStatement
    // =========================================================================

    /**
     * Consulta Parametrizada 1:
     * Recomendações de jogos, com base na lista de amigos, para qualquer username informado.
     */
    public void buscarRecomendacoesPorUsuario(String username) {
        String sql = """
            select v.username as amigo,
                   v.titulo,
                   v.desenvolvedora,
                   v.horas_jogadas as horas_do_amigo,
                   v.preco
            from conta c
            join amizade a on a.status = 'aceita'
                 and c.id_conta in (a.id_solicitante, a.id_destinatario)
            join biblioteca_detalhada v
                 on v.id_conta = case when a.id_solicitante = c.id_conta
                                      then a.id_destinatario
                                      else a.id_solicitante end
            left join biblioteca b on b.id_conta = c.id_conta
                 and b.id_jogo = v.id_jogo
            where lower(c.username) = lower(?)
              and b.id_jogo is null
            order by v.horas_jogadas desc
            """;

        System.out.println("\n--- Recomendações de jogos (com base na lista de amigos) para: " + username + " ---");
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username.trim());

            try (ResultSet rs = pstmt.executeQuery()) {
                imprimirResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar recomendações: " + e.getMessage());
        }
    }

    /**
     * Consulta Parametrizada 2:
     * Filtra jogos da loja por gênero e preço máximo.
     */
    public void buscarJogosPorGeneroEPrecoMaximo(String genero, double precoMaximo) {
        String sql = """
            select j.id_jogo,
                   j.titulo,
                   d.nomed as desenvolvedora,
                   g.nomeg as genero,
                   j.preco,
                   coalesce(round(avg(a.nota), 2), 0.0) as media_avaliacao
            from jogo j
            join desenvolvedora d on d.id_desenvolvedora = j.id_desenvolvedora
            join jogo_genero jg on jg.id_jogo = j.id_jogo
            join genero g on g.id_genero = jg.id_genero
            left join avaliacao a on a.id_jogo = j.id_jogo
            where lower(g.nomeg) = lower(?)
              and j.preco <= ?
            group by j.id_jogo, j.titulo, d.nomed, g.nomeg, j.preco
            order by j.preco asc, j.titulo asc
            """;

        System.out.printf("%n--- Jogos do gênero '%s' com preço até R$ %.2f ---%n", genero, precoMaximo);
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, genero.trim());
            pstmt.setDouble(2, precoMaximo);

            try (ResultSet rs = pstmt.executeQuery()) {
                imprimirResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Erro ao filtrar loja: " + e.getMessage());
        }
    }

    /**
     * Consulta Parametrizada 3:
     * Linha do tempo de compras e avaliações de qualquer usuário informado.
     */
    public void buscarHistoricoAtividadesUsuario(String username) {
        String sql = """
            select p.data_pedido as data,
                   'compra' as atividade,
                   j.titulo,
                   'R$ ' || ip.preco_pago as detalhe
            from conta c
            join pedido p on p.id_conta = c.id_conta
            join item_pedido ip on ip.id_pedido = p.id_pedido
            join jogo j on j.id_jogo = ip.id_jogo
            where lower(c.username) = lower(?)

            union all

            select a.data_avaliacao,
                   'avaliação',
                   j.titulo,
                   'nota ' || a.nota
            from conta c
            join avaliacao a on a.id_conta = c.id_conta
            join jogo j on j.id_jogo = a.id_jogo
            where lower(c.username) = lower(?)

            order by data desc
            """;

        System.out.println("\n--- Histórico de atividades de: " + username + " ---");
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            String user = username.trim();
            pstmt.setString(1, user);
            pstmt.setString(2, user);

            try (ResultSet rs = pstmt.executeQuery()) {
                imprimirResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar histórico de atividades: " + e.getMessage());
        }
    }

    /**
     * Consulta Parametrizada 4:
     * Exibe a biblioteca detalhada (usando a VIEW) filtrada por username e mínimo de horas jogadas.
     */
    public void buscarBibliotecaUsuarioComMinimoHoras(String username, double horasMinimas) {
        String sql = """
            select titulo,
                   desenvolvedora,
                   preco,
                   horas_jogadas,
                   coalesce(ultima_sessao, 'Nunca jogado') as ultima_sessao
            from biblioteca_detalhada
            where lower(username) = lower(?)
              and horas_jogadas >= ?
            order by horas_jogadas desc
            """;

        System.out.printf("%n--- Biblioteca de '%s' (>= %.1f horas) ---%n", username, horasMinimas);
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username.trim());
            pstmt.setDouble(2, horasMinimas);

            try (ResultSet rs = pstmt.executeQuery()) {
                imprimirResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Erro ao consultar biblioteca: " + e.getMessage());
        }
    }

    // =========================================================================
    // 3. MANIPULAÇÕES NA BASE DE DADOS (DML com PreparedStatement e Transação)
    // =========================================================================

    public void listarContas() {
        String sql = "select id_conta, username, email, pais, saldo from conta order by id_conta";
        System.out.println("\n--- Contas Cadastradas ---");
        try (Connection conn = ConnectionFactory.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            imprimirResultSet(rs);
        } catch (SQLException e) {
            System.err.println("Erro ao listar contas: " + e.getMessage());
        }
    }

    public void listarJogos() {
        String sql = """
            select j.id_jogo, j.titulo, d.nomed as desenvolvedora, j.preco
            from jogo j
            join desenvolvedora d on d.id_desenvolvedora = j.id_desenvolvedora
            order by j.id_jogo
            """;
        System.out.println("\n--- Catálogo de Jogos ---");
        try (Connection conn = ConnectionFactory.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            imprimirResultSet(rs);
        } catch (SQLException e) {
            System.err.println("Erro ao listar jogos: " + e.getMessage());
        }
    }

    public void adicionarSaldo(int idConta, double valor) {
        if (valor <= 0) {
            System.out.println("O valor do depósito deve ser positivo.");
            return;
        }
        String sql = "update conta set saldo = saldo + ? where id_conta = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDouble(1, valor);
            pstmt.setInt(2, idConta);

            int linhas = pstmt.executeUpdate();
            if (linhas > 0) {
                System.out.printf("Saldo de R$ %.2f adicionado com sucesso à conta %d.%n", valor, idConta);
            } else {
                System.out.println("Conta não encontrada.");
            }
        } catch (SQLException e) {
            System.err.println("Erro ao adicionar saldo: " + e.getMessage());
        }
    }

    /**
     * Realiza a compra de um jogo em transação atômica:
     * valida conta, saldo e posse prévia, debita saldo, cria pedido + item_pedido
     * e adiciona o jogo na biblioteca.
     */
    public void comprarJogo(int idConta, int idJogo) {
        String sqlConta = "select saldo from conta where id_conta = ?";
        String sqlJogo = "select titulo, preco from jogo where id_jogo = ?";
        String sqlCheckBib = "select 1 from biblioteca where id_conta = ? and id_jogo = ?";
        String sqlNextPedido = "select coalesce(max(id_pedido), 0) + 1 from pedido";
        String sqlDebitaSaldo = "update conta set saldo = saldo - ? where id_conta = ?";
        String sqlInsertPedido = "insert into pedido (id_pedido, id_conta, data_pedido) values (?, ?, ?)";
        String sqlInsertItem = "insert into item_pedido (id_pedido, id_jogo, preco_pago) values (?, ?, ?)";
        String sqlInsertBib = "insert into biblioteca (id_conta, id_jogo, horas_jogadas, ultima_sessao) values (?, ?, 0.0, null)";

        try (Connection conn = ConnectionFactory.getConnection()) {
            conn.setAutoCommit(false);
            try {
                double saldo;
                try (PreparedStatement ps = conn.prepareStatement(sqlConta)) {
                    ps.setInt(1, idConta);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            System.out.println("Conta não encontrada.");
                            conn.rollback();
                            return;
                        }
                        saldo = rs.getDouble("saldo");
                    }
                }

                String titulo;
                double preco;
                try (PreparedStatement ps = conn.prepareStatement(sqlJogo)) {
                    ps.setInt(1, idJogo);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            System.out.println("Jogo não encontrado.");
                            conn.rollback();
                            return;
                        }
                        titulo = rs.getString("titulo");
                        preco = rs.getDouble("preco");
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(sqlCheckBib)) {
                    ps.setInt(1, idConta);
                    ps.setInt(2, idJogo);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            System.out.println("A conta já possui o jogo '" + titulo + "' na biblioteca.");
                            conn.rollback();
                            return;
                        }
                    }
                }

                if (saldo < preco) {
                    System.out.printf("Saldo insuficiente! Saldo atual: R$ %.2f | Preço do jogo: R$ %.2f%n", saldo, preco);
                    conn.rollback();
                    return;
                }

                int novoIdPedido;
                try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sqlNextPedido)) {
                    rs.next();
                    novoIdPedido = rs.getInt(1);
                }

                try (PreparedStatement ps = conn.prepareStatement(sqlDebitaSaldo)) {
                    ps.setDouble(1, preco);
                    ps.setInt(2, idConta);
                    ps.executeUpdate();
                }

                if (preco > 0) {
                    try (PreparedStatement ps = conn.prepareStatement(sqlInsertPedido)) {
                        ps.setInt(1, novoIdPedido);
                        ps.setInt(2, idConta);
                        ps.setString(3, LocalDate.now().toString());
                        ps.executeUpdate();
                    }
                    try (PreparedStatement ps = conn.prepareStatement(sqlInsertItem)) {
                        ps.setInt(1, novoIdPedido);
                        ps.setInt(2, idJogo);
                        ps.setDouble(3, preco);
                        ps.executeUpdate();
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(sqlInsertBib)) {
                    ps.setInt(1, idConta);
                    ps.setInt(2, idJogo);
                    ps.executeUpdate();
                }

                conn.commit();
                System.out.printf("Compra concluída! '%s' adicionado à biblioteca da conta %d.%n", titulo, idConta);

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.err.println("Erro ao processar compra: " + e.getMessage());
        }
    }

    /**
     * Registra uma avaliação. Se o usuário não possuir o jogo na biblioteca,
     * a restrição de FK composta (id_conta, id_jogo) -> biblioteca impede a inserção.
     */
    public void avaliarJogo(int idConta, int idJogo, int nota, String comentario) {
        String sql = """
            insert into avaliacao (id_jogo, id_conta, nota, comentario, data_avaliacao)
            values (?, ?, ?, ?, ?)
            """;

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, idJogo);
            pstmt.setInt(2, idConta);
            pstmt.setInt(3, nota);
            if (comentario == null || comentario.isBlank()) {
                pstmt.setNull(4, java.sql.Types.VARCHAR);
            } else {
                pstmt.setString(4, comentario.trim());
            }
            pstmt.setString(5, LocalDate.now().toString());

            pstmt.executeUpdate();
            System.out.println("Avaliação registrada com sucesso!");

        } catch (SQLException e) {
            System.err.println("Não foi possível registrar a avaliação (verifique se a conta possui o jogo, se já avaliou ou se a nota é entre 1 e 5): " + e.getMessage());
        }
    }

    public void excluirConta(int idConta) {
        String sql = "delete from conta where id_conta = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, idConta);
            int linhas = pstmt.executeUpdate();
            if (linhas > 0) {
                System.out.println("Conta " + idConta + " e todos os seus registros dependentes foram removidos (ON DELETE CASCADE).");
            } else {
                System.out.println("Conta não encontrada.");
            }
        } catch (SQLException e) {
            System.err.println("Erro ao excluir conta: " + e.getMessage());
        }
    }

    // =========================================================================
    // 4. PROCESSAMENTO DO RETORNO (ResultSet -> Console)
    // =========================================================================

    private void imprimirResultSet(ResultSet rs) throws SQLException {
        ResultSetMetaData meta = rs.getMetaData();
        int colunas = meta.getColumnCount();

        // Cabeçalho
        StringBuilder header = new StringBuilder();
        for (int i = 1; i <= colunas; i++) {
            header.append(String.format("%-24s", meta.getColumnLabel(i)));
            if (i < colunas) header.append(" | ");
        }
        System.out.println(header);
        System.out.println("-".repeat(header.length()));

        // Linhas
        int linhas = 0;
        while (rs.next()) {
            linhas++;
            StringBuilder row = new StringBuilder();
            for (int i = 1; i <= colunas; i++) {
                String valor = rs.getString(i);
                row.append(String.format("%-24s", valor != null ? valor : "NULL"));
                if (i < colunas) row.append(" | ");
            }
            System.out.println(row);
        }

        if (linhas == 0) {
            System.out.println("(Nenhum registro encontrado)");
        } else {
            System.out.println("Total de registros: " + linhas);
        }
    }

        public void verPerfil(int idConta) {
        String sqlConta = """
                select id_conta, username, email, pais, saldo
                from conta
                where id_conta = ?
                """;
        String sqlBiblioteca = """
                select id_jogo, titulo, desenvolvedora, horas_jogadas,
                    coalesce(ultima_sessao, 'Nunca jogado') as ultima_sessao
                from biblioteca_detalhada
                where id_conta = ?
                order by horas_jogadas desc, titulo asc
                """;

        try (Connection conn = ConnectionFactory.getConnection()) {
            System.out.println("\n--- Dados da Conta ---");
            try (PreparedStatement ps = conn.prepareStatement(sqlConta)) {
                ps.setInt(1, idConta);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        System.out.println("Conta não encontrada.");
                        return;
                    }
                    imprimirResultSet(rs);
                }
            }

            System.out.println("\n--- Biblioteca da Conta ---");
            try (PreparedStatement ps = conn.prepareStatement(sqlBiblioteca)) {
                ps.setInt(1, idConta);
                try (ResultSet rs = ps.executeQuery()) {
                    imprimirResultSet(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao carregar perfil: " + e.getMessage());
        }
    }

    public void listarAmigos(int idConta) {
        String sql = """
                select c.id_conta, c.username, c.pais
                from amizade a
                join conta c
                on c.id_conta = case
                                    when a.id_solicitante = ? then a.id_destinatario
                                    else a.id_solicitante
                                end
                where a.status = 'aceita'
                and (a.id_solicitante = ? or a.id_destinatario = ?)
                order by c.username asc
                """;

        System.out.println("\n--- Lista de Amigos ---");
        try (Connection conn = ConnectionFactory.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, idConta);
            pstmt.setInt(2, idConta);
            pstmt.setInt(3, idConta);

            try (ResultSet rs = pstmt.executeQuery()) {
                imprimirResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar amigos: " + e.getMessage());
        }
    }

    public void listarJogosComEstrelas() {
        String sql = """
                select j.id_jogo,
                    j.titulo,
                    d.nomed as desenvolvedora,
                    j.preco,
                    coalesce(round(avg(a.nota), 2), 0.0) as media_estrelas,
                    count(a.nota) as total_avaliacoes
                from jogo j
                join desenvolvedora d on d.id_desenvolvedora = j.id_desenvolvedora
                left join avaliacao a on a.id_jogo = j.id_jogo
                group by j.id_jogo, j.titulo, d.nomed, j.preco
                order by j.id_jogo asc
                """;

        System.out.println("\n--- Lista de Jogos (Estrelas 1-5) ---");
        try (Connection conn = ConnectionFactory.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql)) {

            imprimirResultSet(rs);
        } catch (SQLException e) {
            System.err.println("Erro ao listar jogos com estrelas: " + e.getMessage());
        }
    }

    
}