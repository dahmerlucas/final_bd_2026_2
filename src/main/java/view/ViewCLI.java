package view;

import dao.ConnectionFactory;
import dao.SteamDAO;
import java.util.Scanner;

public class ViewCLI {

    private final Scanner scanner;
    private final SteamDAO dao;

    //o scanner é compartilhado com o Main, por isso não é fechado aqui
    public ViewCLI(Scanner scanner) {
        this.scanner = scanner;
        this.dao = new SteamDAO();
    }

    public int lerInt() {
        while (true) {
            String linha = scanner.nextLine().trim();
            try {
                return Integer.parseInt(linha);
            } catch (NumberFormatException e) {
                System.out.print("Entrada inválida! Digite um número inteiro: ");
            }
        }
    }

    public double lerDouble() {
        while (true) {
            String linha = scanner.nextLine().trim().replace(",", ".");
            try {
                return Double.parseDouble(linha);
            } catch (NumberFormatException e) {
                System.out.print("Entrada inválida! Digite um valor numérico: ");
            }
        }
    }

    public void iniciar() {
        int escolha;
        do {
            System.out.println("\n=== Sistema Steam - FBD 2026/2 ===");
            System.out.println("1. Ver tudo do app (Modo Completo / Técnico)");
            System.out.println("2. Entrar como um usuário");
            System.out.println("0. Voltar");
            System.out.print("Escolha uma opção: ");

            escolha = lerInt();

            switch (escolha) {
                case 1 -> tratamentoMenuCompleto();
                case 2 -> tratamentoModoUsuario();
                case 0 -> System.out.println("Saindo do modo administrador...");
                default -> System.out.println("Opção inválida!");
            }
        } while (escolha != 0);
    }

    private void tratamentoMenuCompleto() {
        int opcao;
        do {
            exibirMenuPrincipal();
            opcao = lerInt();

            switch (opcao) {
                case 1 -> tratamentoConsultasSemParametro();
                case 2 -> tratamentoConsultasComParametro();
                case 3 -> tratamentoOperacoesEIntegridade();
                case 0 -> System.out.println("Voltando ao início...");
                default -> System.out.println("Opção inválida!");
            }
        } while (opcao != 0);
    }

    private void tratamentoModoUsuario() {
        dao.listarContas();
        System.out.print("Digite o ID da conta para entrar (0 para voltar): ");
        int idConta = lerInt();
        if (idConta == 0) {
            return;
        }

        System.out.print("Digite o username da conta (ex: ana, bruno, carla): ");
        String username = scanner.nextLine().trim();

        int opcao;
        do {
            exibirMenuUsuario(username, idConta);
            opcao = lerInt();

            switch (opcao) {
                case 1 -> dao.verPerfil(idConta);
                case 2 -> dao.listarAmigos(idConta);
                case 3 -> dao.buscarRecomendacoesPorUsuario(username);
                case 4 -> dao.buscarHistoricoAtividadesUsuario(username);
                case 6 -> {
                    dao.listarJogosComEstrelas();
                    System.out.print("Digite o ID do jogo que deseja comprar: ");
                    int idJogo = lerInt();
                    dao.comprarJogo(idConta, idJogo);
                }
                case 7 -> dao.listarJogosComEstrelas();
                case 8 -> {
                    dao.listarJogosComEstrelas();
                    System.out.print("Digite o ID do jogo que deseja avaliar: ");
                    int idJogo = lerInt();
                    System.out.print("Digite a nota (1 a 5): ");
                    int nota = lerInt();
                    System.out.print("Comentário (opcional, ENTER para pular): ");
                    String comentario = scanner.nextLine();
                    dao.avaliarJogo(idConta, idJogo, nota, comentario);
                }
                case 0 -> System.out.println("Saindo da conta '" + username + "'...");
                default -> System.out.println("Opção inválida!");
            }
        } while (opcao != 0);
    }

    private void exibirMenuUsuario(String username, int idConta) {
        System.out.println("\n=== Modo Usuário: " + username + " (ID: " + idConta + ") ===");
        System.out.println("1 - Ver Perfil (ID, saldo e biblioteca)");
        System.out.println("2 - Lista de amigos");
        System.out.println("3 - Recomendações de amigos");
        System.out.println("4 - Histórico de Atividade");
        System.out.println("6 - Comprar jogo");
        System.out.println("7 - Lista de Jogo (estrelas 1-5)");
        System.out.println("8 - Avaliar Jogo");
        System.out.println("0 - Sair da Conta");
        System.out.print("Escolha uma opção: ");
    }

    private void exibirMenuPrincipal() {
        System.out.println("\n=== Menu Completo - Sistema Steam ===");
        System.out.println("1. Consultas sem parâmetro (Parte II - Statement)");
        System.out.println("2. Consultas com parâmetro (Parte III - PreparedStatement)");
        System.out.println("3. Operações na base e testes de integridade");
        System.out.println("0. Voltar");
        System.out.print("Escolha uma opção: ");
    }

    private void tratamentoConsultasSemParametro() {
        int opcao;
        do {
            exibirMenuConsultasSemParametro();
            opcao = lerInt();

            if (opcao >= 1 && opcao <= 10) {
                dao.executarConsultaSemParametro(opcao);
            } else if (opcao == 11) {
                for (int i = 1; i <= 10; i++) {
                    dao.executarConsultaSemParametro(i);
                }
            } else if (opcao == 0) {
                System.out.println("Voltando ao menu completo...");
            } else {
                System.out.println("Opção inválida!");
            }
        } while (opcao != 0);
    }

