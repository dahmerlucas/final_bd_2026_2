package model;

public class Carteira {
    private double saldo;

    //Construtor para criação de novo usuário
    public Carteira(){
        saldo = 0;
    }

    //Construtor geral
    public Carteira(double saldoInicial) {
        if (saldoInicial < 0) {
            throw new IllegalArgumentException("Saldo inicial não pode ser menor que 0");
        }
        saldo = saldoInicial;
    }

    public double getSaldo() {
        return saldo;
    }

    public void adicionarSaldo(double valor) {
        if (valor <= 0) {
            throw new IllegalArgumentException("Valor precisa ser maior que zero");
        }
        saldo += valor;
    }

    public void debitarSaldo(double valor) {
        if (valor <= 0) {
            throw new IllegalArgumentException("Valor precisa ser maior que zero");
        }
        if (valor > saldo) {
            throw new IllegalStateException("Saldo insuficiente para realizar a transação");
        }
        saldo -= valor;
    }
}
