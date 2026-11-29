package view;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import controller.UsuarioController;
import model.AvaliacaoDetalhada;
import model.BibliotecaDetalhada;
import model.Conta;
import model.Desenvolvedora;
import model.FiltroLoja;
import model.Genero;
import model.Jogo;
import model.JogoLoja;

//tela do modo usuário: só mostra e altera dados da conta logada
public class UsuarioView {

    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final Scanner scanner;
    private final UsuarioController controller;

    public UsuarioView(Scanner scanner, UsuarioController controller) {
        this.scanner = scanner;
        this.controller = controller;
    }

    public void iniciar() {
        if (!login()) {
            return;
        }

        int opcao;
        do {
            exibirMenu();
            opcao = lerInt();
            try {
                switch (opcao) {
                    case 1 -> exibirPerfil();
                    case 2 -> visualizarAmigos();
                    case 3 -> exibirBiblioteca(controller.biblioteca());
                    case 4 -> adicionarSaldo();
                    case 5 -> visualizarLoja();
                    case 6 -> comprarJogo();
                    case 7 -> avaliarJogo();
                    case 0 -> System.out.println("Saindo da conta...");
                    default -> System.out.println("Opção inválida!");
                }
            } catch (IllegalArgumentException e) {
                //regra de negócio violada: a mensagem já é para o usuário
                System.out.println(e.getMessage());
            }
        } while (opcao != 0);

        controller.logout();
    }

