package controller;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.sqlite.SQLiteConfig;

import dao.*;
import model.*;

//testa o modo usuário de ponta a ponta (controller -> services -> DAOs -> banco em memória)
class UsuarioControllerTest {

    private Connection conexao;
    private UsuarioController controller;
    private Conta ana;
    private Conta bruno;
    private Conta carla;
    private Jogo portal;
    private Jogo counter; //gratuito
    private Jogo cyberpunk; //mais caro que o saldo da ana

    @BeforeEach
    void preparar() throws Exception {
        SQLiteConfig config = new SQLiteConfig();
        config.enforceForeignKeys(true);
        conexao = config.createConnection("jdbc:sqlite::memory:");
        ConnectionFactory.criarTabelas(conexao);

        ana = conta("ana", "50.00");
        bruno = conta("bruno", "0.00");
        carla = conta("carla", "0.00");
        Desenvolvedora valve = new Desenvolvedora("Valve", "EUA");
        new DesenvolvedoraDAO(conexao).inserir(valve);
        portal = jogo(valve, "Portal 2", "19.99");
        counter = jogo(valve, "Counter-Strike 2", "0.00");
        cyberpunk = jogo(valve, "Cyberpunk 2077", "199.90");

        controller = new UsuarioController(conexao);
        controller.login("ana@email.com", "senha");
    }

    @AfterEach
    void fechar() throws Exception {
        conexao.close();
    }

    private Conta conta(String nome, String saldo) {
        Conta conta = new Conta(nome, nome + "@email.com", "senha", LocalDate.of(2000, 1, 1), "Brasil", new BigDecimal(saldo));
        new ContaDAO(conexao).inserir(conta);
        return conta;
    }

    private Jogo jogo(Desenvolvedora dev, String titulo, String preco) {
        Jogo jogo = new Jogo(dev.getIdDesenvolvedora(), titulo, new BigDecimal(preco));
        new JogoDAO(conexao).inserir(jogo);
        return jogo;
    }

