package controller;

import java.math.BigDecimal;
import java.sql.Connection;
import java.util.List;

import dao.AmizadeDAO;
import dao.AvaliacaoDAO;
import dao.BibliotecaDAO;
import dao.ContaDAO;
import dao.DesenvolvedoraDAO;
import dao.GeneroDAO;
import dao.JogoDAO;
import dao.SteamDAO;
import model.Avaliacao;
import model.AvaliacaoDetalhada;
import model.BibliotecaDetalhada;
import model.Conta;
import model.Desenvolvedora;
import model.FiltroLoja;
import model.Genero;
import model.Jogo;
import model.JogoLoja;
import service.AmizadeService;
import service.AvaliacaoService;
import service.BibliotecaService;
import service.CompraService;
import service.ContaService;
import service.LojaService;

//liga a tela do usuário aos services; toda operação vale só para a conta logada
public class UsuarioController {

    private final ContaService contaService;
    private final AmizadeService amizadeService;
    private final BibliotecaService bibliotecaService;
    private final CompraService compraService;
    private final AvaliacaoService avaliacaoService;
    private final LojaService lojaService;

    private Integer id_logado; //null se ninguém estiver logado

    public UsuarioController(Connection conexao) {
        ContaDAO contaDAO = new ContaDAO(conexao);
        BibliotecaDAO bibliotecaDAO = new BibliotecaDAO(conexao);
        AvaliacaoDAO avaliacaoDAO = new AvaliacaoDAO(conexao);
        this.contaService = new ContaService(contaDAO);
        this.amizadeService = new AmizadeService(contaDAO, new AmizadeDAO(conexao));
        this.bibliotecaService = new BibliotecaService(bibliotecaDAO);
        this.compraService = new CompraService(conexao);
        this.avaliacaoService = new AvaliacaoService(avaliacaoDAO, bibliotecaDAO);
        this.lojaService = new LojaService(new JogoDAO(conexao), avaliacaoDAO, new GeneroDAO(conexao),
                new DesenvolvedoraDAO(conexao));
    }

    public void login(String email, String senha) {
        id_logado = contaService.login(email, senha).getIDConta();
    }

    public void logout() {
        id_logado = null;
    }

    //sempre lida do banco, para o saldo estar atualizado
    public Conta perfil() {
        return contaService.buscar(idLogado());
    }

    public List<Conta> amigos() {
        return amizadeService.listarAmigos(idLogado());
    }

    public Conta enviarPedidoAmizade(String email) {
        return amizadeService.enviarPedido(idLogado(), email);
    }

    public List<Conta> pedidosRecebidos() {
        return amizadeService.listarPedidosRecebidos(idLogado());
    }

    public void aceitarPedido(int id_solicitante) {
        amizadeService.aceitarPedido(idLogado(), id_solicitante);
    }

    public void recusarPedido(int id_solicitante) {
        amizadeService.recusarPedido(idLogado(), id_solicitante);
    }

    public void desfazerAmizade(int id_amigo) {
        amizadeService.desfazer(idLogado(), id_amigo);
    }

    public List<BibliotecaDetalhada> biblioteca() {
        return bibliotecaService.listar(idLogado());
    }

    public Conta adicionarSaldo(BigDecimal valor) {
        return contaService.adicionarSaldo(idLogado(), valor);
    }

    public List<JogoLoja> loja(FiltroLoja filtro) {
        return lojaService.listar(idLogado(), filtro);
    }

    public List<Genero> generos() {
        return lojaService.listarGeneros();
    }

    public Genero genero(int id_genero) {
        return lojaService.buscarGenero(id_genero);
    }

    public List<Desenvolvedora> desenvolvedoras() {
        return lojaService.listarDesenvolvedoras();
    }

    public Desenvolvedora desenvolvedora(int id_desenvolvedora) {
        return lojaService.buscarDesenvolvedora(id_desenvolvedora);
    }

    public Jogo jogo(int id_jogo) {
        return lojaService.buscarJogo(id_jogo);
    }

    public List<AvaliacaoDetalhada> avaliacoes(int id_jogo) {
        return lojaService.listarAvaliacoes(id_jogo);
    }

    //reaproveita a consulta parametrizada 1 do modo administrador, que já imprime o resultado
    public void exibirRecomendacoes() {
        new SteamDAO().buscarRecomendacoesPorUsuario(perfil().getUsername());
    }

    public List<Jogo> jogosDisponiveis() {
        return compraService.listarDisponiveis(idLogado());
    }

    public Jogo comprar(int id_jogo) {
        return compraService.comprar(idLogado(), id_jogo);
    }

    public Avaliacao avaliar(int id_jogo, int nota, String comentario) {
        return avaliacaoService.avaliar(idLogado(), id_jogo, nota, comentario);
    }

    private int idLogado() {
        if (id_logado == null) {
            throw new IllegalStateException("Nenhuma conta está logada.");
        }
        return id_logado;
    }
}
