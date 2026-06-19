package com.example.euterpediscos.Controllers;

import com.example.euterpediscos.Negocio.Beans.Disco ;
import com.example.euterpediscos.Negocio.Beans.Enums.Formato;
import com.example.euterpediscos.Negocio.Beans.Enums.Generos ;
import com.example.euterpediscos.Negocio.Fachada;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;

public class GerenciarDiscosController {

    @FXML
    private TextField buscaField;

    @FXML
    private ListView<String> discosList;

    @FXML
    private Label mensagemStatus;

    private Fachada fachada = Fachada.getInstance();

    private Disco[] discosAtuais;
    private Disco discoSelecionado;

    public void atualizarDados() {
        carregarDiscos();
    }

    @FXML
    public void initialize() {
        carregarDiscos();

        discosList.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected != null && !selected.equals("Nenhum disco cadastrado.")) {
                int index = discosList.getSelectionModel().getSelectedIndex();
                if (index >= 0 && index < discosAtuais.length) {
                    discoSelecionado = discosAtuais[index];
                }
            }
        });
    }

    private void carregarDiscos() {
        discosAtuais = fachada.listarTodosDiscos();
        atualizarLista();
    }

    private void atualizarLista() {
        ObservableList<String> itens = FXCollections.observableArrayList();

        for (Disco d : discosAtuais) {
            itens.add("ID: " + d.getId() + " | " + d.getNome() + " - " + d.getArtista() +
                    " | " + d.getGenero().getDescricao() + " | " + d.getFormato().getDescricao() +
                    " | R$ " + d.getPrecoVenda() + " | Estoque: " + d.getQtd());
        }

        if (itens.isEmpty()) {
            itens.add("Nenhum disco cadastrado.");
        }

        discosList.setItems(itens);
    }

    @FXML
    private void handleBuscar() {
        String termo = buscaField.getText().trim();

        if (termo.isEmpty()) {
            carregarDiscos();
            return;
        }

        try {
            Disco d = fachada.consultarDiscoPorNome(termo);
            if (d != null) {
                discosAtuais = new Disco[]{d};
                atualizarLista();
                return;
            }
        } catch (Exception e) {
            // Não encontrado
        }

        Disco[] resultado = fachada.consultarDiscosPorArtista(termo);
        discosAtuais = resultado.length > 0 ? resultado : new Disco[0];
        atualizarLista();
    }

    @FXML
    private void handleAtualizar() {
        carregarDiscos();
        mensagemStatus.setText("Lista atualizada!");
    }

    @FXML
    private void handleNovoDisco() {
        SceneManager sceneManager = SceneManager.getInstance();
        sceneManager.trocarParaFormularioDisco();
    }

    @FXML
    private void handleEditar() {
        SceneManager sceneManager = SceneManager.getInstance();
        if (discoSelecionado == null) {
            mensagemStatus.setText("Selecione um disco para editar!");
            return;
        }

        sceneManager.trocarParaFormularioDiscoEdicao(discoSelecionado);
    }

    @FXML
    private void handleRemover() {
        if (discoSelecionado == null) {
            mensagemStatus.setText("Selecione um disco para remover!");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar Remoção");
        alert.setHeaderText("Remover disco: " + discoSelecionado.getNome());
        alert.setContentText("Tem certeza que deseja remover este disco?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    fachada.removerDisco(discoSelecionado.getId());
                    mensagemStatus.setText("Disco removido com sucesso!");
                    carregarDiscos();
                } catch (Exception e) {
                    mensagemStatus.setText("Erro ao remover disco: " + e.getMessage());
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
