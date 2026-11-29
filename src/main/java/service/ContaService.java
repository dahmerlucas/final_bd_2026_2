package service;

import java.math.BigDecimal;
import java.time.LocalDate;

import dao.ContaDAO;
import model.Conta;

//regras de negócio de conta; violações viram IllegalArgumentException com mensagem para o usuário
public class ContaService {

    private final ContaDAO contaDAO;

    public ContaService(ContaDAO contaDAO) {
        this.contaDAO = contaDAO;
    }

    //toda conta nova começa com saldo 0
    public Conta cadastrar(String username, String email, String senha, LocalDate data_nascimento, String pais) {
        //o SQLite não impõe o tamanho de varchar(n), então os limites do modelo são verificados aqui
        validarTexto("Username", username, 20);
        validarTexto("Email", email, 40);
        validarTexto("Senha", senha, 20);
        validarTexto("País", pais, 40);

        if (data_nascimento == null || data_nascimento.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Data de nascimento inválida.");
        }
        if (contaDAO.buscarPorEmail(email) != null) {
            throw new IllegalArgumentException("Já existe uma conta com esse email.");
        }

        Conta conta = new Conta(username, email, senha, data_nascimento, pais, BigDecimal.ZERO);
        contaDAO.inserir(conta);
        return conta;
    }

    //mesma mensagem nos dois casos, para não revelar quais emails estão cadastrados
    public Conta login(String email, String senha) {
        Conta conta = contaDAO.buscarPorEmail(email);
        if (conta == null || !conta.getSenha().equals(senha)) {
            throw new IllegalArgumentException("Email ou senha inválidos.");
        }
        return conta;
    }

    public Conta buscar(int id_conta) {
        Conta conta = contaDAO.buscarPorId(id_conta);
        if (conta == null) {
            throw new IllegalArgumentException("Conta não encontrada.");
        }
        return conta;
    }

    //retorna a conta com o saldo atualizado
    public Conta adicionarSaldo(int id_conta, BigDecimal valor) {
        if (valor == null || valor.signum() <= 0) {
            throw new IllegalArgumentException("O valor deve ser maior que zero.");
        }
        if (valor.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("O valor deve ter no máximo duas casas decimais.");
        }

        Conta conta = buscar(id_conta);
        conta.setSaldo(conta.getSaldo().add(valor));
        contaDAO.atualizar(conta);
        return conta;
    }

    //tudo que está atrelado à conta é deletado junto
    public void excluir(int id_conta) {
        if (!contaDAO.deletar(id_conta)) {
            throw new IllegalArgumentException("Conta não encontrada.");
        }
    }

    private void validarTexto(String campo, String valor, int tamanhoMaximo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " é obrigatório(a).");
        }
        if (valor.length() > tamanhoMaximo) {
            throw new IllegalArgumentException(campo + " deve ter no máximo " + tamanhoMaximo + " caracteres.");
        }
    }
}