    private boolean login() {
        System.out.println("\n=== Login ===");
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("Senha: ");
        String senha = scanner.nextLine();
        try {
            controller.login(email, senha);
            System.out.println("Bem-vindo(a), " + controller.perfil().getUsername() + "!");
            return true;
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    private void exibirMenu() {
        System.out.println("\n=== Steam - Modo Usuário ===");
        System.out.println("1. Meu perfil");
        System.out.println("2. Meus amigos");
        System.out.println("3. Minha biblioteca");
        System.out.println("4. Adicionar saldo");
        System.out.println("5. Visualizar loja");
        System.out.println("6. Comprar jogo");
        System.out.println("7. Avaliar jogo");
        System.out.println("0. Sair da conta");
        System.out.print("Escolha uma opção: ");
    }

    private void exibirPerfil() {
        Conta conta = controller.perfil();
        System.out.println("\n--- Meu perfil ---");
        System.out.println("Username:   " + conta.getUsername());
        System.out.println("Email:      " + conta.getEmail());
        System.out.println("Nascimento: " + conta.getDataNascimento().format(DATA));
        System.out.println("País:       " + conta.getPais());
        System.out.println("Saldo:      " + reais(conta.getSaldo()));
    }

    private void visualizarAmigos() {
        while (true) {
            List<Conta> amigos = controller.amigos();
            System.out.println("\n--- Meus amigos ---");
            if (amigos.isEmpty()) {
                System.out.println("Você ainda não tem amigos adicionados.");
            }
            for (Conta amigo : amigos) {
                System.out.printf("%3d | %-20s | %s%n", amigo.getIDConta(), amigo.getUsername(), amigo.getPais());
            }
            System.out.println("\n1. Enviar pedido de amizade");
            System.out.println("2. Desfazer amizade");
            System.out.println("3. Pedidos recebidos (" + controller.pedidosRecebidos().size() + ")");
            System.out.println("0. Voltar");
            System.out.print("Escolha uma opção: ");
            try {
                switch (lerInt()) {
                    case 1 -> enviarPedidoAmizade();
                    case 2 -> desfazerAmizade(amigos);
                    case 3 -> visualizarPedidos();
                    case 0 -> {
                        return;
                    }
                    default -> System.out.println("Opção inválida!");
                }
            } catch (IllegalArgumentException e) {
                //continua na lista de amigos
                System.out.println(e.getMessage());
            }
        }
    }

    private void enviarPedidoAmizade() {
        System.out.print("Email da conta (ENTER para voltar): ");
        String email = scanner.nextLine().trim();
        if (email.isEmpty()) {
            return;
        }
        Conta destinatario = controller.enviarPedidoAmizade(email);
        System.out.println("Pedido de amizade enviado para " + destinatario.getUsername() + "!");
    }

    private void visualizarPedidos() {
        while (true) {
            List<Conta> pedidos = controller.pedidosRecebidos();
            System.out.println("\n--- Pedidos de amizade recebidos ---");
            if (pedidos.isEmpty()) {
                System.out.println("Você não tem pedidos pendentes.");
                return;
            }
            for (Conta solicitante : pedidos) {
                System.out.printf("%3d | %-20s | %s%n", solicitante.getIDConta(), solicitante.getUsername(), solicitante.getPais());
            }
            System.out.println("\n1. Aceitar pedido");
            System.out.println("2. Recusar pedido");
            System.out.println("0. Voltar");
            System.out.print("Escolha uma opção: ");
            try {
                switch (lerInt()) {
                    case 1 -> responderPedido(true);
                    case 2 -> responderPedido(false);
                    case 0 -> {
                        return;
                    }
                    default -> System.out.println("Opção inválida!");
                }
            } catch (IllegalArgumentException e) {
                //continua nos pedidos
                System.out.println(e.getMessage());
            }
        }
    }

    private void responderPedido(boolean aceitar) {
        System.out.print("ID da conta que enviou o pedido (0 para voltar): ");
        int id_solicitante = lerInt();
        if (id_solicitante == 0) {
            return;
        }
        if (aceitar) {
            controller.aceitarPedido(id_solicitante);
            System.out.println("Pedido aceito! Vocês agora são amigos.");
        } else {
            controller.recusarPedido(id_solicitante);
            System.out.println("Pedido recusado.");
        }
    }

    private void desfazerAmizade(List<Conta> amigos) {
        if (amigos.isEmpty()) {
            System.out.println("Não há amizades para desfazer.");
            return;
        }
        System.out.print("ID do amigo (0 para voltar): ");
        int id_amigo = lerInt();
        if (id_amigo == 0) {
            return;
        }
        System.out.print("Tem certeza que deseja desfazer essa amizade? (s/n): ");
        if (!scanner.nextLine().trim().equalsIgnoreCase("s")) {
            System.out.println("Nada foi alterado.");
            return;
        }
        controller.desfazerAmizade(id_amigo);
        System.out.println("Amizade desfeita.");
    }

    private void exibirBiblioteca(List<BibliotecaDetalhada> itens) {
        System.out.println("\n--- Minha biblioteca ---");
        if (itens.isEmpty()) {
            System.out.println("Sua biblioteca está vazia.");
        }
        for (BibliotecaDetalhada item : itens) {
            System.out.printf("%3d | %-30s | %-20s | %8.2f h | %s%n",
                    item.id_jogo(), item.titulo(), item.desenvolvedora(), item.horas_jogadas(), sessao(item.ultima_sessao()));
        }
    }

    private void adicionarSaldo() {
        System.out.print("Valor a adicionar (R$): ");
        Conta conta = controller.adicionarSaldo(lerValor());
        System.out.println("Saldo atual: " + reais(conta.getSaldo()));
    }

    private void visualizarLoja() {
        FiltroLoja filtro = FiltroLoja.NENHUM;
        while (true) {
            System.out.println("\n--- Loja ---");
            if (!filtro.equals(FiltroLoja.NENHUM)) {
                System.out.println("Filtros: " + descrever(filtro));
            }
            List<JogoLoja> jogos = controller.loja(filtro);
            if (jogos.isEmpty()) {
                System.out.println("Nenhum jogo encontrado.");
            }
            for (JogoLoja jogo : jogos) {
                System.out.printf("%3d | %-25s | %-12s | %-20s | %-10s | %s%s%n",
                        jogo.id_jogo(), jogo.titulo(), jogo.desenvolvedora(),
                        jogo.generos() == null ? "-" : jogo.generos(), preco(jogo.preco()),
                        resumoAvaliacoes(jogo), jogo.possui() ? " | na sua biblioteca" : "");
            }
            System.out.println("\n1. Ver avaliações de um jogo");
            System.out.println("2. Ver jogos recomendados com base nos meus amigos");
            System.out.println("3. Filtrar por preço");
            System.out.println("4. Filtrar por gênero");
            System.out.println("5. Filtrar por desenvolvedora");
            System.out.println("6. Filtrar por avaliação");
            System.out.println("7. Limpar filtros");
            System.out.println("0. Voltar");
            System.out.print("Escolha uma opção: ");
            try {
                switch (lerInt()) {
                    case 1 -> exibirAvaliacoes();
                    case 2 -> {
                        controller.exibirRecomendacoes();
                        voltarParaLoja();
                    }
                    case 3 -> filtro = filtrarPorPreco(filtro);
                    case 4 -> filtro = filtrarPorGenero(filtro);
                    case 5 -> filtro = filtrarPorDesenvolvedora(filtro);
                    case 6 -> filtro = filtrarPorAvaliacao(filtro);
                    case 7 -> filtro = FiltroLoja.NENHUM;
                    case 0 -> {
                        return;
                    }
                    default -> System.out.println("Opção inválida!");
                }
            } catch (IllegalArgumentException e) {
                //continua na loja
                System.out.println(e.getMessage());
            }
        }
    }

    private FiltroLoja filtrarPorPreco(FiltroLoja filtro) {
        System.out.print("Preço mínimo em R$ (ENTER para não limitar): ");
        BigDecimal minimo = lerValorOpcional();
        System.out.print("Preço máximo em R$ (ENTER para não limitar): ");
        BigDecimal maximo = lerValorOpcional();
        return validado(filtro.comPreco(minimo, maximo));
    }

    private FiltroLoja filtrarPorGenero(FiltroLoja filtro) {
        for (Genero genero : controller.generos()) {
            System.out.printf("%3d | %s%n", genero.getIdGenero(), genero.getNomeg());
        }
        System.out.print("ID do gênero (0 para todos): ");
        int id_genero = lerInt();
        return filtro.comGenero(id_genero == 0 ? null : controller.genero(id_genero));
    }

    private FiltroLoja filtrarPorDesenvolvedora(FiltroLoja filtro) {
        for (Desenvolvedora desenvolvedora : controller.desenvolvedoras()) {
            System.out.printf("%3d | %s%n", desenvolvedora.getIdDesenvolvedora(), desenvolvedora.getNomed());
        }
        System.out.print("ID da desenvolvedora (0 para todas): ");
        int id_desenvolvedora = lerInt();
        return filtro.comDesenvolvedora(id_desenvolvedora == 0 ? null : controller.desenvolvedora(id_desenvolvedora));
    }

    private FiltroLoja filtrarPorAvaliacao(FiltroLoja filtro) {
        System.out.print("Nota média mínima, de 1 a 5 (ENTER para não limitar): ");
        return validado(filtro.comNotaMinima(lerValorOpcional()));
    }

    //lança exceção se o filtro for inválido, e aí o filtro anterior continua valendo
    private FiltroLoja validado(FiltroLoja filtro) {
        controller.loja(filtro);
        return filtro;
    }

    private String descrever(FiltroLoja filtro) {
        List<String> partes = new ArrayList<>();
        if (filtro.preco_minimo() != null) {
            partes.add("a partir de " + reais(filtro.preco_minimo()));
        }
        if (filtro.preco_maximo() != null) {
            partes.add("até " + reais(filtro.preco_maximo()));
        }
        if (filtro.genero() != null) {
            partes.add("gênero " + filtro.genero().getNomeg());
        }
        if (filtro.desenvolvedora() != null) {
            partes.add("desenvolvedora " + filtro.desenvolvedora().getNomed());
        }
        if (filtro.nota_minima() != null) {
            partes.add("nota mínima " + filtro.nota_minima().toPlainString().replace(".", ","));
        }
        return String.join(" | ", partes);
    }

    private void voltarParaLoja() {
        System.out.print("ENTER para voltar à loja...");
        scanner.nextLine();
    }

    private void exibirAvaliacoes() {
        System.out.print("ID do jogo (0 para voltar): ");
        int id_jogo = lerInt();
        if (id_jogo == 0) {
            return;
        }
        Jogo jogo = controller.jogo(id_jogo);
        List<AvaliacaoDetalhada> avaliacoes = controller.avaliacoes(id_jogo);
        System.out.println("\n--- Avaliações de " + jogo.getTitulo() + " ---");
        if (avaliacoes.isEmpty()) {
            System.out.println("Esse jogo ainda não foi avaliado.");
        }
        for (AvaliacaoDetalhada avaliacao : avaliacoes) {
            System.out.printf("%s | %-20s | nota %d | %s%n", avaliacao.data_avaliacao().format(DATA),
                    avaliacao.username(), avaliacao.nota(),
                    avaliacao.comentario() == null ? "(sem comentário)" : avaliacao.comentario());
        }
        voltarParaLoja();
    }

    private void comprarJogo() {
        List<Jogo> jogos = controller.jogosDisponiveis();
        System.out.println("\n--- Comprar jogo ---");
        if (jogos.isEmpty()) {
            System.out.println("Você já possui todos os jogos da loja.");
            return;
        }
        for (Jogo jogo : jogos) {
            System.out.printf("%3d | %-30s | %s%n", jogo.getIdJogo(), jogo.getTitulo(), preco(jogo.getPreco()));
        }
        System.out.println("Seu saldo: " + reais(controller.perfil().getSaldo()));
        System.out.print("ID do jogo (0 para voltar): ");
        int id_jogo = lerInt();
        if (id_jogo == 0) {
            return;
        }
        Jogo jogo = controller.comprar(id_jogo);
        System.out.println("'" + jogo.getTitulo() + "' foi adicionado à sua biblioteca! Saldo atual: "
                + reais(controller.perfil().getSaldo()));
    }

    private void avaliarJogo() {
        List<BibliotecaDetalhada> itens = controller.biblioteca();
        exibirBiblioteca(itens);
        if (itens.isEmpty()) {
            return;
        }
        System.out.print("ID do jogo (0 para voltar): ");
        int id_jogo = lerInt();
        if (id_jogo == 0) {
            return;
        }
        System.out.print("Nota (1 a 5): ");
        int nota = lerInt();
        System.out.print("Comentário (opcional, ENTER para pular): ");
        String comentario = scanner.nextLine();
        controller.avaliar(id_jogo, nota, comentario);
        System.out.println("Avaliação registrada!");
    }

    private int lerInt() {
        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Entrada inválida! Digite um número inteiro: ");
            }
        }
    }

    //ENTER retorna null
    private BigDecimal lerValorOpcional() {
        return lerValor(true);
    }

    private BigDecimal lerValor() {
        return lerValor(false);
    }

    private BigDecimal lerValor(boolean opcional) {
        while (true) {
            String linha = scanner.nextLine().trim();
            if (opcional && linha.isEmpty()) {
                return null;
            }
            try {
                return new BigDecimal(linha.replace(",", "."));
            } catch (NumberFormatException e) {
                System.out.print("Entrada inválida! Digite um valor numérico: ");
            }
        }
    }

    private String preco(BigDecimal valor) {
        return valor.signum() == 0 ? "Gratuito" : reais(valor);
    }

    private String resumoAvaliacoes(JogoLoja jogo) {
        if (jogo.nota_media() == null) {
            return "sem avaliações";
        }
        return String.format("nota %.1f (%d %s)", jogo.nota_media(), jogo.total_avaliacoes(),
                jogo.total_avaliacoes() == 1 ? "avaliação" : "avaliações");
    }

    private String reais(BigDecimal valor) {
        return String.format("R$ %.2f", valor);
    }

    private String sessao(LocalDate data) {
        return data == null ? "nunca jogado" : "última sessão em " + data.format(DATA);
    }
}
