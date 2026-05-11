package com.example.euterpediscos.Negocio.Beans;

public class ItemPedido {
    private Disco disco;
    private int quantidade;

    public ItemPedido(Disco disco, int quantidade) {
        this.disco = disco;
        this.quantidade = quantidade;
    }

    public Disco getDisco() {
        return disco;
    }

    public void setDisco(Disco disco) {
        this.disco = disco;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    public double getSubtotal() {
        return this.disco.getPrecoVenda() * quantidade;
    }

    @Override
    public String toString() {
        return "ItemPedido{" +
                "disco=" + disco.getNome() +
                ", quantidade=" + quantidade +
                ", subtotal=" + getSubtotal() +
                '}';
    }
}
