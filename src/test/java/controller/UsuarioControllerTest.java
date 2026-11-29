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

    private StatusAmizade status(Conta solicitante, Conta destinatario) {
        Amizade amizade = new AmizadeDAO(conexao).buscar(solicitante.getIDConta(), destinatario.getIDConta());
        return amizade == null ? null : amizade.getStatus();
    }

    private void amizade(Conta solicitante, Conta destinatario, StatusAmizade status) {
        new AmizadeDAO(conexao).inserir(new Amizade(solicitante.getIDConta(), destinatario.getIDConta(), status));
    }

    @Test
    void pedidoDeAmizadeFicaPendente() {
        assertEquals("bruno", controller.enviarPedidoAmizade("bruno@email.com").getUsername());
        assertEquals(StatusAmizade.PENDENTE, status(ana, bruno));
        assertNull(status(bruno, ana));
        assertTrue(controller.amigos().isEmpty());
    }

    @Test
    void pedidoDeAmizadeRejeitaContaInexistenteESiMesmo() {
        assertRejeita("Conta não encontrada.", () -> controller.enviarPedidoAmizade("ninguem@email.com"));
        assertRejeita("Você não pode enviar um pedido de amizade para si mesmo.", () -> controller.enviarPedidoAmizade("ana@email.com"));
        assertNull(status(ana, ana));
    }

    @Test
    void pedidoDeAmizadeRejeitaRepetidos() {
        controller.enviarPedidoAmizade("bruno@email.com");
        assertRejeita("Você já enviou um pedido para essa conta.", () -> controller.enviarPedidoAmizade("bruno@email.com"));

        controller.login("bruno@email.com", "senha");
        assertRejeita("Essa conta já enviou um pedido para você.", () -> controller.enviarPedidoAmizade("ana@email.com"));
        assertNull(status(bruno, ana));
    }

    @Test
    void pedidoDeAmizadeRejeitaQuemJaEAmigoNosDoisSentidos() {
        amizade(ana, bruno, StatusAmizade.ACEITA);
        amizade(carla, ana, StatusAmizade.ACEITA);
        assertRejeita("Vocês já são amigos.", () -> controller.enviarPedidoAmizade("bruno@email.com"));
        assertRejeita("Vocês já são amigos.", () -> controller.enviarPedidoAmizade("carla@email.com"));
        assertNull(status(ana, carla));
    }

    @Test
    void pedidoRecusadoPodeSerReenviadoPorQualquerLado() {
        amizade(ana, bruno, StatusAmizade.RECUSADA);
        controller.enviarPedidoAmizade("bruno@email.com");
        assertEquals(StatusAmizade.PENDENTE, status(ana, bruno));

        amizade(carla, ana, StatusAmizade.RECUSADA);
        controller.enviarPedidoAmizade("carla@email.com");
        assertEquals(StatusAmizade.PENDENTE, status(ana, carla));
        assertEquals(StatusAmizade.RECUSADA, status(carla, ana));
    }

    @Test
    void desfazerAmizadeValeParaOsDoisLados() {
        amizade(ana, bruno, StatusAmizade.ACEITA);
        amizade(carla, ana, StatusAmizade.ACEITA);
        amizade(bruno, carla, StatusAmizade.ACEITA);

        controller.desfazerAmizade(carla.getIDConta()); //pedido recebido pela ana
        assertEquals(List.of("bruno"), controller.amigos().stream().map(Conta::getUsername).toList());
        controller.desfazerAmizade(bruno.getIDConta()); //pedido enviado pela ana
        assertTrue(controller.amigos().isEmpty());

        //a amizade entre os outros dois continua
        controller.login("bruno@email.com", "senha");
        assertEquals(List.of("carla"), controller.amigos().stream().map(Conta::getUsername).toList());
    }

    @Test
    void desfazerAmizadeRemoveOsDoisRegistrosSeHouver() {
        amizade(ana, bruno, StatusAmizade.ACEITA);
        amizade(bruno, ana, StatusAmizade.ACEITA);
        controller.desfazerAmizade(bruno.getIDConta());
        assertNull(status(ana, bruno));
        assertNull(status(bruno, ana));
        controller.enviarPedidoAmizade("bruno@email.com"); //dá para pedir de novo
        assertEquals(StatusAmizade.PENDENTE, status(ana, bruno));
    }

    @Test
    void desfazerAmizadeNaoMexeEmPedidosNaoAceitos() {
        amizade(ana, bruno, StatusAmizade.PENDENTE);
        amizade(carla, ana, StatusAmizade.RECUSADA);
        String mensagem = "Essa conta não está na sua lista de amigos.";
        assertRejeita(mensagem, () -> controller.desfazerAmizade(bruno.getIDConta()));
        assertRejeita(mensagem, () -> controller.desfazerAmizade(carla.getIDConta()));
        assertRejeita(mensagem, () -> controller.desfazerAmizade(ana.getIDConta()));
        assertRejeita(mensagem, () -> controller.desfazerAmizade(999));
        assertEquals(StatusAmizade.PENDENTE, status(ana, bruno));
        assertEquals(StatusAmizade.RECUSADA, status(carla, ana));
    }

    @Test
    void pedidosRecebidosSaoSoOsPendentesEnviadosParaAConta() {
        Conta diego = conta("diego", "0");
        Conta eva = conta("eva", "0");
        amizade(carla, ana, StatusAmizade.PENDENTE);
        amizade(bruno, ana, StatusAmizade.PENDENTE);
        amizade(ana, diego, StatusAmizade.PENDENTE); //enviado, não recebido
        amizade(eva, ana, StatusAmizade.RECUSADA);
        amizade(bruno, carla, StatusAmizade.PENDENTE); //de outra conta

        assertEquals(List.of("bruno", "carla"), controller.pedidosRecebidos().stream().map(Conta::getUsername).toList());
    }

    @Test
    void aceitarPedidoCriaAmizadeParaOsDoisLados() {
        controller.enviarPedidoAmizade("bruno@email.com");
        controller.login("bruno@email.com", "senha");
        controller.aceitarPedido(ana.getIDConta());

        assertEquals(StatusAmizade.ACEITA, status(ana, bruno));
        assertTrue(controller.pedidosRecebidos().isEmpty());
        assertEquals(List.of("ana"), controller.amigos().stream().map(Conta::getUsername).toList());
        controller.login("ana@email.com", "senha");
        assertEquals(List.of("bruno"), controller.amigos().stream().map(Conta::getUsername).toList());
    }

    @Test
    void recusarPedidoNaoCriaAmizade() {
        amizade(bruno, ana, StatusAmizade.PENDENTE);
        controller.recusarPedido(bruno.getIDConta());
        assertEquals(StatusAmizade.RECUSADA, status(bruno, ana));
        assertTrue(controller.pedidosRecebidos().isEmpty());
        assertTrue(controller.amigos().isEmpty());
    }

    @Test
    void soODestinatarioRespondeEApenasPedidosPendentes() {
        String mensagem = "Não há pedido pendente dessa conta.";
        controller.enviarPedidoAmizade("bruno@email.com");
        //quem enviou não pode aceitar o próprio pedido
        assertRejeita(mensagem, () -> controller.aceitarPedido(bruno.getIDConta()));
        assertRejeita(mensagem, () -> controller.aceitarPedido(ana.getIDConta()));
        assertRejeita(mensagem, () -> controller.aceitarPedido(999));
        assertEquals(StatusAmizade.PENDENTE, status(ana, bruno));

        amizade(carla, ana, StatusAmizade.ACEITA);
        assertRejeita(mensagem, () -> controller.recusarPedido(carla.getIDConta()));
        assertEquals(StatusAmizade.ACEITA, status(carla, ana));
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
        return controller.loja(FiltroLoja.NENHUM).stream().filter(j -> j.id_jogo() == jogo.getIdJogo()).findFirst().orElseThrow();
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
                titulos(FiltroLoja.NENHUM));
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

    // filtros da loja

    private List<String> titulos(FiltroLoja filtro) {
        return controller.loja(filtro).stream().map(JogoLoja::titulo).toList();
    }

    private BigDecimal valor(String texto) {
        return texto == null ? null : new BigDecimal(texto);
    }

    private List<String> titulosPorPreco(String minimo, String maximo) {
        return titulos(FiltroLoja.NENHUM.comPreco(valor(minimo), valor(maximo)));
    }

    private void avaliarCounter(int... notas) {
        List<String> nomes = List.of("ana", "bruno", "carla");
        for (int i = 0; i < notas.length; i++) {
            controller.login(nomes.get(i) + "@email.com", "senha");
            controller.comprar(counter.getIdJogo());
            controller.avaliar(counter.getIdJogo(), notas[i], null);
        }
    }

    @Test
    void filtroPorPrecoIncluiOsLimites() {
        assertEquals(List.of("Counter-Strike 2", "Portal 2"), titulosPorPreco(null, "19.99"));
        assertEquals(List.of("Counter-Strike 2"), titulosPorPreco(null, "19.98"));
        assertEquals(List.of("Counter-Strike 2"), titulosPorPreco(null, "0"));
        assertEquals(List.of("Cyberpunk 2077", "Portal 2"), titulosPorPreco("19.99", null));
        assertEquals(List.of("Cyberpunk 2077"), titulosPorPreco("20", "199.90"));
        assertEquals(List.of("Portal 2"), titulosPorPreco("19.99", "19.99"));
        assertTrue(titulosPorPreco("500", null).isEmpty());
    }

    @Test
    void filtroPorGeneroMostraTodosOsGenerosDoJogo() {
        darGeneros(portal, "Puzzle", "Aventura");
        darGeneros(counter, "FPS");
        Genero puzzle = controller.generos().stream().filter(g -> g.getNomeg().equals("Puzzle")).findFirst().orElseThrow();

        List<JogoLoja> jogos = controller.loja(FiltroLoja.NENHUM.comGenero(puzzle));
        assertEquals(1, jogos.size());
        assertEquals("Aventura, Puzzle", jogos.get(0).generos());
        assertRejeita("Gênero não encontrado.", () -> controller.genero(999));
    }

    @Test
    void filtroPorDesenvolvedora() {
        Desenvolvedora aquiris = new Desenvolvedora("Aquiris", "Brasil");
        new DesenvolvedoraDAO(conexao).inserir(aquiris);
        assertTrue(titulos(FiltroLoja.NENHUM.comDesenvolvedora(aquiris)).isEmpty());
        jogo(aquiris, "Horizon Chase", "37.99");

        assertEquals(List.of("Horizon Chase"), titulos(FiltroLoja.NENHUM.comDesenvolvedora(aquiris)));
        assertEquals(List.of("Aquiris", "Valve"), controller.desenvolvedoras().stream().map(Desenvolvedora::getNomed).toList());
        assertRejeita("Desenvolvedora não encontrada.", () -> controller.desenvolvedora(999));
    }

    @Test
    void filtroPorAvaliacaoUsaAMediaMostradaNaLoja() {
        avaliarCounter(5, 4, 4); //média 4,333..., mostrada como 4,3
        for (String nota : List.of("1", "4", "4.3")) {
            assertEquals(List.of("Counter-Strike 2"), titulos(FiltroLoja.NENHUM.comNotaMinima(valor(nota))), nota);
        }
        assertTrue(titulos(FiltroLoja.NENHUM.comNotaMinima(valor("4.4"))).isEmpty());
        assertTrue(titulos(FiltroLoja.NENHUM.comNotaMinima(valor("5"))).isEmpty());
    }

    @Test
    void filtrosPodemSerCombinados() {
        darGeneros(portal, "Puzzle");
        Genero puzzle = controller.generos().get(0);
        Desenvolvedora valve = controller.desenvolvedoras().get(0);
        avaliarCounter(5);
        controller.login("ana@email.com", "senha");
        controller.comprar(portal.getIdJogo());
        controller.avaliar(portal.getIdJogo(), 3, null);

        FiltroLoja filtro = FiltroLoja.NENHUM.comPreco(null, valor("20")).comGenero(puzzle).comDesenvolvedora(valve)
                .comNotaMinima(valor("3"));
        assertEquals(List.of("Portal 2"), titulos(filtro));
        assertEquals(List.of("Counter-Strike 2", "Portal 2"), titulos(filtro.comGenero(null)));
        assertTrue(titulos(filtro.comNotaMinima(valor("4"))).isEmpty());
        assertTrue(titulos(filtro.comPreco(valor("20"), null)).isEmpty());
        //"na sua biblioteca" continua valendo para a conta logada
        assertTrue(controller.loja(filtro).get(0).possui());
        controller.login("bruno@email.com", "senha");
        assertFalse(controller.loja(filtro).get(0).possui());
    }

    @Test
    void filtroRejeitaValoresInvalidos() {
        assertRejeita("O preço não pode ser negativo.", () -> titulosPorPreco("-1", null));
        assertRejeita("O preço não pode ser negativo.", () -> titulosPorPreco(null, "-0.01"));
        assertRejeita("O preço mínimo não pode ser maior que o máximo.", () -> titulosPorPreco("20", "19.99"));
        for (String nota : List.of("0", "0.9", "5.1")) {
            assertRejeita("A nota mínima deve ser de 1 a 5.", () -> titulos(FiltroLoja.NENHUM.comNotaMinima(valor(nota))));
        }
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
