package service;

import java.util.List;

import dao.AvaliacaoDAO;
import dao.JogoDAO;
import model.AvaliacaoDetalhada;
import model.Jogo;
import model.JogoLoja;

public class LojaService {

    private final JogoDAO jogoDAO;
    private final AvaliacaoDAO avaliacaoDAO;

    public LojaService(JogoDAO jogoDAO, AvaliacaoDAO avaliacaoDAO) {
        this.jogoDAO = jogoDAO;
        this.avaliacaoDAO = avaliacaoDAO;
    }

    public List<JogoLoja> listar(int id_conta) {
        return jogoDAO.listarLoja(id_conta);
    }

    public Jogo buscarJogo(int id_jogo) {
        Jogo jogo = jogoDAO.buscarPorId(id_jogo);
        if (jogo == null) {
            throw new IllegalArgumentException("Jogo não encontrado.");
        }
        return jogo;
    }

    public List<AvaliacaoDetalhada> listarAvaliacoes(int id_jogo) {
        buscarJogo(id_jogo);
        return avaliacaoDAO.listarDetalhadaPorJogo(id_jogo);
    }
}
