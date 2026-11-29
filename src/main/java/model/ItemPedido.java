package model;

import java.math.BigDecimal;

// tabela item_pedido
public class ItemPedido {
    private int id_pedido;
    private int id_jogo;
    private BigDecimal preco_pago;

    public ItemPedido() {
    }

    public ItemPedido(int id_pedido, int id_jogo, BigDecimal preco_pago) {
        this.id_pedido = id_pedido;
        this.id_jogo = id_jogo;
        this.preco_pago = preco_pago;
    }

    public int getIdPedido() {
        return id_pedido;
    }

    public void setIdPedido(int id_pedido) {
        this.id_pedido = id_pedido;
    }

    public int getIdJogo() {
        return id_jogo;
    }

    public void setIdJogo(int id_jogo) {
        this.id_jogo = id_jogo;
    }

    public BigDecimal getPrecoPago() {
        return preco_pago;
    }

    public void setPrecoPago(BigDecimal preco_pago) {
        this.preco_pago = preco_pago;
    }
}
