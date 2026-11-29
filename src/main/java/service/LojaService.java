package service;

import java.math.BigDecimal;
import java.util.List;

import dao.AvaliacaoDAO;
import dao.DesenvolvedoraDAO;
import dao.GeneroDAO;
import dao.JogoDAO;
import model.AvaliacaoDetalhada;
import model.Desenvolvedora;
import model.FiltroLoja;
import model.Genero;
import model.Jogo;
import model.JogoLoja;

public class LojaService {

    private final JogoDAO jogoDAO;
    private final AvaliacaoDAO avaliacaoDAO;
    private final GeneroDAO generoDAO;
    private final DesenvolvedoraDAO desenvolvedoraDAO;

    public LojaService(JogoDAO jogoDAO, AvaliacaoDAO avaliacaoDAO, GeneroDAO generoDAO,
            DesenvolvedoraDAO desenvolvedoraDAO) {
        this.jogoDAO = jogoDAO;
        this.avaliacaoDAO = avaliacaoDAO;
        this.generoDAO = generoDAO;
        this.desenvolvedoraDAO = desenvolvedoraDAO;
    }

    public List<JogoLoja> listar(int id_conta, FiltroLoja filtro) {
        validar(filtro);
        return jogoDAO.listarLoja(id_conta, filtro);
    }

    private void validar(FiltroLoja filtro) {
        BigDecimal minimo = filtro.preco_minimo();
        BigDecimal maximo = filtro.preco_maximo();
        if ((minimo != null && minimo.signum() < 0) || (maximo != null && maximo.signum() < 0)) {
            throw new IllegalArgumentException("O preço não pode ser negativo.");
        }
        if (minimo != null && maximo != null && minimo.compareTo(maximo) > 0) {
            throw new IllegalArgumentException("O preço mínimo não pode ser maior que o máximo.");
        }
        BigDecimal nota = filtro.nota_minima();
        if (nota != null && (nota.compareTo(BigDecimal.ONE) < 0 || nota.compareTo(BigDecimal.valueOf(5)) > 0)) {
            throw new IllegalArgumentException("A nota mínima deve ser de 1 a 5.");
        }
    }

    public List<Genero> listarGeneros() {
        return generoDAO.listar();
    }

    public Genero buscarGenero(int id_genero) {
        Genero genero = generoDAO.buscarPorId(id_genero);
        if (genero == null) {
            throw new IllegalArgumentException("Gênero não encontrado.");
        }
        return genero;
    }

    public List<Desenvolvedora> listarDesenvolvedoras() {
        return desenvolvedoraDAO.listar();
    }

    public Desenvolvedora buscarDesenvolvedora(int id_desenvolvedora) {
        Desenvolvedora desenvolvedora = desenvolvedoraDAO.buscarPorId(id_desenvolvedora);
        if (desenvolvedora == null) {
            throw new IllegalArgumentException("Desenvolvedora não encontrada.");
        }
        return desenvolvedora;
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
