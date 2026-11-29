package service;

import java.util.List;

import dao.ContaDAO;
import model.Conta;

public class AmizadeService {

    private final ContaDAO contaDAO;

    public AmizadeService(ContaDAO contaDAO) {
        this.contaDAO = contaDAO;
    }

    public List<Conta> listarAmigos(int id_conta) {
        return contaDAO.listarAmigos(id_conta);
    }
}
