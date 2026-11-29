package service;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.sql.Connection;
import java.time.LocalDate;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.sqlite.SQLiteConfig;

import dao.ConnectionFactory;
import dao.ContaDAO;
import model.Conta;

class ContaServiceTest {

    private static final LocalDate NASCIMENTO = LocalDate.of(2000, 5, 10);

    private Connection conexao;
    private ContaDAO contaDAO;
    private ContaService service;
    private Conta ana;

    @BeforeEach
    void preparar() throws Exception {
        SQLiteConfig config = new SQLiteConfig();
        config.enforceForeignKeys(true);
        conexao = config.createConnection("jdbc:sqlite::memory:");
        ConnectionFactory.criarTabelas(conexao);
        contaDAO = new ContaDAO(conexao);
        service = new ContaService(contaDAO);
        ana = service.cadastrar("ana", "ana@email.com", "senha1", NASCIMENTO, "Brasil");
    }

    @AfterEach
    void fechar() throws Exception {
        conexao.close();
    }

    private void assertRejeita(String mensagem, Runnable operacao) {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, operacao::run);
        assertEquals(mensagem, e.getMessage());
    }

    private void assertCadastroRejeitado(String mensagem, String username, String email, String senha,
            LocalDate nascimento, String pais) {
        assertRejeita(mensagem, () -> service.cadastrar(username, email, senha, nascimento, pais));
        assertEquals(1, contaDAO.listar().size());
    }

    @Test
    void cadastroGravaContaComSaldoZero() {
        Conta lida = contaDAO.buscarPorId(ana.getIDConta());
        assertEquals("ana", lida.getUsername());
        assertEquals(NASCIMENTO, lida.getDataNascimento());
        assertEquals(new BigDecimal("0.00"), lida.getSaldo());
    }

    @Test
    void cadastroRejeitaEmailRepetido() {
        assertCadastroRejeitado("Já existe uma conta com esse email.", "outra", "ana@email.com", "s", NASCIMENTO, "Brasil");
    }

    @Test
    void cadastroRejeitaCamposVazios() {
        assertCadastroRejeitado("Username é obrigatório(a).", " ", "b@email.com", "s", NASCIMENTO, "Brasil");
        assertCadastroRejeitado("Email é obrigatório(a).", "b", null, "s", NASCIMENTO, "Brasil");
        assertCadastroRejeitado("Senha é obrigatório(a).", "b", "b@email.com", "", NASCIMENTO, "Brasil");
        assertCadastroRejeitado("País é obrigatório(a).", "b", "b@email.com", "s", NASCIMENTO, null);
    }

    @Test
    void cadastroRespeitaTamanhoMaximoDoModelo() {
        assertCadastroRejeitado("Username deve ter no máximo 20 caracteres.", "a".repeat(21), "b@email.com", "s", NASCIMENTO, "Brasil");
        assertCadastroRejeitado("Email deve ter no máximo 40 caracteres.", "b", "a".repeat(41), "s", NASCIMENTO, "Brasil");
        assertCadastroRejeitado("Senha deve ter no máximo 20 caracteres.", "b", "b@email.com", "a".repeat(21), NASCIMENTO, "Brasil");
        assertCadastroRejeitado("País deve ter no máximo 40 caracteres.", "b", "b@email.com", "s", NASCIMENTO, "a".repeat(41));
        //no limite é aceito
        service.cadastrar("a".repeat(20), "a".repeat(40), "a".repeat(20), NASCIMENTO, "a".repeat(40));
    }

    @Test
    void cadastroRejeitaDataDeNascimentoInvalida() {
        assertCadastroRejeitado("Data de nascimento inválida.", "b", "b@email.com", "s", null, "Brasil");
        assertCadastroRejeitado("Data de nascimento inválida.", "b", "b@email.com", "s", LocalDate.now().plusDays(1), "Brasil");
    }

    @Test
    void loginComCredenciaisCertas() {
        assertEquals(ana.getIDConta(), service.login("ana@email.com", "senha1").getIDConta());
    }

    @Test
    void loginRejeitaSenhaErradaEEmailInexistente() {
        assertRejeita("Email ou senha inválidos.", () -> service.login("ana@email.com", "errada"));
        assertRejeita("Email ou senha inválidos.", () -> service.login("ana@email.com", null));
        assertRejeita("Email ou senha inválidos.", () -> service.login("ninguem@email.com", "senha1"));
        assertRejeita("Email ou senha inválidos.", () -> service.login(null, "senha1"));
    }

    @Test
    void adicionarSaldoSomaSemErroDeArredondamento() {
        for (int i = 0; i < 10; i++) {
            service.adicionarSaldo(ana.getIDConta(), new BigDecimal("0.10"));
        }
        Conta atualizada = service.adicionarSaldo(ana.getIDConta(), new BigDecimal("79.99"));
        assertEquals(new BigDecimal("80.99"), atualizada.getSaldo());
        assertEquals(new BigDecimal("80.99"), service.buscar(ana.getIDConta()).getSaldo());
    }

    @Test
    void adicionarSaldoRejeitaValoresInvalidos() {
        int id = ana.getIDConta();
        assertRejeita("O valor deve ser maior que zero.", () -> service.adicionarSaldo(id, null));
        assertRejeita("O valor deve ser maior que zero.", () -> service.adicionarSaldo(id, BigDecimal.ZERO));
        assertRejeita("O valor deve ser maior que zero.", () -> service.adicionarSaldo(id, new BigDecimal("-5")));
        assertRejeita("O valor deve ter no máximo duas casas decimais.", () -> service.adicionarSaldo(id, new BigDecimal("1.001")));
        assertRejeita("Conta não encontrada.", () -> service.adicionarSaldo(999, BigDecimal.TEN));
        assertEquals(new BigDecimal("0.00"), service.buscar(id).getSaldo());
        //zeros à direita não contam como casas decimais
        assertEquals(new BigDecimal("1.50"), contaComSaldo(id, "1.5000"));
    }

    private BigDecimal contaComSaldo(int id, String valor) {
        service.adicionarSaldo(id, new BigDecimal(valor));
        return service.buscar(id).getSaldo();
    }

    @Test
    void excluirRemoveAConta() {
        service.excluir(ana.getIDConta());
        assertRejeita("Conta não encontrada.", () -> service.buscar(ana.getIDConta()));
        assertRejeita("Conta não encontrada.", () -> service.excluir(ana.getIDConta()));
    }
}
