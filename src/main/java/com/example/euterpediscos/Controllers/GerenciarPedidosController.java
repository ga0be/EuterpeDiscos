package com.example.euterpediscos.Controllers;

import com.example.euterpediscos.Exceptions.AcessoNegadoException;
import com.example.euterpediscos.Exceptions.EntidadeNaoEncontradaException;
import com.example.euterpediscos.Exceptions.PedidoInvalidoException;
import com.example.euterpediscos.Negocio.Beans.Pedido ;
import com.example.euterpediscos.Negocio.Beans.Enums.StatusPedido ;
import com.example.euterpediscos.Negocio.Fachada ;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

public class GerenciarPedidosController {

    @FXML
    private ComboBox<String> filtroStatus;

    @FXML
    private ListView<String> pedidosList;

    @FXML
    private Label mensagemStatus;

    private Fachada fachada = Fachada.getInstance();

    private Pedido[] pedidosAtuais;
    private Pedido pedidoSelecionado;

    public void atualizarDados() {
        carregarPedidos();
        filtroStatus.setValue("Todos");
    }

    @FXML
    public void initialize() {
        // Preencher filtro de status
        filtroStatus.getItems().add("Todos");
        for (StatusPedido s : StatusPedido.values()) {
            filtroStatus.getItems().add(s.getDescricao());
        }
        filtroStatus.setValue("Todos");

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
            pedidosAtuais = fachada.listarTodosPedidos();
            atualizarLista();
        } catch (AcessoNegadoException e) {
            mensagemStatus.setText("Acesso negado: " + e.getMessage());
        } catch (Exception e) {
            mensagemStatus.setText("Erro ao carregar pedidos: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void atualizarLista() {
        ObservableList<String> itens = FXCollections.observableArrayList();

        for (Pedido p : pedidosAtuais) {
            itens.add("Pedido #" + p.getIdPedido() +
                    " | Cliente: " + p.getIdCliente() +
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
    private void handleFiltrar() {
        SceneManager sceneManager = SceneManager.getInstance();
        String statusSelecionado = filtroStatus.getValue();

        if (statusSelecionado == null || statusSelecionado.equals("Todos")) {
            carregarPedidos();
            return;
        }

        try {

            StatusPedido status = null;
            for (StatusPedido s : StatusPedido.values()) {
                if (s.getDescricao().equals(statusSelecionado)) {
                    status = s;
                    break;
                }
            }

            if (status != null) {
                pedidosAtuais = fachada.listarPedidosPorStatus(status);
                atualizarLista();
                mensagemStatus.setText("Filtro aplicado: " + statusSelecionado);
            }

        } catch (AcessoNegadoException e) {
            mensagemStatus.setText("Acesso negado: " + e.getMessage());
        } catch (Exception e) {
            mensagemStatus.setText("Erro ao filtrar: " + e.getMessage());
        }
    }

    @FXML
    private void handleLimparFiltros() {

        filtroStatus.setValue("Todos");
        carregarPedidos();
        mensagemStatus.setText("Filtros removidos!");
    }

    @FXML
    private void handleAtualizar() {
        carregarPedidos();
        mensagemStatus.setText("Lista atualizada!");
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
    private void handleCancelar() {
        if (pedidoSelecionado == null) {
            mensagemStatus.setText("Selecione um pedido para cancelar!");
            return;
        }

        if (pedidoSelecionado.getStatusPedido() != StatusPedido.PENDENTE) {
            mensagemStatus.setText("Apenas pedidos pendentes podem ser cancelados!");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar Cancelamento");
        alert.setHeaderText("Cancelar pedido #" + pedidoSelecionado.getIdPedido());
        alert.setContentText("Tem certeza que deseja cancelar este pedido?\n\n" +
                "Cliente: " + pedidoSelecionado.getIdCliente() + "\n" +
                "Valor: R$ " + String.format("%.2f", pedidoSelecionado.getPrecoTotal()));

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    fachada.cancelarPedido(pedidoSelecionado.getIdPedido());
                    mensagemStatus.setText("Pedido #" + pedidoSelecionado.getIdPedido() + " cancelado com sucesso!");
                    carregarPedidos();
                } catch (EntidadeNaoEncontradaException e) {
                    mensagemStatus.setText("Erro: Pedido não encontrado!");
                } catch (PedidoInvalidoException e) {
                    mensagemStatus.setText("Erro: " + e.getMessage());
                } catch (AcessoNegadoException e) {
                    mensagemStatus.setText("Acesso negado: " + e.getMessage());
                } catch (Exception e) {
                    mensagemStatus.setText("Erro ao cancelar pedido: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        });
    }

    @FXML
    private void handleVoltar() {
        SceneManager sceneManager = SceneManager.getInstance();
        sceneManager.trocarParaFuncionarioDashboard();
    }
}