    private void assertRejeita(String mensagem, Runnable operacao) {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, operacao::run);
        assertEquals(mensagem, e.getMessage());
    }

    private void assertNadaMudou() {
        assertEquals(new BigDecimal("50.00"), controller.perfil().getSaldo());
        assertTrue(controller.biblioteca().isEmpty());
        assertTrue(new PedidoDAO(conexao).listarPorConta(ana.getIDConta()).isEmpty());
    }

    // login

    @Test
    void operacoesExigemLogin() {
        controller.logout();
        assertThrows(IllegalStateException.class, controller::perfil);
        assertThrows(IllegalStateException.class, controller::amigos);
        assertThrows(IllegalStateException.class, controller::biblioteca);
        assertThrows(IllegalStateException.class, () -> controller.comprar(portal.getIdJogo()));
    }

    @Test
    void loginErradoNaoEntra() {
        controller.logout();
        assertRejeita("Email ou senha inválidos.", () -> controller.login("ana@email.com", "errada"));
        assertThrows(IllegalStateException.class, controller::perfil);
    }

    @Test
    void perfilEhODaContaLogada() {
        assertEquals("ana", controller.perfil().getUsername());
        controller.login("bruno@email.com", "senha");
        assertEquals("bruno", controller.perfil().getUsername());
    }

    // amigos

    @Test
    void amigosSaoSoAsAmizadesAceitasNosDoisSentidos() {
        Conta diego = conta("diego", "0");
        AmizadeDAO dao = new AmizadeDAO(conexao);
        dao.inserir(new Amizade(ana.getIDConta(), bruno.getIDConta(), StatusAmizade.ACEITA));
        dao.inserir(new Amizade(bruno.getIDConta(), ana.getIDConta(), StatusAmizade.ACEITA)); //não duplica
        dao.inserir(new Amizade(carla.getIDConta(), ana.getIDConta(), StatusAmizade.ACEITA));
        dao.inserir(new Amizade(ana.getIDConta(), diego.getIDConta(), StatusAmizade.PENDENTE));
        dao.inserir(new Amizade(bruno.getIDConta(), diego.getIDConta(), StatusAmizade.ACEITA));

        assertEquals(List.of("bruno", "carla"), controller.amigos().stream().map(Conta::getUsername).toList());
    }

    // saldo

    @Test
    void adicionarSaldoSoAfetaAContaLogada() {
        assertEquals(new BigDecimal("60.50"), controller.adicionarSaldo(new BigDecimal("10.5")).getSaldo());
        assertEquals(new BigDecimal("60.50"), controller.perfil().getSaldo());
        controller.login("bruno@email.com", "senha");
        assertEquals(new BigDecimal("0.00"), controller.perfil().getSaldo());
    }

    // compra

    @Test
    void compraDebitaCriaPedidoEIncluiNaBiblioteca() {
        controller.comprar(portal.getIdJogo());

        assertEquals(new BigDecimal("30.01"), controller.perfil().getSaldo());
        List<BibliotecaDetalhada> itens = controller.biblioteca();
        assertEquals(1, itens.size());
        assertEquals("Portal 2", itens.get(0).titulo());
        assertEquals("Valve", itens.get(0).desenvolvedora());
        assertNull(itens.get(0).ultima_sessao());

        List<Pedido> pedidos = new PedidoDAO(conexao).listarPorConta(ana.getIDConta());
        assertEquals(1, pedidos.size());
        assertEquals(new BigDecimal("19.99"),
                new ItemPedidoDAO(conexao).listarPorPedido(pedidos.get(0).getIdPedido()).get(0).getPrecoPago());
        assertEquals(List.of("Counter-Strike 2", "Cyberpunk 2077"),
                controller.jogosDisponiveis().stream().map(Jogo::getTitulo).toList());
    }

    @Test
    void jogoGratuitoNaoGeraPedido() {
        controller.comprar(counter.getIdJogo());
        assertEquals(1, controller.biblioteca().size());
        assertEquals(new BigDecimal("50.00"), controller.perfil().getSaldo());
        assertTrue(new PedidoDAO(conexao).listarPorConta(ana.getIDConta()).isEmpty());
    }

    @Test
    void compraRejeitaSaldoInsuficienteEJogoInexistente() {
        assertRejeita("Saldo insuficiente.", () -> controller.comprar(cyberpunk.getIdJogo()));
        assertRejeita("Jogo não encontrado.", () -> controller.comprar(999));
        assertNadaMudou();
    }

    @Test
    void compraRepetidaNaoCobraDeNovo() {
        controller.comprar(portal.getIdJogo());
        assertRejeita("Você já possui esse jogo.", () -> controller.comprar(portal.getIdJogo()));
        assertEquals(new BigDecimal("30.01"), controller.perfil().getSaldo());
        assertEquals(1, new PedidoDAO(conexao).listarPorConta(ana.getIDConta()).size());
    }

    @Test
    void compraComSaldoExatoZeraOSaldo() {
        controller.adicionarSaldo(new BigDecimal("149.90"));
        controller.comprar(cyberpunk.getIdJogo());
        assertEquals(new BigDecimal("0.00"), controller.perfil().getSaldo());
    }

    @Test
    void falhaNoMeioDaCompraDesfazTudo() throws SQLException {
        //faz o último passo (biblioteca) falhar, depois do débito e do pedido
        try (Statement stmt = conexao.createStatement()) {
            stmt.execute("create trigger falha before insert on biblioteca begin select raise(abort, 'falha simulada'); end");
        }
        assertThrows(RuntimeException.class, () -> controller.comprar(portal.getIdJogo()));
        assertNadaMudou();
        assertTrue(conexao.getAutoCommit());

        try (Statement stmt = conexao.createStatement()) {
            stmt.execute("drop trigger falha");
        }
        controller.comprar(portal.getIdJogo());
        assertEquals(1, controller.biblioteca().size());
    }

    // loja

    private JogoLoja naLoja(Jogo jogo) {
        return controller.loja().stream().filter(j -> j.id_jogo() == jogo.getIdJogo()).findFirst().orElseThrow();
    }

    private void darGeneros(Jogo jogo, String... nomes) {
        for (String nome : nomes) {
            Genero genero = new Genero(nome);
            new GeneroDAO(conexao).inserir(genero);
            new JogoGeneroDAO(conexao).inserir(new JogoGenero(jogo.getIdJogo(), genero.getIdGenero()));
        }
    }

    @Test
    void lojaMostraTodosOsJogosInclusiveOsPossuidos() {
        controller.comprar(portal.getIdJogo());
        assertEquals(List.of("Counter-Strike 2", "Cyberpunk 2077", "Portal 2"),
                controller.loja().stream().map(JogoLoja::titulo).toList());
        assertTrue(naLoja(portal).possui());
        assertFalse(naLoja(counter).possui());
        controller.login("bruno@email.com", "senha");
        assertFalse(naLoja(portal).possui());
    }

    @Test
    void lojaMostraDetalhesDoJogo() {
        darGeneros(portal, "Puzzle", "Aventura");
        assertEquals("Aventura, Puzzle", naLoja(portal).generos());
        assertEquals("Valve", naLoja(portal).desenvolvedora());
        assertEquals(new BigDecimal("19.99"), naLoja(portal).preco());

        assertNull(naLoja(counter).generos());
        assertNull(naLoja(counter).nota_media());
        assertEquals(0, naLoja(counter).total_avaliacoes());
    }

    @Test
    void lojaCalculaMediaSemMultiplicarPorGenero() {
        darGeneros(counter, "FPS", "Aventura");
        int nota = 5;
        for (String nome : List.of("ana", "bruno", "carla")) {
            controller.login(nome + "@email.com", "senha");
            controller.comprar(counter.getIdJogo());
            controller.avaliar(counter.getIdJogo(), nota, null);
            nota = 4;
        }
        assertEquals(3, naLoja(counter).total_avaliacoes());
        assertEquals(new BigDecimal("4.3"), naLoja(counter).nota_media());
    }

    @Test
    void avaliacoesMostramAutorDaMaisRecenteParaAMaisAntiga() {
        for (Conta conta : List.of(ana, bruno)) {
            new BibliotecaDAO(conexao).inserir(new Biblioteca(conta.getIDConta(), portal.getIdJogo(), BigDecimal.ZERO, null));
        }
        AvaliacaoDAO dao = new AvaliacaoDAO(conexao);
        dao.inserir(new Avaliacao(portal.getIdJogo(), ana.getIDConta(), 5, "Genial", LocalDate.of(2026, 1, 1)));
        dao.inserir(new Avaliacao(portal.getIdJogo(), bruno.getIDConta(), 2, null, LocalDate.of(2026, 2, 1)));

        assertEquals(List.of(
                new AvaliacaoDetalhada("bruno", 2, null, LocalDate.of(2026, 2, 1)),
                new AvaliacaoDetalhada("ana", 5, "Genial", LocalDate.of(2026, 1, 1))),
                controller.avaliacoes(portal.getIdJogo()));
        assertTrue(controller.avaliacoes(counter.getIdJogo()).isEmpty());
        assertRejeita("Jogo não encontrado.", () -> controller.avaliacoes(999));
    }

    // avaliação

    @Test
    void avaliacaoEhGravadaParaAContaLogada() {
        controller.comprar(portal.getIdJogo());
        controller.avaliar(portal.getIdJogo(), 5, "  Genial ");
        Avaliacao lida = new AvaliacaoDAO(conexao).buscar(portal.getIdJogo(), ana.getIDConta());
        assertEquals(5, lida.getNota());
        assertEquals("Genial", lida.getComentario());
        assertEquals(LocalDate.now(), lida.getDataAvaliacao());
    }

    @Test
    void comentarioVazioViraNull() {
        controller.comprar(portal.getIdJogo());
        controller.avaliar(portal.getIdJogo(), 1, " ");
        assertNull(new AvaliacaoDAO(conexao).buscar(portal.getIdJogo(), ana.getIDConta()).getComentario());
    }

    @Test
    void avaliacaoRejeitaCasosInvalidos() {
        assertRejeita("Você só pode avaliar jogos da sua biblioteca.", () -> controller.avaliar(portal.getIdJogo(), 5, null));
        controller.comprar(portal.getIdJogo());
        assertRejeita("A nota deve ser de 1 a 5.", () -> controller.avaliar(portal.getIdJogo(), 0, null));
        assertRejeita("A nota deve ser de 1 a 5.", () -> controller.avaliar(portal.getIdJogo(), 6, null));
        assertRejeita("O comentário deve ter no máximo 255 caracteres.", () -> controller.avaliar(portal.getIdJogo(), 5, "a".repeat(256)));
        controller.avaliar(portal.getIdJogo(), 5, "a".repeat(255));
        assertRejeita("Você já avaliou esse jogo.", () -> controller.avaliar(portal.getIdJogo(), 4, null));
    }
}
