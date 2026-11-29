// GUI do sistema em CLI. Executa no próprio terminal, sem abrir janela própria.
// Baseado no sistema Biblioteca apresentado como exemplo.
// WIP. Para implementar mais funcionalidades, é necessário o desenvolvimento mais avançado do backend.
package view;

import java.util.Scanner;

import controller.ControleAutenticador;
import dao.ConnectionFactory;
import dao.UsuarioDAOImpl;
import service.UsuarioService;

//import controller.RUController;
public class ViewCLI {

    //private ControleNota controllerNota;
    //private RUController controllerRU;
    private Scanner scanner;
    private ControleAutenticador controleAutenticador;

    public ViewCLI() {
        //this.controllerNota = new ControleNota();
        //this.controllerRU = new RUController();
        this.scanner = new Scanner(System.in);
        this.controleAutenticador = new ControleAutenticador(new UsuarioService(new UsuarioDAOImpl(ConnectionFactory.getConnection())));
    }

    //função que lê um inteiro e trata exceção de tipo errado.
    //retorna -1 caso usuário digite algo que não um inteiro.
    public int lerInt() {
        int buffer;
        try {
            buffer = scanner.nextInt();
            scanner.nextLine();
        } catch (Exception e) {
            System.out.println("Entrada Inválida! Digite um número.");
            scanner.nextLine();
            buffer = -1;
        }
        return buffer;
    }

    public void iniciar() {
        int opcao;
        do {

            System.out.println("\n=== Portal de Serviços ===");
            System.out.println("1. Acesso como Aluno");
            System.out.println("2. Acesso como Professor");
            System.out.println("0. Sair");
            System.out.print("Escolha uma opção: ");

            opcao = lerInt();

            switch (opcao) {
                case 1:
                    //autenticação de login (ainda não implementada)
                    tratamentoAluno();
                    break;
                case 2:
                    //autenticação de login (ainda não implementada)
                    tratamentoProfessor();
                    break;
                case 0:
                    System.out.println("Encerrando o sistema...");
                    break;
                default:
                    System.out.println("Opção inválida!");
                    break;
            }
        } while (opcao != 0);

        scanner.close();

    }

    //trata das opções do menu aluno.
    public void tratamentoAluno() {
        int opcao_aluno;

        do {
            exibirMenuAluno();
            opcao_aluno = lerInt();

            switch (opcao_aluno) {
                //case 1: consultar saldo
                //case 2: acessar ru
                //case 3: depositar saldo
                //case 4: comprar tiquetes
                //case 5: inscrever-se em turma
                //case 6: visualizar minhas turmas
                case 0:
                    System.out.println("Voltando ao menu principal...");
                    break;
                default:
                    System.out.println("Opção inválida!");
                    break;
            }

        } while (opcao_aluno != 0);

    }

    //exibe o menu do aluno.
    public void exibirMenuAluno() {
        System.out.println("\n=== Menu do Aluno ===");
        System.out.println("1. Consultar saldo"); //acho que seria interessante fazer "ver perfil", onde mostra todas as infos do aluno
        System.out.println("2. Acessar RU"); //trocar para "consumir tiquete"?
        System.out.println("3. Depositar saldo");
        System.out.println("4. Comprar Tiquetes"); //poder em grandes qtds?
        System.out.println("5. Inscrever-se em disciplina");
        System.out.println("6. Visualizar minhas turmas");
        System.out.println("7. Visualizar boletins");
        System.out.println("0. Voltar");
        System.out.print("Escolha uma opção: ");
    }

    public void tratamentoProfessor() {
        int opcao_professor;

        do {
            exibirMenuProfessor();
            opcao_professor = lerInt();

            switch (opcao_professor) {
                //case 1: Lançamento de notas
                //case 2: Fechar média de aluno
                //case 3: Consultar matrícula de aluno
                //case 4: Fechamento de turma
                //case 5: Matricular aluno
                case 0:
                    System.out.println("Voltando ao menu principal...");
                    break;
                default:
                    System.out.println("Opção inválida!");
            }

        } while (opcao_professor != 0);
    }

    public void exibirMenuProfessor() {
        System.out.println("\n=== Menu do Professor ===");
        System.out.println("1. Lançamento de nota");
        System.out.println("2. Fechar Média de aluno");
        System.out.println("3. Consultar situação de matrícula do aluno");
        System.out.println("4. Fechar turma");
        System.out.println("5. Matricular aluno");
        System.out.println("0. Voltar");
        System.out.println("Escolha uma opção:");
    }

    public static void main(String[] args) {
        ViewCLI app = new ViewCLI();
        app.iniciar();
    }

}
