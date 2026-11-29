package dao;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.sql.Connection;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.sqlite.SQLiteConfig;

import model.*;

//cada teste roda num banco novo em memória, sem tocar no sistema_steam.db
class DAOTest {

    private Connection conexao;

    private ContaDAO contaDAO;
    private AmizadeDAO amizadeDAO;
    private DesenvolvedoraDAO desenvolvedoraDAO;
    private GeneroDAO generoDAO;
    private JogoDAO jogoDAO;
    private JogoGeneroDAO jogoGeneroDAO;
    private PedidoDAO pedidoDAO;
    private ItemPedidoDAO itemPedidoDAO;
    private BibliotecaDAO bibliotecaDAO;
    private AvaliacaoDAO avaliacaoDAO;

    private Conta ana;
    private Conta bruno;
    private Desenvolvedora valve;
    private Jogo portal;

    @BeforeEach
    void preparar() throws Exception {
        SQLiteConfig config = new SQLiteConfig();
        config.enforceForeignKeys(true);
        conexao = config.createConnection("jdbc:sqlite::memory:");
        ConnectionFactory.criarTabelas(conexao);

        contaDAO = new ContaDAO(conexao);
        amizadeDAO = new AmizadeDAO(conexao);
        desenvolvedoraDAO = new DesenvolvedoraDAO(conexao);
        generoDAO = new GeneroDAO(conexao);
        jogoDAO = new JogoDAO(conexao);
        jogoGeneroDAO = new JogoGeneroDAO(conexao);
        pedidoDAO = new PedidoDAO(conexao);
        itemPedidoDAO = new ItemPedidoDAO(conexao);
        bibliotecaDAO = new BibliotecaDAO(conexao);
        avaliacaoDAO = new AvaliacaoDAO(conexao);

        ana = new Conta("ana", "ana@email.com", "senha1", LocalDate.of(2000, 5, 10), "Brasil", new BigDecimal("50.00"));
        bruno = new Conta("bruno", "bruno@email.com", "senha2", LocalDate.of(1998, 11, 22), "Brasil", new BigDecimal("79.99"));
        contaDAO.inserir(ana);
        contaDAO.inserir(bruno);
        valve = new Desenvolvedora("Valve", "EUA");
        desenvolvedoraDAO.inserir(valve);
        portal = new Jogo(valve.getIdDesenvolvedora(), "Portal 2", new BigDecimal("19.99"));
        jogoDAO.inserir(portal);
    }

    @AfterEach
    void fechar() throws Exception {
        conexao.close();
    }

    private void darPortalParaAna() {
        bibliotecaDAO.inserir(new Biblioteca(ana.getIDConta(), portal.getIdJogo(), BigDecimal.ZERO, null));
    }

    //verifica que a operação foi barrada pelo banco, pela restrição esperada
    private void assertRestricao(String restricao, Runnable operacao) {
        RuntimeException e = assertThrows(RuntimeException.class, operacao::run);
        assertNotNull(e.getCause(), "deveria ter vindo de uma SQLException");
        assertTrue(e.getCause().getMessage().contains(restricao), e.getCause().getMessage());
    }

    // conta

    @Test
    void contaInsereEBuscaTodosOsCampos() {
        Conta lida = contaDAO.buscarPorId(bruno.getIDConta());
        assertEquals("bruno", lida.getUsername());
        assertEquals("bruno@email.com", lida.getEmail());
        assertEquals("senha2", lida.getSenha());
        assertEquals(LocalDate.of(1998, 11, 22), lida.getDataNascimento());
        assertEquals("Brasil", lida.getPais());
        assertEquals(new BigDecimal("79.99"), lida.getSaldo());
        assertNotEquals(ana.getIDConta(), bruno.getIDConta());
    }

    @Test
    void contaBuscaPorEmailEListar() {
        assertEquals(ana.getIDConta(), contaDAO.buscarPorEmail("ana@email.com").getIDConta());
        assertNull(contaDAO.buscarPorEmail("ninguem@email.com"));
        assertNull(contaDAO.buscarPorId(999));
        assertEquals(2, contaDAO.listar().size());
    }

    @Test
    void contaAtualizaSomenteAContaDada() {
        ana.setSaldo(new BigDecimal("30.01"));
        ana.setPais("Portugal");
        assertTrue(contaDAO.atualizar(ana));
        assertEquals(new BigDecimal("30.01"), contaDAO.buscarPorId(ana.getIDConta()).getSaldo());
        assertEquals("Portugal", contaDAO.buscarPorId(ana.getIDConta()).getPais());
        assertEquals(new BigDecimal("79.99"), contaDAO.buscarPorId(bruno.getIDConta()).getSaldo());
    }

    @Test
    void contaRejeitaSaldoNegativoEEmailRepetido() {
        ana.setSaldo(new BigDecimal("-0.01"));
        assertRestricao("CHECK", () -> contaDAO.atualizar(ana));
        Conta repetida = new Conta("x", "bruno@email.com", "s", LocalDate.of(2000, 1, 1), "Brasil", BigDecimal.ZERO);
        assertRestricao("UNIQUE", () -> contaDAO.inserir(repetida));
    }

