package dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import org.sqlite.SQLiteConfig;

public class ConnectionFactory {

    private static final String URL = "jdbc:sqlite:sistema_steam.db";

    public static Connection getConnection() {
        try {
            SQLiteConfig config = new SQLiteConfig();
            config.enforceForeignKeys(true);
            return config.createConnection(URL);
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao conectar com o banco de dados SQLite.", e);
        }
    }

    //comandos de DDL definidos na etapa 1 do trabalho
    //esse método deve ser chamado na inicialização do programa
    public static void criarTabelas() {
        try (Connection conn = getConnection()) {
            criarTabelas(conn);
        } catch (SQLException e) {
            System.err.println("Erro crítico ao inicializar banco de dados: " + e.getMessage());
        }
    }

    //versão que recebe a conexão, usada também nos testes (banco em memória)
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
                status  varchar(10) not null default 'pendente',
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

        String sqlJogo_genero = """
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

        String sqlItem_pedido = """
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
                nota    integer not null
                        check (nota in (1, 2, 3, 4, 5)),
                comentario varchar(255),
                data_avaliacao date not null,
                primary key (id_jogo, id_conta),
                foreign key (id_conta, id_jogo) references biblioteca(id_conta, id_jogo) on delete cascade
            );
        """;

        //injeta as strings acima como comandos no servidor SQLite
        try (Statement stmt = conn.createStatement()) {

            stmt.execute(sqlConta);
            stmt.execute(sqlAmizade);
            stmt.execute(sqlDesenvolvedora);
            stmt.execute(sqlGenero);
            stmt.execute(sqlJogo);
            stmt.execute(sqlJogo_genero);
            stmt.execute(sqlPedido);
            stmt.execute(sqlItem_pedido);
            stmt.execute(sqlBiblioteca);
            stmt.execute(sqlAvaliacao);

        }
    }

}
