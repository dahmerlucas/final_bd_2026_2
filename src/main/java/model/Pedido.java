package model;

import java.time.LocalDate;

// tabela pedido
public class Pedido {
    private int id_pedido;
    private int id_conta;
    private LocalDate data_pedido;

    public Pedido() {
    }

    // sem id: para inserções, em que o banco gera a chave
    public Pedido(int id_conta, LocalDate data_pedido) {
        this.id_conta = id_conta;
        this.data_pedido = data_pedido;
    }

    public Pedido(int id_pedido, int id_conta, LocalDate data_pedido) {
        this.id_pedido = id_pedido;
        this.id_conta = id_conta;
        this.data_pedido = data_pedido;
    }

    public int getIdPedido() {
        return id_pedido;
    }

    public void setIdPedido(int id_pedido) {
        this.id_pedido = id_pedido;
    }

    public int getIdConta() {
        return id_conta;
    }

    public void setIdConta(int id_conta) {
        this.id_conta = id_conta;
    }

    public LocalDate getDataPedido() {
        return data_pedido;
    }

    public void setDataPedido(LocalDate data_pedido) {
        this.data_pedido = data_pedido;
    }
}
