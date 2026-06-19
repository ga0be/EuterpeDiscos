package com.example.euterpediscos.Controllers;

import com.example.euterpediscos.Negocio.Beans.Disco ;
import com.example.euterpediscos.Negocio.Beans.Enums.Formato ;
import com.example.euterpediscos.Negocio.Beans.Enums.Generos ;
import com.example.euterpediscos.Negocio.Fachada ;
import com.example.euterpediscos.Exceptions.AcessoNegadoException ;
import com.example.euterpediscos.Exceptions.EntidadeNaoEncontradaException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.io.IOException;

public class FormularioDiscoController {

    @FXML
    private Text tituloFormulario;

    @FXML
    private TextField nomeField;

    @FXML
    private TextField artistaField;

    @FXML
    private ComboBox<String> generoCombo;

    @FXML
    private TextField anoField;

    @FXML
    private ComboBox<String> formatoCombo;

    @FXML
    private TextField quantidadeField;

    @FXML
    private TextField precoVendaField;

    @FXML
    private TextField precoCustoField;

    @FXML
    private Label mensagemStatus;

    private Fachada fachada = Fachada.getInstance();

    private Disco discoEditando;
    private boolean editando = false;


    @FXML
    public void initialize() {

        generoCombo.getItems().clear();
        for (Generos g : Generos.values()) {
            generoCombo.getItems().add(g.getDescricao());
        }


        formatoCombo.getItems().clear();
        for (Formato f : Formato.values()) {
            formatoCombo.getItems().add(f.getDescricao());
        }


        adicionarListeners();
    }


