package com.example.euterpediscos.Controllers;

import com.example.euterpediscos.Exceptions.AcessoNegadoException;
import com.example.euterpediscos.Negocio.Fachada;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {
    @FXML
    private TextField cpfField;

    @FXML
    private PasswordField senhaField;

    @FXML
    private Label mensagemErro;

    private Fachada fachada = Fachada.getInstance();


    public void atualizarDados() {
        cpfField.clear();
        senhaField.clear();
        mensagemErro.setVisible(false);
    }

    @FXML
    private void handleLogin() throws AcessoNegadoException {
        String cpf = cpfField.getText().trim();
        String senha = senhaField.getText().trim();
        SceneManager sceneManager = SceneManager.getInstance();

        if (cpf.isEmpty() || senha.isEmpty()) {
            mensagemErro.setText("Preencha todos os campos!");
            mensagemErro.setVisible(true);
            return;
        }

        boolean autenticado = fachada.login(cpf, senha);

        if (autenticado) {
            mensagemErro.setVisible(false);

            boolean isFuncionario = fachada.getUsuarioLogado().isFunc();

            if (isFuncionario) {
                sceneManager.trocarParaFuncionarioDashboard();
            } else {
                sceneManager.trocarParaClienteDashboard();
            }
        } else {
            mensagemErro.setText("CPF ou senha inválidos!");
            mensagemErro.setVisible(true);
        }
    }

    @FXML
    private void handleCadastro() {
        SceneManager sceneManager = SceneManager.getInstance();
        sceneManager.trocarParaCadastroCliente();
    }
}
