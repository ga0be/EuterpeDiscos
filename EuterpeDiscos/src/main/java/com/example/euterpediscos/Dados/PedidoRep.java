package com.example.euterpediscos.Dados;

import com.example.euterpediscos.Exceptions.EntidadeNaoEncontradaException;
import com.example.euterpediscos.Exceptions.RepositoryException;
import com.example.euterpediscos.Interfaces.InterfacePedido;
import com.example.euterpediscos.Negocio.Beans.Enums.StatusPedido;
import com.example.euterpediscos.Negocio.Beans.Pedido;

public class PedidoRep implements InterfacePedido {

    private static PedidoRep instance;
    private Pedido[] pedidos;
    private int tamanho;
    private static final int CAPACIDADE = 500;

    private PedidoRep() {
        this.pedidos = new Pedido[CAPACIDADE];
        this.tamanho = 0;
    }

    public static PedidoRep getInstance() {
        if (instance == null) {
            instance = new PedidoRep();
        }
        return instance;
    }

    @Override
    public void salvar(Pedido pedido) {
        if (tamanho < CAPACIDADE) {
            pedidos[tamanho] = pedido;
            tamanho++;
        } else {
            throw new RepositoryException("Limite do repositório de pedidos atingido!");
        }
    }

    @Override
    public Pedido buscarPorId(int id) throws EntidadeNaoEncontradaException {
        for (int i = 0; i < tamanho; i++) {
            if (pedidos[i].getIdPedido() == id) {
                return pedidos[i];
            }
        }
        throw new EntidadeNaoEncontradaException("Pedido com ID " + id + " não encontrado");
    }

    @Override
    public Pedido[] buscarPorCliente(int idCliente) {
        int count = 0;
        for (int i = 0; i < tamanho; i++) {
            if (pedidos[i].getIdCliente() == idCliente) {
                count++;
            }
        }

        Pedido[] resultado = new Pedido[count];
        int index = 0;
        for (int i = 0; i < tamanho; i++) {
            if (pedidos[i].getIdCliente() == idCliente) {
                resultado[index++] = pedidos[i];
            }
        }
        return resultado;
    }

    @Override
    public Pedido[] buscarPorStatus(StatusPedido status) {
        int count = 0;
        for (int i = 0; i < tamanho; i++) {
            if (pedidos[i].getStatusPedido() == status) {
                count++;
            }
        }

        Pedido[] resultado = new Pedido[count];
        int index = 0;
        for (int i = 0; i < tamanho; i++) {
            if (pedidos[i].getStatusPedido() == status) {
                resultado[index++] = pedidos[i];
            }
        }
        return resultado;
    }

    @Override
    public Pedido[] buscarTodos() {
        Pedido[] resultado = new Pedido[tamanho];
        for (int i = 0; i < tamanho; i++) {
            resultado[i] = pedidos[i];
        }
        return resultado;
    }

    @Override
    public void atualizar(Pedido pedidoAtualizado) throws EntidadeNaoEncontradaException {
        for (int i = 0; i < tamanho; i++) {
            if (pedidos[i].getIdPedido() == pedidoAtualizado.getIdPedido()) {
                pedidos[i] = pedidoAtualizado;
                return;
            }
        }
        throw new EntidadeNaoEncontradaException("Pedido não encontrado para atualização");
    }

    @Override
    public int getProximoId() {
        int maxId = 0;
        for (int i = 0; i < tamanho; i++) {
            if (pedidos[i].getIdPedido() > maxId) {
                maxId = pedidos[i].getIdPedido();
            }
        }
        return maxId + 1;
    }
}