    private void adicionarListeners() {
        // Formata campo de quantidade para aceitar apenas números
        quantidadeField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                quantidadeField.setText(newValue.replaceAll("[^\\d]", ""));
            }
        });

        // Formata campo de preço venda
        precoVendaField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*([.,]\\d{0,2})?")) {
                precoVendaField.setText(oldValue);
            }
        });

        // Formata campo de preço custo
        precoCustoField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*([.,]\\d{0,2})?")) {
                precoCustoField.setText(oldValue);
            }
        });
    }


    public void carregarDiscoParaEdicao(Disco disco) {
        this.discoEditando = disco;
        this.editando = true;

        tituloFormulario.setText("Editar Disco");


        nomeField.setText(disco.getNome());
        artistaField.setText(disco.getArtista());
        generoCombo.setValue(disco.getGenero().getDescricao());
        anoField.setText(disco.getAno());
        formatoCombo.setValue(disco.getFormato().getDescricao());
        quantidadeField.setText(String.valueOf(disco.getQtd()));
        precoVendaField.setText(String.valueOf(disco.getPrecoVenda()));
        precoCustoField.setText(String.valueOf(disco.getPrecoCusto()));

        mensagemStatus.setText("");
    }


    public void limparCampos() {
        this.discoEditando = null;
        this.editando = false;

        tituloFormulario.setText("Novo Disco");
        nomeField.clear();
        artistaField.clear();
        generoCombo.setValue(null);
        anoField.clear();
        formatoCombo.setValue(null);
        quantidadeField.clear();
        precoVendaField.clear();
        precoCustoField.clear();
        mensagemStatus.setText("");
    }


    @FXML
    private void handleSalvar() {
        SceneManager sceneManager = SceneManager.getInstance();
        try {

            if (!validarCampos()) {
                return;
            }


            String nome = nomeField.getText().trim();
            String artista = artistaField.getText().trim();
            String generoStr = generoCombo.getValue();
            String ano = anoField.getText().trim();
            String formatoStr = formatoCombo.getValue();
            int quantidade = Integer.parseInt(quantidadeField.getText().trim());
            double precoVenda = Double.parseDouble(precoVendaField.getText().trim().replace(",", "."));
            double precoCusto = Double.parseDouble(precoCustoField.getText().trim().replace(",", "."));


            Generos genero = converterGenero(generoStr);
            Formato formato = converterFormato(formatoStr);

            if (editando && discoEditando != null) {

                fachada.atualizarDisco(
                        discoEditando.getId(),
                        nome,
                        artista,
                        genero,
                        ano,
                        formato,
                        quantidade,
                        precoVenda,
                        precoCusto
                );
                mensagemStatus.setText("Disco atualizado com sucesso!");
            } else {

                fachada.cadastrarDisco(
                        nome,
                        artista,
                        genero,
                        ano,
                        formato,
                        quantidade,
                        precoVenda,
                        precoCusto
                );
                mensagemStatus.setText("Disco cadastrado com sucesso!");
            }


            new Thread(() -> {
                try {
                    Thread.sleep(1500);
                    javafx.application.Platform.runLater(() -> {
                        sceneManager.trocarParaGerenciarDiscos();
                    });
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }).start();

        } catch (NumberFormatException e) {
            mensagemStatus.setText("Erro: Verifique os valores numéricos!");
        } catch (IllegalArgumentException e) {
            mensagemStatus.setText("Erro: " + e.getMessage());
        } catch (AcessoNegadoException e) {
            mensagemStatus.setText("Erro de permissão: " + e.getMessage());
        } catch (EntidadeNaoEncontradaException e) {
            mensagemStatus.setText("Erro: " + e.getMessage());
        } catch (Exception e) {
            mensagemStatus.setText("Erro ao salvar: " + e.getMessage());
            e.printStackTrace();
        }
    }


    private boolean validarCampos() {
        String nome = nomeField.getText().trim();
        String artista = artistaField.getText().trim();
        String genero = generoCombo.getValue();
        String ano = anoField.getText().trim();
        String formato = formatoCombo.getValue();
        String quantidade = quantidadeField.getText().trim();
        String precoVenda = precoVendaField.getText().trim();
        String precoCusto = precoCustoField.getText().trim();


        if (nome.isEmpty()) {
            mensagemStatus.setText("O campo Nome é obrigatório!");
            nomeField.requestFocus();
            return false;
        }

        if (artista.isEmpty()) {
            mensagemStatus.setText("O campo Artista é obrigatório!");
            artistaField.requestFocus();
            return false;
        }

        if (genero == null || genero.isEmpty()) {
            mensagemStatus.setText("Selecione um Gênero!");
            generoCombo.requestFocus();
            return false;
        }

        if (ano.isEmpty()) {
            mensagemStatus.setText("O campo Ano é obrigatório!");
            anoField.requestFocus();
            return false;
        }


        if (!ano.matches("\\d{4}")) {
            mensagemStatus.setText("Ano inválido! Digite um ano com 4 dígitos (ex: 2024)");
            anoField.requestFocus();
            return false;
        }

        if (formato == null || formato.isEmpty()) {
            mensagemStatus.setText("Selecione um Formato!");
            formatoCombo.requestFocus();
            return false;
        }

        if (quantidade.isEmpty()) {
            mensagemStatus.setText("O campo Quantidade é obrigatório!");
            quantidadeField.requestFocus();
            return false;
        }

        if (precoVenda.isEmpty()) {
            mensagemStatus.setText("O campo Preço de Venda é obrigatório!");
            precoVendaField.requestFocus();
            return false;
        }

        if (precoCusto.isEmpty()) {
            mensagemStatus.setText("O campo Preço de Custo é obrigatório!");
            precoCustoField.requestFocus();
            return false;
        }


        try {
            int qtd = Integer.parseInt(quantidade);
            if (qtd < 0) {
                mensagemStatus.setText("A quantidade não pode ser negativa!");
                quantidadeField.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            mensagemStatus.setText("Quantidade inválida! Digite um número inteiro.");
            quantidadeField.requestFocus();
            return false;
        }


        try {
            double pVenda = Double.parseDouble(precoVenda.replace(",", "."));
            double pCusto = Double.parseDouble(precoCusto.replace(",", "."));

            if (pVenda < 0) {
                mensagemStatus.setText("O preço de venda não pode ser negativo!");
                precoVendaField.requestFocus();
                return false;
            }

            if (pCusto < 0) {
                mensagemStatus.setText("O preço de custo não pode ser negativo!");
                precoCustoField.requestFocus();
                return false;
            }

            if (pVenda < pCusto) {
                mensagemStatus.setText("O preço de venda deve ser maior que o preço de custo!");
                precoVendaField.requestFocus();
                return false;
            }

        } catch (NumberFormatException e) {
            mensagemStatus.setText("Preço inválido! Use números (ex: 29.90)");
            return false;
        }

        return true;
    }


    private Generos converterGenero(String descricao) {
        for (Generos g : Generos.values()) {
            if (g.getDescricao().equals(descricao)) {
                return g;
            }
        }
        throw new IllegalArgumentException("Gênero não encontrado: " + descricao);
    }


    private Formato converterFormato(String descricao) {
        for (Formato f : Formato.values()) {
            if (f.getDescricao().equals(descricao)) {
                return f;
            }
        }
        throw new IllegalArgumentException("Formato não encontrado: " + descricao);
    }


    @FXML
    private void handleCancelar() {
        SceneManager sceneManager = SceneManager.getInstance();
        sceneManager.trocarParaGerenciarDiscos();
    }


    public void atualizarDados() {

        if (!editando) {
            limparCampos();
        }
    }


    public boolean isEditando() {
        return editando;
    }


    public Disco getDiscoEditando() {
        return discoEditando;
    }
}