    @Test
    void deletarContaApagaTudoAtreladoAEla() {
        darPortalParaAna();
        avaliacaoDAO.inserir(new Avaliacao(portal.getIdJogo(), ana.getIDConta(), 5, null, LocalDate.of(2026, 1, 1)));
        amizadeDAO.inserir(new Amizade(bruno.getIDConta(), ana.getIDConta()));
        Pedido pedido = new Pedido(ana.getIDConta(), LocalDate.of(2026, 1, 1));
        pedidoDAO.inserir(pedido);
        itemPedidoDAO.inserir(new ItemPedido(pedido.getIdPedido(), portal.getIdJogo(), portal.getPreco()));

        assertTrue(contaDAO.deletar(ana.getIDConta()));

        assertNull(contaDAO.buscarPorId(ana.getIDConta()));
        assertNull(bibliotecaDAO.buscar(ana.getIDConta(), portal.getIdJogo()));
        assertNull(avaliacaoDAO.buscar(portal.getIdJogo(), ana.getIDConta()));
        assertNull(amizadeDAO.buscar(bruno.getIDConta(), ana.getIDConta()));
        assertNull(pedidoDAO.buscarPorId(pedido.getIdPedido()));
        assertTrue(itemPedidoDAO.listarPorPedido(pedido.getIdPedido()).isEmpty());
        assertNotNull(jogoDAO.buscarPorId(portal.getIdJogo()));
        assertFalse(contaDAO.deletar(ana.getIDConta()));
    }

    // amizade

    @Test
    void amizadePendenteEAceita() {
        Amizade amizade = new Amizade(ana.getIDConta(), bruno.getIDConta());
        amizadeDAO.inserir(amizade);
        assertEquals(StatusAmizade.PENDENTE, amizadeDAO.buscar(ana.getIDConta(), bruno.getIDConta()).getStatus());

        amizade.setStatus(StatusAmizade.ACEITA);
        assertTrue(amizadeDAO.atualizar(amizade));
        //aparece para os dois lados
        assertEquals(1, amizadeDAO.listarPorConta(ana.getIDConta(), StatusAmizade.ACEITA).size());
        assertEquals(1, amizadeDAO.listarPorConta(bruno.getIDConta(), StatusAmizade.ACEITA).size());
        assertTrue(amizadeDAO.listarPorConta(ana.getIDConta(), StatusAmizade.PENDENTE).isEmpty());

        assertTrue(amizadeDAO.deletar(ana.getIDConta(), bruno.getIDConta()));
        assertNull(amizadeDAO.buscar(ana.getIDConta(), bruno.getIDConta()));
    }

    @Test
    void amizadeConsigoMesmoERejeitada() {
        assertRestricao("CHECK", () -> amizadeDAO.inserir(new Amizade(ana.getIDConta(), ana.getIDConta())));
    }

    // desenvolvedora, genero, jogo

    @Test
    void desenvolvedoraInsereBuscaELista() {
        desenvolvedoraDAO.inserir(new Desenvolvedora("Aquiris", "Brasil"));
        assertEquals("EUA", desenvolvedoraDAO.buscarPorId(valve.getIdDesenvolvedora()).getPais());
        List<Desenvolvedora> todas = desenvolvedoraDAO.listar();
        assertEquals(List.of("Aquiris", "Valve"), todas.stream().map(Desenvolvedora::getNomed).toList());
    }

    @Test
    void jogoAtualizaPreco() {
        portal.setPreco(new BigDecimal("9.90"));
        assertTrue(jogoDAO.atualizar(portal));
        Jogo lido = jogoDAO.buscarPorId(portal.getIdJogo());
        assertEquals(new BigDecimal("9.90"), lido.getPreco());
        assertEquals("Portal 2", lido.getTitulo());
        assertEquals(valve.getIdDesenvolvedora(), lido.getIdDesenvolvedora());
        assertEquals(1, jogoDAO.listar().size());
    }

    @Test
    void jogoExigeDesenvolvedoraExistente() {
        assertRestricao("FOREIGN KEY", () -> jogoDAO.inserir(new Jogo(999, "Fantasma", BigDecimal.ONE)));
    }

    @Test
    void jogosFiltradosPorGenero() {
        Genero puzzle = new Genero("Puzzle");
        Genero fps = new Genero("FPS");
        generoDAO.inserir(puzzle);
        generoDAO.inserir(fps);
        jogoGeneroDAO.inserir(new JogoGenero(portal.getIdJogo(), puzzle.getIdGenero()));

        assertEquals("Puzzle", generoDAO.buscarPorId(puzzle.getIdGenero()).getNomeg());
        assertEquals(List.of("FPS", "Puzzle"), generoDAO.listar().stream().map(Genero::getNomeg).toList());
        assertEquals("Portal 2", jogoDAO.listarPorGenero(puzzle.getIdGenero()).get(0).getTitulo());
        assertTrue(jogoDAO.listarPorGenero(fps.getIdGenero()).isEmpty());
        assertEquals(1, jogoGeneroDAO.listarPorJogo(portal.getIdJogo()).size());

        assertTrue(jogoGeneroDAO.deletar(portal.getIdJogo(), puzzle.getIdGenero()));
        assertTrue(jogoDAO.listarPorGenero(puzzle.getIdGenero()).isEmpty());
    }

