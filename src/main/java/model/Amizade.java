package model;

// tabela amizade: status é 'pendente', 'aceita' ou 'recusada'
public class Amizade {

    private int id_solicitante;
    private int id_destinatario;
    private StatusAmizade status;

    public Amizade() {
    }

    public Amizade(int id_solicitante, int id_destinatario) {
        this.id_solicitante = id_solicitante;
        this.id_destinatario = id_destinatario;
        this.status = StatusAmizade.PENDENTE;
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
