package com.example.euterpediscos.Controllers;

import com.example.euterpediscos.Exceptions.AcessoNegadoException;
import com.example.euterpediscos.Negocio.Beans.Pedido;
import com.example.euterpediscos.Negocio.Fachada;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

public class MeusPedidosController {

    @FXML
    private ListView<String> pedidosList;

    @FXML
    private Label mensagemStatus;

    private Fachada fachada = Fachada.getInstance();

    private Pedido[] pedidosAtuais;
    private Pedido pedidoSelecionado;

    public void atualizarDados() {
        carregarPedidos();
    }

    @FXML
    public void initialize() {
        carregarPedidos();

        pedidosList.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected != null && !selected.equals("Nenhum pedido encontrado.")) {
                int index = pedidosList.getSelectionModel().getSelectedIndex();
                if (index >= 0 && index < pedidosAtuais.length) {
                    pedidoSelecionado = pedidosAtuais[index];
                }
            }
        });
    }

    private void carregarPedidos() {
        try {
            pedidosAtuais = fachada.listarMeusPedidos();
            atualizarLista();
        } catch (Exception e) {
            mensagemStatus.setText("Erro ao carregar pedidos: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void atualizarLista() {
        ObservableList<String> itens = FXCollections.observableArrayList();

        for (Pedido p : pedidosAtuais) {
            itens.add("Pedido #" + p.getIdPedido() +
                    " | Data: " + p.getData().toLocalDate() +
                    " | R$ " + String.format("%.2f", p.getPrecoTotal()) +
                    " | " + p.getStatusPedido().getDescricao() +
                    " | Itens: " + p.getQtdItem());
        }

        if (itens.isEmpty()) {
            itens.add("Nenhum pedido encontrado.");
        }

        pedidosList.setItems(itens);
    }

    @FXML
    private void handleVerDetalhes() {
        SceneManager sceneManager = SceneManager.getInstance();
        if (pedidoSelecionado == null) {
            mensagemStatus.setText("Selecione um pedido para ver os detalhes!");
            return;
        }

        sceneManager.trocarParaDetalhesPedido(pedidoSelecionado.getIdPedido());
    }

    @FXML
    private void handleVoltar() throws AcessoNegadoException {
        SceneManager sceneManager = SceneManager.getInstance();
        try {
            sceneManager.trocarParaClienteDashboard();
        } catch (AcessoNegadoException e) {
            mensagemStatus.setText("Acesso negado: " + e.getMessage());
        }
    }
}
