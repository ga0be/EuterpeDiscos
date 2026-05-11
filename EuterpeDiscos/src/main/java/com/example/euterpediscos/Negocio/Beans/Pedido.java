package com.example.euterpediscos.Negocio.Beans;

import com.example.euterpediscos.Negocio.Beans.Enums.Pagamento;
import com.example.euterpediscos.Negocio.Beans.Enums.StatusPedido;

import java.time.LocalDateTime;
import java.util.List;

public class Pedido {
    private int idPedido;
    private LocalDateTime data;
    private int idCliente;
    private ItemPedido[] itens;
    private int qtdItem;
    private Pagamento pagamento;
    private StatusPedido statusPedido;
    private static final int MAX_ITENS = 100;

    public Pedido(int idPedido, int idCliente, Pagamento pagamento) {
        this.idPedido = idPedido;
        this.data = LocalDateTime.now();
        this.idCliente = idCliente;
        this.pagamento = pagamento;
        this.statusPedido = StatusPedido.PENDENTE;
        this.itens = new ItemPedido[MAX_ITENS];
        this.qtdItem = 0;
    }

    // Getters
    public int getIdPedido() {
        return idPedido;
    }

    public void setIdPedido(int idPedido) {
        this.idPedido = idPedido;
    }

    public LocalDateTime getData() {
        return data;
    }

    public void setData(LocalDateTime data) {
        this.data = data;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public Pagamento getPagamento() {
        return pagamento;
    }

    public void setPagamento(Pagamento pagamento) {
        this.pagamento = pagamento;
    }

    public StatusPedido getStatusPedido() {
        return statusPedido;
    }

    public void setStatusPedido(StatusPedido statusPedido) {
        this.statusPedido = statusPedido;
    }

    public int getQtdItem() {
        return qtdItem;
    }

    public ItemPedido[] getItens() {
        ItemPedido[] resultado = new ItemPedido[qtdItem];
        for (int i = 0; i < qtdItem; i++) {
            resultado[i] = itens[i];
        }
        return resultado;
    }

    // Métodos de gerenciamento de itens
    public void adicionarItem(ItemPedido item) {
        if (qtdItem < MAX_ITENS) {
            itens[qtdItem] = item;
            qtdItem++;
        } else {
            throw new IllegalStateException("Pedido atingiu o limite máximo de " + MAX_ITENS + " itens");
        }
    }

    public void removerItem(int indice) {
        if (indice < 0 || indice >= qtdItem) {
            throw new IndexOutOfBoundsException("Índice inválido");
        }

        // Shift dos elementos
        for (int i = indice; i < qtdItem - 1; i++) {
            itens[i] = itens[i + 1];
        }
        itens[qtdItem - 1] = null;
        qtdItem--;
    }

    public double getPrecoTotal() {
        double soma = 0;
        for (int i = 0; i < qtdItem; i++) {
            soma += itens[i].getSubtotal();
        }
        return soma;
    }

    public int getTotalDiscos() {
        int total = 0;
        for (int i = 0; i < qtdItem; i++) {
            total += itens[i].getQuantidade();
        }
        return total;
    }

    @Override
    public String toString() {
        return "Pedido{" +
                "idPedido=" + idPedido +
                ", data=" + data +
                ", idCliente=" + idCliente +
                ", qtdItem=" + qtdItem +
                ", pagamento=" + pagamento.getDescricao() +
                ", statusPedido=" + statusPedido.getDescricao() +
                ", precoTotal=" + getPrecoTotal() +
                '}';
    }
}
