package com.example.euterpediscos.Controllers;

import com.example.euterpediscos.Exceptions.AcessoNegadoException;
import com.example.euterpediscos.Negocio.Beans.Disco ;
import com.example.euterpediscos.Negocio.Beans.Pedido ;
import com.example.euterpediscos.Negocio.Beans.Usuario ;
import com.example.euterpediscos.Negocio.Fachada ;
import com.example.euterpediscos.Utils.GeradorRelatorioPDF;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ListView;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.Optional;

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
    private GeradorRelatorioPDF geradorPDF = new GeradorRelatorioPDF();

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

    // ========== RELATÓRIOS PDF ==========

    @FXML
    private void handleRelatorioCompleto() throws AcessoNegadoException{
        try {
            mostrarDialogoProgresso("Gerando relatório completo...");
            String caminho = geradorPDF.gerarRelatorioCompleto();
            mostrarMensagemSucesso("Relatório completo gerado!", caminho);
        } catch (IOException e) {
            mostrarMensagemErro("Erro ao gerar relatório: " + e.getMessage());
        }
    }

    @FXML
    private void handleRelatorioVendas() throws AcessoNegadoException   {
        try {
            mostrarDialogoProgresso("Gerando relatório de vendas...");
            String caminho = geradorPDF.gerarRelatorioVendas();
            mostrarMensagemSucesso("Relatório de vendas gerado!", caminho);
        } catch (IOException e) {
            mostrarMensagemErro("Erro ao gerar relatório: " + e.getMessage());
        }
    }

    @FXML
    private void handleRelatorioEstoque() {
        try {
            mostrarDialogoProgresso("Gerando relatório de estoque...");
            String caminho = geradorPDF.gerarRelatorioEstoque();
            mostrarMensagemSucesso("Relatório de estoque gerado!", caminho);
        } catch (IOException e) {
            mostrarMensagemErro("Erro ao gerar relatório: " + e.getMessage());
        }
    }


    private void mostrarDialogoProgresso(String mensagem) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Processando");
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.show();

        new Thread(() -> {
            try {
                Thread.sleep(1000);
                javafx.application.Platform.runLater(alert::close);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void mostrarMensagemSucesso(String titulo, String caminho) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Relatório Gerado");
        alert.setHeaderText(titulo);
        alert.setContentText("Arquivo salvo em:\n" + caminho);

        ButtonType abrirButton = new ButtonType("Abrir PDF");
        ButtonType abrirPastaButton = new ButtonType("Abrir Pasta");
        ButtonType fecharButton = new ButtonType("Fechar");

        alert.getButtonTypes().setAll(abrirButton, abrirPastaButton, fecharButton);

        Optional<ButtonType> resultado = alert.showAndWait();

        if (resultado.isPresent() && resultado.get() == abrirButton) {
            abrirPDF(caminho);
        } else if (resultado.isPresent() && resultado.get() == abrirPastaButton) {
            abrirPasta(caminho);
        }
    }

    private void mostrarMensagemErro(String mensagem) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erro");
        alert.setHeaderText("Falha ao gerar relatório");
        alert.setContentText(mensagem);
        alert.showAndWait();
    }

    private void abrirPDF(String caminho) {
        try {
            File file = new File(caminho);
            if (file.exists()) {
                Desktop.getDesktop().open(file);
            }
        } catch (IOException e) {
            mostrarMensagemErro("Não foi possível abrir o PDF: " + e.getMessage());
        }
    }


    private void abrirPasta(String caminho) {
        try {
            File file = new File(caminho);
            if (file.exists()) {
                String os = System.getProperty("os.name").toLowerCase();
                if (os.contains("win")) {
                    Runtime.getRuntime().exec("explorer.exe /select," + file.getAbsolutePath());
                } else if (os.contains("mac")) {
                    Runtime.getRuntime().exec("open " + file.getParentFile().getAbsolutePath());
                } else {
                    Runtime.getRuntime().exec("xdg-open " + file.getParentFile().getAbsolutePath());
                }
            }
        } catch (IOException e) {
            mostrarMensagemErro("Não foi possível abrir a pasta: " + e.getMessage());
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
    private void handleRelatorios() throws AcessoNegadoException {
        // Mostra um submenu com opções
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Relatórios");
        alert.setHeaderText("Selecione o tipo de relatório:");
        alert.setContentText("Escolha uma opção abaixo:");

        ButtonType completoButton = new ButtonType("Relatório Completo");
        ButtonType vendasButton = new ButtonType("Relatório de Vendas");
        ButtonType estoqueButton = new ButtonType("Relatório de Estoque");
        ButtonType cancelarButton = new ButtonType("Cancelar", ButtonType.CANCEL.getButtonData());

        alert.getButtonTypes().setAll(completoButton, vendasButton, estoqueButton, cancelarButton);

        Optional<ButtonType> resultado = alert.showAndWait();

        if (resultado.isPresent()) {
            if (resultado.get() == completoButton) {
                handleRelatorioCompleto();
            } else if (resultado.get() == vendasButton) {
                handleRelatorioVendas();
            } else if (resultado.get() == estoqueButton) {
                handleRelatorioEstoque();
            }
        }
    }


    @FXML
    private void handleLogout() {
        SceneManager sceneManager = SceneManager.getInstance();
        fachada.logout();
        sceneManager.trocarParaLogin();
    }
}
