package com.example.euterpediscos.Controllers;

import com.example.euterpediscos.Negocio.Beans.Pedido ;
import com.example.euterpediscos.Negocio.Beans.Enums.StatusPedido ;
import com.example.euterpediscos.Negocio.Beans.Usuario;
import com.example.euterpediscos.Negocio.Fachada ;
import com.example.euterpediscos.Exceptions.AcessoNegadoException ;
import com.example.euterpediscos.Exceptions.EntidadeNaoEncontradaException;
import com.example.euterpediscos.Exceptions.PedidoInvalidoException ;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.text.Text;

public class PedidosClienteController {

    @FXML
    private Text tituloCliente;

    @FXML
    private ListView<String> pedidosList;

    @FXML
    private Label mensagemStatus;

    private Fachada fachada = Fachada.getInstance();

    private int idCliente;
    private Pedido[] pedidosAtuais;
    private Pedido pedidoSelecionado;
    private String nomeCliente = "";

    public void carregarPedidos(int idCliente)  {
        this.idCliente = idCliente;

        // Buscar nome do cliente
        try {
            Usuario cliente = fachada.consultarUsuarioPorId(idCliente);
            nomeCliente = cliente.getNome();
            tituloCliente.setText("Pedidos de " + nomeCliente);
        } catch (EntidadeNaoEncontradaException e) {
            tituloCliente.setText("Pedidos do Cliente #" + idCliente);
            nomeCliente = "Cliente #" + idCliente;
        }  catch (Exception e) {
            tituloCliente.setText("Pedidos do Cliente #" + idCliente);
            System.err.println("Erro ao buscar cliente: " + e.getMessage());
        }

        carregarPedidos();
    }

    public void atualizarDados() {
        if (idCliente > 0) {
            carregarPedidos(idCliente);
        }
    }

    @FXML
    public void initialize() {
        pedidosList.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected != null && !selected.equals("Nenhum pedido encontrado para este cliente.")) {
                int index = pedidosList.getSelectionModel().getSelectedIndex();
                if (index >= 0 && index < pedidosAtuais.length) {
                    pedidoSelecionado = pedidosAtuais[index];
                }
            }
        });
    }

    private void carregarPedidos() {
        try {
            pedidosAtuais = fachada.listarPedidosPorCliente(idCliente);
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
                    " | Data: " + p.getData().toLocalDate() +
                    " | R$ " + String.format("%.2f", p.getPrecoTotal()) +
                    " | " + p.getStatusPedido().getDescricao() +
                    " | Itens: " + p.getQtdItem());
        }

        if (itens.isEmpty()) {
            itens.add("Nenhum pedido encontrado para este cliente.");
        }

        pedidosList.setItems(itens);

        // Atualizar título com a contagem
        if (idCliente > 0) {
            tituloCliente.setText("Pedidos de " + nomeCliente + " (" + pedidosAtuais.length + " pedidos)");
        }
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
                "Cliente: " + nomeCliente + "\n" +
                "Valor: R$ " + String.format("%.2f", pedidoSelecionado.getPrecoTotal()) + "\n" +
                "Itens: " + pedidoSelecionado.getQtdItem());

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    fachada.cancelarPedido(pedidoSelecionado.getIdPedido());
                    mensagemStatus.setText("Pedido #" + pedidoSelecionado.getIdPedido() + " cancelado com sucesso!");
                    carregarPedidos();
                    pedidoSelecionado = null;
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
        sceneManager.trocarParaGerenciarClientes();
    }
}
