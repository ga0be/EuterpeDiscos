package com.example.euterpediscos.Controllers;

import com.example.euterpediscos.Exceptions.AcessoNegadoException;
import com.example.euterpediscos.Negocio.Beans.Disco ;
import com.example.euterpediscos.Negocio.Beans.Pedido ;
import com.example.euterpediscos.Negocio.Beans.Usuario ;
import com.example.euterpediscos.Negocio.Fachada ;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ListView;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.io.IOException;

public class FuncionarioDashboardController {

    @FXML
    private Text nomeUsuario;

    @FXML
    private Text mensagemBoasVindas;

    @FXML
    private Text totalPedidosText;

    @FXML
    private Text totalDiscosText;

    @FXML
    private Text totalClientesText;

    @FXML
    private ListView<String> pedidosRecentesList;

    private Fachada fachada = Fachada.getInstance();

    private Usuario usuarioLogado;

    public void atualizarDados() {
        usuarioLogado = fachada.getUsuarioLogado();

        if (usuarioLogado != null) {
            nomeUsuario.setText("Olá, " + usuarioLogado.getNome() + "!");
            mensagemBoasVindas.setText("Bem-vindo ao painel administrativo!");
            carregarEstatisticas();
            carregarPedidosRecentes();
        }
    }

    private void carregarEstatisticas() {
        try {
            Pedido[] pedidos = fachada.listarTodosPedidos();
            totalPedidosText.setText(String.valueOf(pedidos.length));

            Disco[] discos = fachada.listarTodosDiscos();
            int totalEstoque = 0;
            for (Disco d : discos) {
                totalEstoque += d.getQtd();
            }
            totalDiscosText.setText(String.valueOf(totalEstoque));

            Usuario[] clientes = fachada.listarTodosClientes();
            totalClientesText.setText(String.valueOf(clientes.length));

        } catch (Exception e) {
            totalPedidosText.setText("0");
            totalDiscosText.setText("0");
            totalClientesText.setText("0");
            System.err.println("Erro ao carregar estatísticas: " + e.getMessage());
        }
    }

    private void carregarPedidosRecentes() {
        try {
            Pedido[] pedidos = fachada.listarTodosPedidos();
            ObservableList<String> itens = FXCollections.observableArrayList();

            int count = 0;
            for (Pedido p : pedidos) {
                if (count >= 10) break;
                itens.add("Pedido #" + p.getIdPedido() + " | Cliente: " + p.getIdCliente() +
                        " | R$ " + String.format("%.2f", p.getPrecoTotal()) +
                        " | " + p.getStatusPedido().getDescricao());
                count++;
            }

            if (itens.isEmpty()) {
                itens.add("Nenhum pedido realizado ainda.");
            }

            pedidosRecentesList.setItems(itens);

        } catch (Exception e) {
            pedidosRecentesList.setItems(FXCollections.observableArrayList("Erro ao carregar pedidos"));
            System.err.println("Erro ao carregar pedidos: " + e.getMessage());
        }
    }

    @FXML
    private void handleGerenciarDiscos() {
        SceneManager sceneManager = SceneManager.getInstance();
        sceneManager.trocarParaGerenciarDiscos();
    }

    @FXML
    private void handleGerenciarClientes() {
        SceneManager sceneManager = SceneManager.getInstance();
        sceneManager.trocarParaGerenciarClientes();
    }

    @FXML
    private void handleGerenciarPedidos() {
        SceneManager sceneManager = SceneManager.getInstance();
        sceneManager.trocarParaGerenciarPedidos();
    }

    @FXML
    private void handleRelatorios() {
    }

    @FXML
    private void handleDashboard() {

    }

    @FXML
    private void handleLogout() {
        SceneManager sceneManager = SceneManager.getInstance();
        fachada.logout();
        sceneManager.trocarParaLogin();
    }
}
