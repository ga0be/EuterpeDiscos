package com.example.euterpediscos.Controllers;

import com.example.euterpediscos.Exceptions.AcessoNegadoException;
import com.example.euterpediscos.Exceptions.EstoqueInsuficienteException;
import com.example.euterpediscos.Negocio.Beans.Disco ;
import com.example.euterpediscos.Negocio.Beans.Enums.Formato;
import com.example.euterpediscos.Negocio.Beans.Enums.Generos ;
import com.example.euterpediscos.Negocio.Fachada ;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;



public class CatalogoController {

    @FXML
    private TextField buscaField;

    @FXML
    private ComboBox<String> filtroGenero;

    @FXML
    private ComboBox<String> filtroFormato;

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
        filtroGenero.getItems().add("Todos");
        for (Generos g : Generos.values()) {
            filtroGenero.getItems().add(g.getDescricao());
        }
        filtroGenero.setValue("Todos");

        filtroFormato.getItems().add("Todos");
        for (Formato f : Formato.values()) {
            filtroFormato.getItems().add(f.getDescricao());
        }
        filtroFormato.setValue("Todos");

        carregarDiscos();

        discosList.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected != null && !selected.equals("Nenhum disco encontrado.")) {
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
            String status = d.getQtd() > 0 ? "Disponível" : "Indisponível";
            itens.add("ID: " + d.getId() + " | " + d.getNome() + " - " + d.getArtista() +
                    " | " + d.getGenero().getDescricao() + " | " + d.getFormato().getDescricao() +
                    " | R$ " + d.getPrecoVenda() + " | Estoque: " + d.getQtd() +
                    " | " + status);
        }

        if (itens.isEmpty()) {
            itens.add("Nenhum disco encontrado.");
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

        }

        Disco[] resultado = fachada.consultarDiscosPorArtista(termo);
        if (resultado.length > 0) {
            discosAtuais = resultado;
        } else {
            discosAtuais = new Disco[0];
        }

        atualizarLista();
    }

    @FXML
    private void handleLimparFiltros() {
        buscaField.clear();
        filtroGenero.setValue("Todos");
        filtroFormato.setValue("Todos");
        carregarDiscos();
    }

    @FXML
    private void handleAdicionarCarrinho() {
        if (discoSelecionado == null) {
            mensagemStatus.setText("Selecione um disco primeiro!");
            return;
        }

        if (discoSelecionado.getQtd() <= 0) {
            mensagemStatus.setText("Disco indisponível no momento!");
            return;
        }

        try {
            fachada.adicionarAoCarrinho(discoSelecionado.getId(), 1);
            mensagemStatus.setText("Disco adicionado ao carrinho: " + discoSelecionado.getNome());
            carregarDiscos();
        } catch (Exception e) {
            mensagemStatus.setText("Erro ao adicionar ao carrinho: " + e.getMessage());
        }
    }

    @FXML
    private void handleVoltar() throws AcessoNegadoException {
        SceneManager sceneManager = SceneManager.getInstance();
        sceneManager.trocarParaClienteDashboard();
    }
}
