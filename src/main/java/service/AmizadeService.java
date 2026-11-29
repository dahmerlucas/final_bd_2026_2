package service;

import java.util.List;

import dao.AmizadeDAO;
import dao.ContaDAO;
import model.Amizade;
import model.Conta;
import model.StatusAmizade;

public class AmizadeService {

    private final ContaDAO contaDAO;
    private final AmizadeDAO amizadeDAO;

    public AmizadeService(ContaDAO contaDAO, AmizadeDAO amizadeDAO) {
        this.contaDAO = contaDAO;
        this.amizadeDAO = amizadeDAO;
    }

    public List<Conta> listarAmigos(int id_conta) {
        return contaDAO.listarAmigos(id_conta);
    }

    //o destinatário é identificado pelo email, que é único; retorna a conta que recebeu o pedido
    public Conta enviarPedido(int id_conta, String email) {
        Conta destinatario = contaDAO.buscarPorEmail(email);
        if (destinatario == null) {
            throw new IllegalArgumentException("Conta não encontrada.");
        }
        int id_destinatario = destinatario.getIDConta();
        if (id_destinatario == id_conta) {
            throw new IllegalArgumentException("Você não pode enviar um pedido de amizade para si mesmo.");
        }

        //pode haver um registro em cada sentido
        Amizade enviada = amizadeDAO.buscar(id_conta, id_destinatario);
        Amizade recebida = amizadeDAO.buscar(id_destinatario, id_conta);
        if (temStatus(enviada, StatusAmizade.ACEITA) || temStatus(recebida, StatusAmizade.ACEITA)) {
            throw new IllegalArgumentException("Vocês já são amigos.");
        }
        if (temStatus(enviada, StatusAmizade.PENDENTE)) {
            throw new IllegalArgumentException("Você já enviou um pedido para essa conta.");
        }
        if (temStatus(recebida, StatusAmizade.PENDENTE)) {
            throw new IllegalArgumentException("Essa conta já enviou um pedido para você.");
        }

        if (enviada != null) {
            //pedido anterior foi recusado: volta a ser pendente
            enviada.setStatus(StatusAmizade.PENDENTE);
            amizadeDAO.atualizar(enviada);
        } else {
            amizadeDAO.inserir(new Amizade(id_conta, id_destinatario));
        }
        return destinatario;
    }

    public List<Conta> listarPedidosRecebidos(int id_conta) {
        return contaDAO.listarSolicitantesPendentes(id_conta);
    }

    public void aceitarPedido(int id_conta, int id_solicitante) {
        responderPedido(id_conta, id_solicitante, StatusAmizade.ACEITA);
    }

    public void recusarPedido(int id_conta, int id_solicitante) {
        responderPedido(id_conta, id_solicitante, StatusAmizade.RECUSADA);
    }

    //só o destinatário responde, e só enquanto o pedido estiver pendente
    private void responderPedido(int id_conta, int id_solicitante, StatusAmizade resposta) {
        Amizade pedido = amizadeDAO.buscar(id_solicitante, id_conta);
        if (!temStatus(pedido, StatusAmizade.PENDENTE)) {
            throw new IllegalArgumentException("Não há pedido pendente dessa conta.");
        }
        pedido.setStatus(resposta);
        amizadeDAO.atualizar(pedido);
    }

    //vale para os dois lados, tanto faz quem enviou o pedido
    public void desfazer(int id_conta, int id_amigo) {
        boolean desfeita = desfazerSeAceita(id_conta, id_amigo) | desfazerSeAceita(id_amigo, id_conta);
        if (!desfeita) {
            throw new IllegalArgumentException("Essa conta não está na sua lista de amigos.");
        }
    }

    private boolean desfazerSeAceita(int id_solicitante, int id_destinatario) {
        return temStatus(amizadeDAO.buscar(id_solicitante, id_destinatario), StatusAmizade.ACEITA)
                && amizadeDAO.deletar(id_solicitante, id_destinatario);
    }

    private boolean temStatus(Amizade amizade, StatusAmizade status) {
        return amizade != null && amizade.getStatus() == status;
    }
}
