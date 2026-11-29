package model;

// tabela amizade: status é 'pendente', 'aceita' ou 'recusada'
public class Amizade {

    private int id_solicitante;
    private int id_destinatario;
    private StatusAmizade status;

    public Amizade() {
    }

    //para criação de um novo pedido de amizade, por padrão é pendente
    public Amizade(int id_solicitante, int id_destinatario) {
        this.id_solicitante = id_solicitante;
        this.id_destinatario = id_destinatario;
        this.status = StatusAmizade.PENDENTE;
    }

    //para instanciar uma amizade que já existe e tem status diferente de pendente
    public Amizade(int id_solicitante, int id_destinatario, StatusAmizade status) {
        this.id_solicitante = id_solicitante;
        this.id_destinatario = id_destinatario;
        this.status = status;
    }

    public int getIdSolicitante() {
        return id_solicitante;
    }

    public void setIdSolicitante(int id_solicitante) {
        this.id_solicitante = id_solicitante;
    }

    public int getIdDestinatario() {
        return id_destinatario;
    }

    public void setIdDestinatario(int id_destinatario) {
        this.id_destinatario = id_destinatario;
    }

    public StatusAmizade getStatus() {
        return status;
    }

    public void setStatus(StatusAmizade status) {
        this.status = status;
    }
}
