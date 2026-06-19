package com.example.euterpediscos.Controllers;

import com.example.euterpediscos.Exceptions.AcessoNegadoException;
import com.example.euterpediscos.Exceptions.EntidadeNaoEncontradaException;
import com.example.euterpediscos.Negocio.Beans.Enums.StatusPedido;
import com.example.euterpediscos.Negocio.Beans.Pedido;
import com.example.euterpediscos.Negocio.Beans.Usuario ;
import com.example.euterpediscos.Negocio.Fachada ;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import com.example.euterpediscos.Controllers.SceneManager ;


public class GerenciarClientesController {

    @FXML
    private TextField buscaField;

    @FXML
    private ListView<String> clientesList;

    @FXML
    private Label mensagemStatus;

    private Fachada fachada = Fachada.getInstance();

    private Usuario[] clientesAtuais;
    private Usuario clienteSelecionado;

    public void atualizarDados() {
        carregarClientes();
        buscaField.clear();
    }

    @FXML
    public void initialize() {
        carregarClientes();

        clientesList.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected != null && !selected.equals("Nenhum cliente cadastrado.")) {
                int index = clientesList.getSelectionModel().getSelectedIndex();
                if (index >= 0 && index < clientesAtuais.length) {
                    clienteSelecionado = clientesAtuais[index];
                }
            }
        });
    }

    private void carregarClientes() {
        try {
            clientesAtuais = fachada.listarTodosClientes();
            atualizarLista();
        } catch (AcessoNegadoException e) {
            mensagemStatus.setText("Acesso negado: " + e.getMessage());
        } catch (Exception e) {
            mensagemStatus.setText("Erro ao carregar clientes: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void atualizarLista() {
        ObservableList<String> itens = FXCollections.observableArrayList();

        for (Usuario u : clientesAtuais) {
            itens.add("ID: " + u.getIdconta() + " | " + u.getNome() +
                    " | CPF: " + u.getCpf() +
                    " | Email: " + u.getEmail() +
                    " | Endereço: " + u.getEndereco());
        }

        if (itens.isEmpty()) {
            itens.add("Nenhum cliente cadastrado.");
        }

        clientesList.setItems(itens);
    }

    @FXML
    private void handleBuscar() {
        SceneManager sceneManager = SceneManager.getInstance();
        String termo = buscaField.getText().trim();

        if (termo.isEmpty()) {
            carregarClientes();
            mensagemStatus.setText("Mostrando todos os clientes");
            return;
        }

        try {

            try {
                Usuario u = fachada.consultarUsuarioPorCpf(termo);
                if (u != null && !u.isFunc()) {
                    clientesAtuais = new Usuario[]{u};
                    atualizarLista();
                    mensagemStatus.setText("Cliente encontrado: " + u.getNome());
                    return;
                }
            } catch (EntidadeNaoEncontradaException e) {

            }


            Usuario[] resultado = fachada.buscarUsuarioPorNome(termo);
            int count = 0;
            for (Usuario u : resultado) {
                if (!u.isFunc()) {
                    count++;
                }
            }

            if (count > 0) {
                Usuario[] clientes = new Usuario[count];
                int index = 0;
                for (Usuario u : resultado) {
                    if (!u.isFunc()) {
                        clientes[index++] = u;
                    }
                }
                clientesAtuais = clientes;
                atualizarLista();
                mensagemStatus.setText(count + " cliente(s) encontrado(s)");
            } else {
                clientesAtuais = new Usuario[0];
                atualizarLista();
                mensagemStatus.setText("Nenhum cliente encontrado com o termo: " + termo);
            }

        } catch (AcessoNegadoException e) {
            mensagemStatus.setText("Acesso negado: " + e.getMessage());
        } catch (Exception e) {
            mensagemStatus.setText("Erro ao buscar: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleAtualizar() {
        carregarClientes();
        mensagemStatus.setText("Lista atualizada!");
    }

    @FXML
    private void handleVerPedidos() {
        SceneManager sceneManager = SceneManager.getInstance();
        if (clienteSelecionado == null) {
            mensagemStatus.setText("Selecione um cliente para ver os pedidos!");
            return;
        }

        sceneManager.trocarParaPedidosCliente(clienteSelecionado.getIdconta());
    }

    @FXML
    private void handleRemover() {
        if (clienteSelecionado == null) {
            mensagemStatus.setText("Selecione um cliente para remover!");
            return;
        }


        try {
            Pedido[] pedidos = fachada.listarPedidosPorCliente(clienteSelecionado.getIdconta());
            boolean temPendente = false;
            for (Pedido p : pedidos) {
                if (p.getStatusPedido() == StatusPedido.PENDENTE) {
                    temPendente = true;
                    break;
                }
            }

            if (temPendente) {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Atenção");
                alert.setHeaderText("Cliente com pedidos pendentes");
                alert.setContentText("Este cliente possui pedidos pendentes. Deseja remover mesmo assim?");

                alert.showAndWait().ifPresent(response -> {
                    if (response != ButtonType.OK) {
                        return;
                    }
                    confirmarRemocao();
                });
                return;
            }
        } catch (Exception e) {

        }

        confirmarRemocao();
    }

    private void confirmarRemocao() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar Remoção");
        alert.setHeaderText("Remover cliente: " + clienteSelecionado.getNome());
        alert.setContentText("Tem certeza que deseja remover este cliente?\n" +
                "CPF: " + clienteSelecionado.getCpf() + "\n" +
                "ID: " + clienteSelecionado.getIdconta());

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    fachada.removerUsuario(clienteSelecionado.getIdconta());
                    mensagemStatus.setText("Cliente " + clienteSelecionado.getNome() + " removido com sucesso!");
                    carregarClientes();
                    clienteSelecionado = null;
                } catch (EntidadeNaoEncontradaException e) {
                    mensagemStatus.setText("Erro: Cliente não encontrado!");
                } catch (AcessoNegadoException e) {
                    mensagemStatus.setText("Acesso negado: " + e.getMessage());
                } catch (Exception e) {
                    mensagemStatus.setText("Erro ao remover cliente: " + e.getMessage());
                    e.printStackTrace();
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
