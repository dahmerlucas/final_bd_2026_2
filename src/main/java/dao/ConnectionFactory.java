package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class ConnectionFactory {

    private static final String URL = "jdbc:sqlite:sistema_steam.db";

    /**
     * Abre uma conexão com o SQLite e ativa a verificação de chaves estrangeiras
     * (necessário em cada conexão no SQLite para validar FKs e ON DELETE CASCADE).
     */
    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(URL);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }

    /**
     * Cria todas as tabelas (Etapa I) e a visão biblioteca_detalhada (Etapa II)
     * caso ainda não existam no banco SQLite.
     */
    public static void criarTabelas() {
        try (Connection conn = getConnection()) {
            criarTabelas(conn);
        } catch (SQLException e) {
            throw new RuntimeException("Erro crítico ao inicializar banco de dados: " + e.getMessage(), e);
        }
    }

    // Versão que recebe a conexão, usada também nos testes (ex.: banco em memória)
    public static void criarTabelas(Connection conn) throws SQLException {
        String sqlConta = """
            create table if not exists conta(
                id_conta integer primary key,
                username varchar(20) not null,
                email varchar(40) not null unique,
                senha varchar(20) not null,
                data_nascimento date not null,
                pais varchar(40) not null,
                saldo decimal(10,2) not null default 0
                    check (saldo >= 0)
            );
            """;

        String sqlAmizade = """
            create table if not exists amizade(
                id_solicitante integer not null,
                id_destinatario integer not null,
                status varchar(10) not null default 'pendente',
                check (status in ('pendente', 'aceita', 'recusada')),
                check (id_solicitante != id_destinatario),
                primary key (id_solicitante, id_destinatario),
                foreign key (id_solicitante) references conta(id_conta) on delete cascade,
                foreign key (id_destinatario) references conta(id_conta) on delete cascade
            );
            """;

        String sqlDesenvolvedora = """
            create table if not exists desenvolvedora(
                id_desenvolvedora integer not null primary key,
                nomed varchar(50) not null unique,
                pais varchar(50) not null
            );
            """;

        String sqlGenero = """
            create table if not exists genero(
                id_genero integer primary key,
                nomeg varchar(30) not null unique
            );
            """;

        String sqlJogo = """
            create table if not exists jogo(
                id_jogo integer primary key,
                id_desenvolvedora integer not null,
                titulo varchar(50) not null unique,
                preco decimal(10,2) not null
                    check (preco >= 0),
                foreign key (id_desenvolvedora) references desenvolvedora(id_desenvolvedora)
            );
            """;

        String sqlJogoGenero = """
            create table if not exists jogo_genero(
                id_jogo integer not null,
                id_genero integer not null,
                primary key (id_jogo, id_genero),
                foreign key (id_jogo) references jogo(id_jogo) on delete cascade,
                foreign key (id_genero) references genero(id_genero) on delete cascade
            );
            """;

        String sqlPedido = """
            create table if not exists pedido(
                id_pedido integer primary key,
                id_conta integer not null,
                data_pedido date not null,
                foreign key (id_conta) references conta(id_conta) on delete cascade
            );
            """;

        String sqlItemPedido = """
            create table if not exists item_pedido(
                id_pedido integer not null,
                id_jogo integer not null,
                preco_pago decimal(10,2) not null
                    check (preco_pago >= 0),
                primary key (id_pedido, id_jogo),
                foreign key (id_pedido) references pedido(id_pedido) on delete cascade,
                foreign key (id_jogo) references jogo(id_jogo)
            );
            """;

        String sqlBiblioteca = """
            create table if not exists biblioteca(
                id_conta integer not null,
                id_jogo integer not null,
                horas_jogadas decimal(10,2) not null default 0
                    check (horas_jogadas >= 0),
                ultima_sessao date default null
                    check (ultima_sessao is null or ultima_sessao <= current_date),
                primary key (id_conta, id_jogo),
                foreign key (id_conta) references conta(id_conta) on delete cascade,
                foreign key (id_jogo) references jogo(id_jogo) on delete cascade
            );
            """;

        String sqlAvaliacao = """
            create table if not exists avaliacao(
                id_jogo integer not null,
                id_conta integer not null,
                nota integer not null
                    check (nota in (1, 2, 3, 4, 5)),
                comentario varchar(255),
                data_avaliacao date not null,
                primary key (id_jogo, id_conta),
                foreign key (id_conta, id_jogo) references biblioteca(id_conta, id_jogo) on delete cascade
            );
            """;

        String sqlViewBibliotecaDetalhada = """
            create view if not exists biblioteca_detalhada as
            select
                c.id_conta,
                c.username,
                j.id_jogo,
                j.titulo,
                j.preco,
                d.nomed as desenvolvedora,
                b.horas_jogadas,
                b.ultima_sessao
            from biblioteca b
            join conta c on b.id_conta = c.id_conta
            join jogo j on b.id_jogo = j.id_jogo
            join desenvolvedora d on j.id_desenvolvedora = d.id_desenvolvedora;
            """;

        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sqlConta);
            stmt.execute(sqlAmizade);
            stmt.execute(sqlDesenvolvedora);
            stmt.execute(sqlGenero);
            stmt.execute(sqlJogo);
            stmt.execute(sqlJogoGenero);
            stmt.execute(sqlPedido);
            stmt.execute(sqlItemPedido);
            stmt.execute(sqlBiblioteca);
            stmt.execute(sqlAvaliacao);
            stmt.execute(sqlViewBibliotecaDetalhada);
        }
    }

    /**
     * Popula o banco com as instâncias de teste da Parte II caso a tabela conta esteja vazia.
     */
    public static void popularDadosTesteSeVazio() {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            try (ResultSet rs = stmt.executeQuery("select count(*) from conta")) {
                if (rs.next() && rs.getInt(1) > 0) {
                    return; // Já possui dados
                }
            }

            conn.setAutoCommit(false);
            try {
                stmt.executeUpdate("""
                    insert into conta values
                        (1, 'ana', 'ana@email.com', 'senha1', '2000-05-10', 'Brasil', 50.00),
                        (2, 'bruno', 'bruno@email.com', 'senha2', '1998-11-22', 'Brasil', 10.00),
                        (3, 'carla', 'carla@email.com', 'senha3', '2001-02-14', 'Portugal', 0.00),
                        (4, 'diego', 'diego@email.com', 'senha4', '1995-07-30', 'Argentina', 5.50),
                        (5, 'eva', 'eva@email.com', 'senha5', '2003-09-01', 'Brasil', 0.00),
                        (6, 'fabio', 'fabio@email.com', 'senha6', '1999-12-25', 'Portugal', 100.00);
                    """);

                stmt.executeUpdate("""
                    insert into amizade values
                        (1, 2, 'aceita'),
                        (1, 3, 'aceita'),
                        (4, 1, 'aceita'),
                        (2, 4, 'pendente'),
                        (5, 1, 'recusada'),
                        (3, 5, 'aceita'),
                        (6, 2, 'pendente');
                    """);

                stmt.executeUpdate("""
                    insert into desenvolvedora values
                        (1, 'Valve', 'EUA'),
                        (2, 'CD Projekt', 'Polônia'),
                        (3, 'Supergiant', 'EUA'),
                        (4, 'Aquiris', 'Brasil');
                    """);

                stmt.executeUpdate("""
                    insert into genero values
                        (1, 'Ação'),
                        (2, 'RPG'),
                        (3, 'FPS'),
                        (4, 'Indie'),
                        (5, 'Corrida'),
                        (6, 'Estratégia');
                    """);

                stmt.executeUpdate("""
                    insert into jogo values
                        (1, 1, 'Half-Life 2', 29.99),
                        (2, 1, 'Counter-Strike 2', 0.00),
                        (3, 1, 'Portal 2', 19.99),
                        (4, 2, 'The Witcher 3', 79.99),
                        (5, 2, 'Cyberpunk 2077', 199.90),
                        (6, 3, 'Hades', 47.49),
                        (7, 4, 'Horizon Chase Turbo', 37.99),
                        (8, 4, 'Ballistic Overkill', 47.49);
                    """);

                stmt.executeUpdate("""
                    insert into jogo_genero values
                        (1, 1), (1, 3),
                        (2, 1), (2, 3),
                        (3, 1),
                        (4, 1), (4, 2),
                        (5, 1), (5, 2), (5, 3),
                        (6, 1), (6, 2), (6, 4),
                        (7, 4), (7, 5),
                        (8, 3), (8, 4);
                    """);

                stmt.executeUpdate("""
                    insert into pedido values
                        (1, 1, '2026-01-10'),
                        (2, 1, '2026-02-05'),
                        (3, 2, '2026-01-15'),
                        (4, 2, '2026-03-01'),
                        (5, 3, '2026-02-20'),
                        (6, 3, '2026-02-21'),
                        (7, 4, '2026-03-10'),
                        (8, 5, '2026-01-05'),
                        (9, 1, '2026-03-15');
                    """);

                stmt.executeUpdate("""
                    insert into item_pedido values
                        (1, 4, 79.99),
                        (2, 6, 47.49),
                        (3, 5, 199.90),
                        (4, 4, 79.99),
                        (5, 6, 47.49),
                        (6, 3, 19.99),
                        (7, 1, 29.99),
                        (8, 7, 37.99),
                        (9, 1, 29.99);
                    """);

                stmt.executeUpdate("""
                    insert into biblioteca values
                        (1, 4, 120.50, '2026-01-10'),
                        (1, 6, 45.00, '2026-02-05'),
                        (1, 1, 0.00, null),
                        (1, 2, 300.00, '2025-12-01'),
                        (2, 5, 80.00, '2026-01-15'),
                        (2, 4, 15.00, '2026-03-01'),
                        (2, 2, 500.00, '2025-11-20'),
                        (3, 6, 60.00, '2026-02-20'),
                        (3, 3, 10.00, '2026-02-21'),
                        (4, 1, 2.50, '2026-03-10'),
                        (4, 2, 0.00, null),
                        (5, 7, 33.00, '2026-01-05');
                    """);

                stmt.executeUpdate("""
                    insert into avaliacao values
                        (4, 1, 5, 'Obra-prima', '2026-02-01'),
                        (6, 1, 5, 'Viciante', '2026-03-01'),
                        (2, 1, 3, null, '2026-01-10'),
                        (5, 2, 3, 'Muitos bugs no lançamento', '2026-02-10'),
                        (4, 2, 4, null, '2026-03-20'),
                        (2, 2, 4, 'Clássico', '2025-12-15'),
                        (6, 3, 4, null, '2026-03-05'),
                        (3, 3, 5, 'Genial', '2026-03-01'),
                        (1, 4, 1, 'Não gostei', '2026-03-11'),
                        (7, 5, 5, 'Orgulho nacional', '2026-02-01');
                    """);

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao popular dados de teste: " + e.getMessage(), e);
        }
    }

    /**
     * Remove todas as tabelas e a visão e recria o banco com os dados iniciais.
     * Útil para resetar o estado antes de testes ou da gravação do vídeo.
     */
    public static void resetarBanco() {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = OFF;");
            stmt.execute("drop view if exists biblioteca_detalhada;");
            stmt.execute("drop table if exists avaliacao;");
            stmt.execute("drop table if exists biblioteca;");
            stmt.execute("drop table if exists item_pedido;");
            stmt.execute("drop table if exists pedido;");
            stmt.execute("drop table if exists jogo_genero;");
            stmt.execute("drop table if exists jogo;");
            stmt.execute("drop table if exists genero;");
            stmt.execute("drop table if exists desenvolvedora;");
            stmt.execute("drop table if exists amizade;");
            stmt.execute("drop table if exists conta;");
            stmt.execute("PRAGMA foreign_keys = ON;");
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao resetar banco de dados: " + e.getMessage(), e);
        }
        criarTabelas();
        popularDadosTesteSeVazio();
    }
}