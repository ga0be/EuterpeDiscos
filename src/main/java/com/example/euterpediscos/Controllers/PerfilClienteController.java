package com.example.euterpediscos.Controllers;

import com.example.euterpediscos.Exceptions.AcessoNegadoException;
import com.example.euterpediscos.Exceptions.EntidadeNaoEncontradaException;
import com.example.euterpediscos.Negocio.Beans.Usuario ;
import com.example.euterpediscos.Negocio.Fachada;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class PerfilClienteController {

    @FXML
    private TextField nomeField;

    @FXML
    private TextField emailField;

    @FXML
    private TextField enderecoField;

    @FXML
    private TextField cpfField;

    @FXML
    private PasswordField senhaField;

    @FXML
    private PasswordField confirmarSenhaField;

    @FXML
    private Label mensagemStatus;

    private Fachada fachada = Fachada.getInstance();

    private Usuario usuarioLogado;

    public void atualizarDados() {
        usuarioLogado = fachada.getUsuarioLogado();

        if (usuarioLogado != null) {
            nomeField.setText(usuarioLogado.getNome());
            emailField.setText(usuarioLogado.getEmail());
            enderecoField.setText(usuarioLogado.getEndereco());
            cpfField.setText(usuarioLogado.getCpf());
            senhaField.clear();
            confirmarSenhaField.clear();
            mensagemStatus.setText("");
        }
    }

    @FXML
    private void handleSalvar() {
        try {
            String nome = nomeField.getText().trim();
            String email = emailField.getText().trim();
            String endereco = enderecoField.getText().trim();
            String senha = senhaField.getText();
            String confirmarSenha = confirmarSenhaField.getText();


            if (nome.isEmpty() || email.isEmpty() || endereco.isEmpty()) {
                mensagemStatus.setText("Preencha todos os campos!");
                return;
            }


            if (!senha.isEmpty() || !confirmarSenha.isEmpty()) {
                if (!senha.equals(confirmarSenha)) {
                    mensagemStatus.setText("As senhas não coincidem!");
                    return;
                }
                if (senha.length() < 6) {
                    mensagemStatus.setText("A senha deve ter no mínimo 6 caracteres!");
                    return;
                }
            }


            String senhaFinal = senha.isEmpty() ? usuarioLogado.getSenha() : senha;
            fachada.atualizarUsuario(usuarioLogado.getIdconta(), nome, senhaFinal, email, endereco);

            mensagemStatus.setText("Dados atualizados com sucesso!");


            usuarioLogado = fachada.getUsuarioLogado();

        } catch (EntidadeNaoEncontradaException e) {
            mensagemStatus.setText("Erro: " + e.getMessage());
        } catch (Exception e) {
            mensagemStatus.setText("Erro ao atualizar: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleCancelar() throws AcessoNegadoException {
        SceneManager sceneManager = SceneManager.getInstance();
        try {
            sceneManager.trocarParaClienteDashboard();
        }catch (AcessoNegadoException e) {
            mensagemStatus.setText("Acesso negado: " + e.getMessage());
        }
    }

    @FXML
    private void handleVoltar() throws AcessoNegadoException {
        SceneManager sceneManager = SceneManager.getInstance();
        try {
            sceneManager.trocarParaClienteDashboard();
        } catch (AcessoNegadoException e) {
            mensagemStatus.setText("Acesso negado: " + e.getMessage());
        }
    }
}