    // pedido

    @Test
    void pedidoComItens() {
        Pedido antigo = new Pedido(ana.getIDConta(), LocalDate.of(2026, 1, 10));
        Pedido novo = new Pedido(ana.getIDConta(), LocalDate.of(2026, 2, 5));
        pedidoDAO.inserir(antigo);
        pedidoDAO.inserir(novo);
        itemPedidoDAO.inserir(new ItemPedido(novo.getIdPedido(), portal.getIdJogo(), new BigDecimal("15.50")));

        List<Pedido> pedidos = pedidoDAO.listarPorConta(ana.getIDConta());
        assertEquals(List.of(novo.getIdPedido(), antigo.getIdPedido()), pedidos.stream().map(Pedido::getIdPedido).toList());
        assertEquals(LocalDate.of(2026, 2, 5), pedidos.get(0).getDataPedido());
        assertTrue(pedidoDAO.listarPorConta(bruno.getIDConta()).isEmpty());

        List<ItemPedido> itens = itemPedidoDAO.listarPorPedido(novo.getIdPedido());
        assertEquals(1, itens.size());
        assertEquals(portal.getIdJogo(), itens.get(0).getIdJogo());
        assertEquals(new BigDecimal("15.50"), itens.get(0).getPrecoPago());
    }

    // biblioteca

    @Test
    void bibliotecaNuncaJogadoEDepoisJogado() {
        darPortalParaAna();
        Biblioteca item = bibliotecaDAO.buscar(ana.getIDConta(), portal.getIdJogo());
        assertNull(item.getUltimaSessao());
        assertEquals(new BigDecimal("0.00"), item.getHorasJogadas());

        item.setHorasJogadas(new BigDecimal("2.50"));
        item.setUltimaSessao(LocalDate.of(2026, 3, 10));
        assertTrue(bibliotecaDAO.atualizar(item));

        Biblioteca lida = bibliotecaDAO.listarPorConta(ana.getIDConta()).get(0);
        assertEquals(new BigDecimal("2.50"), lida.getHorasJogadas());
        assertEquals(LocalDate.of(2026, 3, 10), lida.getUltimaSessao());
        assertNull(bibliotecaDAO.buscar(bruno.getIDConta(), portal.getIdJogo()));
    }

    @Test
    void bibliotecaRejeitaSessaoNoFuturo() {
        assertRestricao("CHECK", () -> bibliotecaDAO.inserir(new Biblioteca(
                ana.getIDConta(), portal.getIdJogo(), BigDecimal.ZERO, LocalDate.now().plusDays(2))));
    }

    // avaliacao

    @Test
    void avaliacaoInsereAtualizaEDeleta() {
        darPortalParaAna();
        Avaliacao avaliacao = new Avaliacao(portal.getIdJogo(), ana.getIDConta(), 3, null, LocalDate.of(2026, 2, 1));
        avaliacaoDAO.inserir(avaliacao);
        assertNull(avaliacaoDAO.buscar(portal.getIdJogo(), ana.getIDConta()).getComentario());

        avaliacao.setNota(5);
        avaliacao.setComentario("Genial");
        assertTrue(avaliacaoDAO.atualizar(avaliacao));
        Avaliacao lida = avaliacaoDAO.listarPorJogo(portal.getIdJogo()).get(0);
        assertEquals(5, lida.getNota());
        assertEquals("Genial", lida.getComentario());
        assertEquals(LocalDate.of(2026, 2, 1), lida.getDataAvaliacao());

        assertTrue(avaliacaoDAO.deletar(portal.getIdJogo(), ana.getIDConta()));
        assertNull(avaliacaoDAO.buscar(portal.getIdJogo(), ana.getIDConta()));
    }

    @Test
    void avaliacaoExigeJogoNaBibliotecaENotaDe1A5() {
        LocalDate data = LocalDate.of(2026, 2, 1);
        assertRestricao("FOREIGN KEY", () -> avaliacaoDAO.inserir(
                new Avaliacao(portal.getIdJogo(), ana.getIDConta(), 5, null, data)));
        darPortalParaAna();
        assertRestricao("CHECK", () -> avaliacaoDAO.inserir(
                new Avaliacao(portal.getIdJogo(), ana.getIDConta(), 6, null, data)));
    }

    // conexão compartilhada: várias operações numa transação só

    @Test
    void rollbackDesfazOperacoesDeDAOsDiferentes() throws Exception {
        conexao.setAutoCommit(false);
        ana.setSaldo(BigDecimal.ZERO);
        contaDAO.atualizar(ana);
        darPortalParaAna();
        conexao.rollback();
        conexao.setAutoCommit(true);

        assertEquals(new BigDecimal("50.00"), contaDAO.buscarPorId(ana.getIDConta()).getSaldo());
        assertNull(bibliotecaDAO.buscar(ana.getIDConta(), portal.getIdJogo()));
    }
}
