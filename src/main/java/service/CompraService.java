package service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import dao.BibliotecaDAO;
import dao.ContaDAO;
import dao.ItemPedidoDAO;
import dao.JogoDAO;
import dao.PedidoDAO;
import model.Biblioteca;
import model.Conta;
import model.ItemPedido;
import model.Jogo;
import model.Pedido;

public class CompraService {

    private final Connection conexao;
    private final ContaDAO contaDAO;
    private final JogoDAO jogoDAO;
    private final PedidoDAO pedidoDAO;
    private final ItemPedidoDAO itemPedidoDAO;
    private final BibliotecaDAO bibliotecaDAO;

    //os DAOs precisam usar esta mesma conexão, para participarem da transação da compra
    public CompraService(Connection conexao) {
        this.conexao = conexao;
        this.contaDAO = new ContaDAO(conexao);
        this.jogoDAO = new JogoDAO(conexao);
        this.pedidoDAO = new PedidoDAO(conexao);
        this.itemPedidoDAO = new ItemPedidoDAO(conexao);
        this.bibliotecaDAO = new BibliotecaDAO(conexao);
    }

    public List<Jogo> listarDisponiveis(int id_conta) {
        return jogoDAO.listarNaoPossuidos(id_conta);
    }

    //debita o saldo, cria o pedido e inclui o jogo na biblioteca: ou tudo acontece, ou nada acontece
    public Jogo comprar(int id_conta, int id_jogo) {
        try {
            conexao.setAutoCommit(false);
            try {
                Jogo jogo = executarCompra(id_conta, id_jogo);
                conexao.commit();
                return jogo;
            } catch (RuntimeException | SQLException e) {
                conexao.rollback();
                throw e;
            } finally {
                conexao.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao processar a compra.", e);
        }
    }

    private Jogo executarCompra(int id_conta, int id_jogo) {
        Conta conta = contaDAO.buscarPorId(id_conta);
        if (conta == null) {
            throw new IllegalArgumentException("Conta não encontrada.");
        }
        Jogo jogo = jogoDAO.buscarPorId(id_jogo);
        if (jogo == null) {
            throw new IllegalArgumentException("Jogo não encontrado.");
        }
        if (bibliotecaDAO.buscar(id_conta, id_jogo) != null) {
            throw new IllegalArgumentException("Você já possui esse jogo.");
        }
        if (conta.getSaldo().compareTo(jogo.getPreco()) < 0) {
            throw new IllegalArgumentException("Saldo insuficiente.");
        }

        //jogos gratuitos entram na biblioteca sem gerar pedido
        if (jogo.getPreco().signum() > 0) {
            conta.setSaldo(conta.getSaldo().subtract(jogo.getPreco()));
            contaDAO.atualizar(conta);

            Pedido pedido = new Pedido(id_conta, LocalDate.now());
            pedidoDAO.inserir(pedido);
            itemPedidoDAO.inserir(new ItemPedido(pedido.getIdPedido(), id_jogo, jogo.getPreco()));
        }
        bibliotecaDAO.inserir(new Biblioteca(id_conta, id_jogo, BigDecimal.ZERO, null));
        return jogo;
    }
}
