package com.example.euterpediscos.Controllers;

import com.example.euterpediscos.Negocio.Fachada ;
import com.example.euterpediscos.Exceptions.LoginExistenteException ;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class CadastroClienteController {

    @FXML
    private TextField nomeField;

    @FXML
    private TextField cpfField;

    @FXML
    private TextField emailField;

    @FXML
    private TextField enderecoField;

    @FXML
    private PasswordField senhaField;

    @FXML
    private PasswordField confirmarSenhaField;

    @FXML
    private Label mensagemStatus;

    private Fachada fachada = Fachada.getInstance();


    public void limparCampos() {
        nomeField.clear();
        cpfField.clear();
        emailField.clear();
        enderecoField.clear();
        senhaField.clear();
        confirmarSenhaField.clear();
        mensagemStatus.setText("");
    }

    @FXML
    private void handleCadastrar() {

        SceneManager sceneManager = SceneManager.getInstance();
        try {
            String nome = nomeField.getText().trim();
            String cpf = cpfField.getText().trim();
            String email = emailField.getText().trim();
            String endereco = enderecoField.getText().trim();
            String senha = senhaField.getText();
            String confirmarSenha = confirmarSenhaField.getText();

            if (nome.isEmpty() || cpf.isEmpty() || senha.isEmpty() || confirmarSenha.isEmpty()) {
                mensagemStatus.setText("Preencha todos os campos obrigatórios!");
                return;
            }

            if (!senha.equals(confirmarSenha)) {
                mensagemStatus.setText("As senhas não coincidem!");
                return;
            }

            if (senha.length() < 6) {
                mensagemStatus.setText("A senha deve ter no mínimo 6 caracteres!");
                return;
            }

            String cpfLimpo = cpf.replaceAll("[^0-9]", "");
            if (cpfLimpo.length() != 11) {
                mensagemStatus.setText("CPF inválido! Digite 11 números.");
                return;
            }

            fachada.cadastrarCliente(nome, senha, cpfLimpo, email, endereco);

            mensagemStatus.setText("Cliente cadastrado com sucesso!");


            new Thread(() -> {
                try {
                    Thread.sleep(1500);
                    javafx.application.Platform.runLater(() -> {
                        sceneManager.trocarParaLogin();
                    });
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }).start();

        } catch (LoginExistenteException e) {
            mensagemStatus.setText("Erro: " + e.getMessage());
        } catch (Exception e) {
            mensagemStatus.setText("Erro ao cadastrar: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleCancelar() {
        SceneManager sceneManager = SceneManager.getInstance();
        sceneManager.trocarParaLogin();
    }

    @FXML
    private void handleIrLogin() {
        SceneManager sceneManager = SceneManager.getInstance();
        sceneManager.trocarParaLogin();
    }
}
