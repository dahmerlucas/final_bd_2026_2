package service;

import java.util.List;

import dao.BibliotecaDAO;
import model.BibliotecaDetalhada;

public class BibliotecaService {

    private final BibliotecaDAO bibliotecaDAO;

    public BibliotecaService(BibliotecaDAO bibliotecaDAO) {
        this.bibliotecaDAO = bibliotecaDAO;
    }

    public List<BibliotecaDetalhada> listar(int id_conta) {
        return bibliotecaDAO.listarDetalhada(id_conta);
    }
}
