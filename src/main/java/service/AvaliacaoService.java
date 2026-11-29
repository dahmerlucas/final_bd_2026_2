package service;

import java.time.LocalDate;

import dao.AvaliacaoDAO;
import dao.BibliotecaDAO;
import model.Avaliacao;

public class AvaliacaoService {

    private final AvaliacaoDAO avaliacaoDAO;
    private final BibliotecaDAO bibliotecaDAO;

    public AvaliacaoService(AvaliacaoDAO avaliacaoDAO, BibliotecaDAO bibliotecaDAO) {
        this.avaliacaoDAO = avaliacaoDAO;
        this.bibliotecaDAO = bibliotecaDAO;
    }

    //comentário vazio é gravado como null
    public Avaliacao avaliar(int id_conta, int id_jogo, int nota, String comentario) {
        if (bibliotecaDAO.buscar(id_conta, id_jogo) == null) {
            throw new IllegalArgumentException("Você só pode avaliar jogos da sua biblioteca.");
        }
        if (avaliacaoDAO.buscar(id_jogo, id_conta) != null) {
            throw new IllegalArgumentException("Você já avaliou esse jogo.");
        }
        if (nota < 1 || nota > 5) {
            throw new IllegalArgumentException("A nota deve ser de 1 a 5.");
        }
        String texto = comentario == null || comentario.isBlank() ? null : comentario.strip();
        if (texto != null && texto.length() > 255) {
            throw new IllegalArgumentException("O comentário deve ter no máximo 255 caracteres.");
        }

        Avaliacao avaliacao = new Avaliacao(id_jogo, id_conta, nota, texto, LocalDate.now());
        avaliacaoDAO.inserir(avaliacao);
        return avaliacao;
    }
}
