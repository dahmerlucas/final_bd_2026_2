package app;

import dao.ConnectionFactory;
import view.ViewCLI;

public class Main {

    public static void main(String[] args) {
        ConnectionFactory.criarTabelas();
        ConnectionFactory.popularDadosTesteSeVazio();

        ViewCLI app = new ViewCLI();
        app.iniciar();
    }
}