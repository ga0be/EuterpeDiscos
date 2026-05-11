package com.example.euterpediscos.Interfaces;

import com.example.euterpediscos.Exceptions.EntidadeNaoEncontradaException;
import com.example.euterpediscos.Negocio.Beans.Enums.StatusPedido;
import com.example.euterpediscos.Negocio.Beans.Pedido;

public interface InterfacePedido {

    void salvar(Pedido pedido);
    Pedido buscarPorId(int id) throws EntidadeNaoEncontradaException;
    Pedido[] buscarPorCliente(int idCliente);
    Pedido[] buscarPorStatus(StatusPedido status);
    Pedido[] buscarTodos();
    void atualizar(Pedido pedido) throws EntidadeNaoEncontradaException;
    int getProximoId();
}
