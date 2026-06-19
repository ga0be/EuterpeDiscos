package com.example.euterpediscos.Controllers;

import com.example.euterpediscos.Exceptions.AcessoNegadoException;
import com.example.euterpediscos.Negocio.Beans.Disco;
import com.example.euterpediscos.Negocio.Beans.Enums.Pagamento;
import com.example.euterpediscos.Negocio.Beans.ItemPedido ;
import com.example.euterpediscos.Negocio.Beans.Pedido ;
import com.example.euterpediscos.Negocio.Fachada ;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


public class CarrinhoController {
    @FXML
    private ListView<String> itensCarrinhoList;

    @FXML
    private Text totalText;

    @FXML
    private ComboBox<String> pagamentoCombo;

    @FXML
    private Label mensagemStatus;

    private Fachada fachada = Fachada.getInstance();

    private Pedido carrinhoAtual;

    public void atualizarDados() {
        carregarCarrinho();
    }

    @FXML
    public void initialize() {
        pagamentoCombo.getItems().add("Selecione...");
        for (Pagamento p : Pagamento.values()) {
            if (p != Pagamento.PENDENTE) {
                String descricao = p.getDescricao();
                if (p.getDesconto() > 0) {
                    descricao += " (" + (p.getDesconto() * 100) + "% desconto)";
                }
                pagamentoCombo.getItems().add(descricao);
            }
        }
        pagamentoCombo.setValue("Selecione...");

        carregarCarrinho();
    }

    private void carregarCarrinho() {
        carrinhoAtual = fachada.getCarrinhoAtual();

        ObservableList<String> itens = FXCollections.observableArrayList();

        if (carrinhoAtual != null) {
            ItemPedido[] itensPedido = carrinhoAtual.getItens();
            for (ItemPedido item : itensPedido) {
                itens.add(item.getDisco().getNome() + " x" + item.getQuantidade() +
                        " = R$ " + String.format("%.2f", item.getSubtotal()));
            }
            totalText.setText("R$ " + String.format("%.2f", carrinhoAtual.getPrecoTotal()));
        }

        if (itens.isEmpty()) {
            itens.add("Carrinho vazio.");
            totalText.setText("R$ 0.00");
        }

        itensCarrinhoList.setItems(itens);
    }

    @FXML
    private void handleRemover() {
        int index = itensCarrinhoList.getSelectionModel().getSelectedIndex();
        if (index < 0 || itensCarrinhoList.getItems().get(0).equals("Carrinho vazio.")) {
            mensagemStatus.setText("Selecione um item para remover!");
            return;
        }

        try {
            fachada.removerItemDoCarrinho(index);
            mensagemStatus.setText("Item removido com sucesso!");
            carregarCarrinho();
        } catch (Exception e) {
            mensagemStatus.setText("Erro ao remover item: " + e.getMessage());
        }
    }

    @FXML
    private void handleLimparCarrinho() {

        try {
            fachada.limparCarrinho();
            mensagemStatus.setText("Carrinho limpo!");
            carregarCarrinho();
        } catch (Exception e) {
            mensagemStatus.setText("Erro ao limpar carrinho: " + e.getMessage());
        }
    }

    @FXML
    private void handleFinalizar() {
        SceneManager sceneManager = SceneManager.getInstance();
        String pagamentoSelecionado = pagamentoCombo.getValue();

        if (pagamentoSelecionado == null || pagamentoSelecionado.equals("Selecione...")) {
            mensagemStatus.setText("Selecione uma forma de pagamento!");
            return;
        }

        try {
            Pagamento pagamento = null;
            for (Pagamento p : Pagamento.values()) {
                if (pagamentoSelecionado.startsWith(p.getDescricao())) {
                    pagamento = p;
                    break;
                }
            }

            if (pagamento == null) {
                mensagemStatus.setText("Forma de pagamento inválida!");
                return;
            }

            fachada.finalizarCompraComPagamento(pagamento);
            mensagemStatus.setText("Compra finalizada com sucesso!");

            sceneManager.trocarParaFinalizarCompra();

        } catch (Exception e) {
            mensagemStatus.setText("Erro ao finalizar compra: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleVoltar() throws AcessoNegadoException {
        SceneManager sceneManager = SceneManager.getInstance();
        sceneManager.trocarParaClienteDashboard();
    }
}
