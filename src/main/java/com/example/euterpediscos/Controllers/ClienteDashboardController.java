package com.example.euterpediscos.Controllers;

import com.example.euterpediscos.Exceptions.AcessoNegadoException;
import com.example.euterpediscos.Negocio.Beans.Disco ;
import com.example.euterpediscos.Negocio.Beans.Pedido ;
import com.example.euterpediscos.Negocio.Beans.Usuario ;
import com.example.euterpediscos.Negocio.Fachada;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ListView;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import com.example.euterpediscos.HelloApplication ;

import java.io.IOException;

public class ClienteDashboardController {
    @FXML
    private Text nomeUsuario;

    @FXML
    private Text mensagemBoasVindas;

    @FXML
    private ListView<String> ultimosPedidosList;

    @FXML
    private ListView<String> recomendacoesList;

    private Fachada fachada = Fachada.getInstance();
    private Usuario usuarioLogado;

    public void atualizarDados() throws AcessoNegadoException {
        try {
            usuarioLogado = fachada.getUsuarioLogado();

            if (usuarioLogado != null) {
                nomeUsuario.setText("Olá, " + usuarioLogado.getNome() + "!");
                mensagemBoasVindas.setText("Bem-vindo de volta à Loja de Discos!");
                carregarUltimosPedidos();
                carregarRecomendacoes();
            }
        } catch (Exception e) {
            System.out.println("ERRO: " + e.getMessage());
            e.printStackTrace();
            ;
        }
    }

    private void carregarUltimosPedidos() throws AcessoNegadoException {
        try {
            Pedido[] pedidos = fachada.listarMeusPedidos();
            ObservableList<String> itens = FXCollections.observableArrayList();

            int count = 0;
            for (Pedido p : pedidos) {
                if (count >= 5) break;
                itens.add("Pedido #" + p.getIdPedido() + " - R$ " + p.getPrecoTotal() +
                        " - " + p.getStatusPedido().getDescricao());
                count++;
            }

            if (itens.isEmpty()) {
                itens.add("Nenhum pedido realizado ainda.");
            }

            ultimosPedidosList.setItems(itens);
        } catch(Exception e){
        System.out.println("ERRO: " + e.getMessage());
        e.printStackTrace();

    }
     }

    private void carregarRecomendacoes() {
        Disco[] discos = fachada.listarTodosDiscos();
        ObservableList<String> itens = FXCollections.observableArrayList();

        int count = 0;
        for (Disco d : discos) {
            if (count >= 5) break;
            if (d.getQtd() > 0) {
                itens.add(d.getNome() + " - " + d.getArtista() + " (R$ " + d.getPrecoVenda() + ")");
                count++;
            }
        }

        if (itens.isEmpty()) {
            itens.add("Nenhum disco disponível no momento.");
        }

        recomendacoesList.setItems(itens);
    }

    @FXML
    private void handleCatalogo() {
        SceneManager sceneManager = SceneManager.getInstance();
        sceneManager.trocarParaCatalogo();
    }

    @FXML
    private void handleCarrinho() {
        SceneManager sceneManager = SceneManager.getInstance();
        sceneManager.trocarParaCarrinho();
    }

    @FXML
    private void handleMeusPedidos() {
        SceneManager sceneManager = SceneManager.getInstance();
        sceneManager.trocarParaMeusPedidos();
    }

    @FXML
    private void handlePerfil() {
        SceneManager sceneManager = SceneManager.getInstance();
        sceneManager.trocarParaPerfilCliente();
    }

    @FXML
    private void handleDashboard() {
        // Já está no dashboard
    }

    @FXML
    private void handleLogout() {
        SceneManager sceneManager = SceneManager.getInstance();
        fachada.logout();
        sceneManager.trocarParaLogin();
    }
}