    private void exibirMenuConsultasSemParametro() {
        System.out.println("\n=== Consultas Sem Parâmetro (Parte II) ===");
        System.out.println("1. Popularidade de cada gênero (VISÃO + GROUP BY + LEFT JOIN)");
        System.out.println("2. Desenvolvedoras bem avaliadas (HAVING)");
        System.out.println("3. Faturamento da loja por país");
        System.out.println("4. Recomendações de jogos para 'ana', com base na lista de amigos (VISÃO + anti-join)");
        System.out.println("5. Jogadores dedicados (Subconsulta correlacionada)");
        System.out.println("6. Jogo mais caro de cada gênero (Subconsulta com MAX)");
        System.out.println("7. Colecionadores - todos os jogos de uma dev (EXCEPT)");
        System.out.println("8. Amigos com jogos em comum (GROUP_CONCAT)");
        System.out.println("9. Avaliações pouco confiáveis (< 20h jogadas)");
        System.out.println("10. Histórico de atividades da conta 'bruno' (UNION ALL)");
        System.out.println("11. Executar TODAS as 10 consultas em sequência");
        System.out.println("0. Voltar");
        System.out.print("Escolha uma consulta: ");
    }

    private void tratamentoConsultasComParametro() {
        int opcao;
        do {
            exibirMenuConsultasComParametro();
            opcao = lerInt();

            switch (opcao) {
                case 1 -> {
                    System.out.print("Digite o username (ex: ana, bruno, carla, diego, eva): ");
                    String user = scanner.nextLine();
                    dao.buscarRecomendacoesPorUsuario(user);
                }
                case 2 -> {
                    System.out.print("Digite o gênero (ex: Ação, RPG, FPS, Indie, Corrida): ");
                    String genero = scanner.nextLine();
                    System.out.print("Digite o preço máximo (R$): ");
                    double precoMax = lerDouble();
                    dao.buscarJogosPorGeneroEPrecoMaximo(genero, precoMax);
                }
                case 3 -> {
                    System.out.print("Digite o username (ex: ana, bruno, carla): ");
                    String user = scanner.nextLine();
                    dao.buscarHistoricoAtividadesUsuario(user);
                }
                case 4 -> {
                    System.out.print("Digite o username (ex: ana, bruno, carla): ");
                    String user = scanner.nextLine();
                    System.out.print("Digite o mínimo de horas jogadas: ");
                    double horasMin = lerDouble();
                    dao.buscarBibliotecaUsuarioComMinimoHoras(user, horasMin);
                }
                case 0 -> System.out.println("Voltando ao menu completo...");
                default -> System.out.println("Opção inválida!");
            }
        } while (opcao != 0);
    }

    private void exibirMenuConsultasComParametro() {
        System.out.println("\n=== Consultas Com Parâmetro (PreparedStatement) ===");
        System.out.println("1. Buscar recomendações de jogos por username, com base na lista de amigos");
        System.out.println("2. Filtrar jogos da loja por gênero e preço máximo");
        System.out.println("3. Buscar histórico de atividades por username");
        System.out.println("4. Consultar biblioteca por username e mínimo de horas jogadas");
        System.out.println("0. Voltar");
        System.out.print("Escolha uma consulta: ");
    }

    private void tratamentoOperacoesEIntegridade() {
        int opcao;
        do {
            exibirMenuOperacoes();
            opcao = lerInt();

            switch (opcao) {
                case 1 -> dao.listarContas();
                case 2 -> dao.listarJogos();
                case 3 -> {
                    System.out.print("ID da conta: ");
                    int idConta = lerInt();
                    System.out.print("Valor a depositar (R$): ");
                    double valor = lerDouble();
                    dao.adicionarSaldo(idConta, valor);
                }
                case 4 -> {
                    System.out.print("ID da conta compradora: ");
                    int idConta = lerInt();
                    System.out.print("ID do jogo desejado: ");
                    int idJogo = lerInt();
                    dao.comprarJogo(idConta, idJogo);
                }
                case 5 -> {
                    System.out.print("ID da conta avaliadora: ");
                    int idConta = lerInt();
                    System.out.print("ID do jogo avaliado: ");
                    int idJogo = lerInt();
                    System.out.print("Nota (1 a 5): ");
                    int nota = lerInt();
                    System.out.print("Comentário (opcional, ENTER para pular): ");
                    String comentario = scanner.nextLine();
                    dao.avaliarJogo(idConta, idJogo, nota, comentario);
                }
                case 6 -> {
                    System.out.print("ID da conta a excluir: ");
                    int idConta = lerInt();
                    dao.excluirConta(idConta);
                }
                case 7 -> {
                    ConnectionFactory.resetarBanco();
                    System.out.println("Banco de dados resetado com sucesso para os dados iniciais!");
                }
                case 0 -> System.out.println("Voltando ao menu completo...");
                default -> System.out.println("Opção inválida!");
            }
        } while (opcao != 0);
    }

    private void exibirMenuOperacoes() {
        System.out.println("\n=== Operações na Base e Testes de Integridade ===");
        System.out.println("1. Listar contas cadastradas");
        System.out.println("2. Listar catálogo de jogos");
        System.out.println("3. Adicionar saldo em uma conta");
        System.out.println("4. Comprar jogo (Transação atômica: saldo + pedido + biblioteca)");
        System.out.println("5. Avaliar jogo (Testa FK composta com biblioteca)");
        System.out.println("6. Excluir conta (Testa ON DELETE CASCADE)");
        System.out.println("7. Resetar banco de dados para os dados iniciais");
        System.out.println("0. Voltar");
        System.out.print("Escolha uma operação: ");
    }
}