package com.example.euterpediscos.Negocio;

import com.example.euterpediscos.Dados.PedidoRep;
import com.example.euterpediscos.Exceptions.EntidadeNaoEncontradaException;
import com.example.euterpediscos.Exceptions.EstoqueInsuficienteException;
import com.example.euterpediscos.Exceptions.PedidoInvalidoException;
import com.example.euterpediscos.Interfaces.InterfacePedido;
import com.example.euterpediscos.Negocio.Beans.Disco;
import com.example.euterpediscos.Negocio.Beans.Enums.Pagamento;
import com.example.euterpediscos.Negocio.Beans.Enums.StatusPedido;
import com.example.euterpediscos.Negocio.Beans.ItemPedido;
import com.example.euterpediscos.Negocio.Beans.Pedido;

public class CadastroPedido {
    private InterfacePedido pedidoRep;
    private CadastroDisco cadastroDisco;

    public CadastroPedido(CadastroDisco cadastroDisco) {
        this.pedidoRep = PedidoRep.getInstance();
        this.cadastroDisco = cadastroDisco;
    }

    public Pedido criarPedido(int idCliente, Pagamento pagamento) {
        int novoId = pedidoRep.getProximoId();
        Pedido pedido = new Pedido(novoId, idCliente, pagamento);
        pedidoRep.salvar(pedido);
        return pedido;
    }

    public void adicionarItem(int idPedido, int idDisco, int quantidade)
            throws EntidadeNaoEncontradaException, EstoqueInsuficienteException, PedidoInvalidoException {

        Pedido pedido = pedidoRep.buscarPorId(idPedido);

        if (pedido.getStatusPedido() != StatusPedido.PENDENTE) {
            throw new PedidoInvalidoException("Não é possível adicionar itens a um pedido " +
                    pedido.getStatusPedido().getDescricao());
        }

        // Verifica estoque
        if (!cadastroDisco.verificarEstoque(idDisco, quantidade)) {
            throw new EstoqueInsuficienteException("Estoque insuficiente");
        }

        Disco disco = cadastroDisco.consultarPorId(idDisco);
        ItemPedido item = new ItemPedido(disco, quantidade);
        pedido.adicionarItem(item);
        pedidoRep.atualizar(pedido);
    }

    public void removerItem(int idPedido, int indice)
            throws EntidadeNaoEncontradaException, PedidoInvalidoException {

        Pedido pedido = pedidoRep.buscarPorId(idPedido);

        if (pedido.getStatusPedido() != StatusPedido.PENDENTE) {
            throw new PedidoInvalidoException("Não é possível remover itens de um pedido " +
                    pedido.getStatusPedido().getDescricao());
        }

        pedido.removerItem(indice);
        pedidoRep.atualizar(pedido);
    }

    public void finalizarPedido(int idPedido)
            throws EntidadeNaoEncontradaException, PedidoInvalidoException, EstoqueInsuficienteException {

        Pedido pedido = pedidoRep.buscarPorId(idPedido);

        if (pedido.getStatusPedido() != StatusPedido.PENDENTE) {
            throw new PedidoInvalidoException("Pedido já foi " + pedido.getStatusPedido().getDescricao());
        }

        if (pedido.getQtdItem() == 0) {
            throw new PedidoInvalidoException("Não é possível finalizar um pedido sem itens");
        }

        // Baixa o estoque para todos os itens
        ItemPedido[] itens = pedido.getItens();
        for (ItemPedido item : itens) {
            cadastroDisco.baixarEstoque(item.getDisco().getId(), item.getQuantidade());
        }

        pedido.setStatusPedido(StatusPedido.PAGO);
        pedidoRep.atualizar(pedido);
    }

    public void cancelarPedido(int idPedido) throws EntidadeNaoEncontradaException, PedidoInvalidoException {
        Pedido pedido = pedidoRep.buscarPorId(idPedido);

        if (pedido.getStatusPedido() != StatusPedido.PENDENTE) {
            throw new PedidoInvalidoException("Não é possível cancelar um pedido " +
                    pedido.getStatusPedido().getDescricao());
        }

        pedido.setStatusPedido(StatusPedido.CANCELADO);
        pedidoRep.atualizar(pedido);
    }

    public Pedido consultarPedido(int idPedido) throws EntidadeNaoEncontradaException {
        return pedidoRep.buscarPorId(idPedido);
    }

    public Pedido[] listarPedidosPorCliente(int idCliente) {
        return pedidoRep.buscarPorCliente(idCliente);
    }

    public Pedido[] listarPedidosPorStatus(StatusPedido status) {
        return pedidoRep.buscarPorStatus(status);
    }

    public Pedido[] listarTodosPedidos() {
        return pedidoRep.buscarTodos();
    }
}
