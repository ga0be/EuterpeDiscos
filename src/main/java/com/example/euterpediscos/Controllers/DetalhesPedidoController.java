package com.example.euterpediscos.Controllers;

import com.example.euterpediscos.Exceptions.AcessoNegadoException;
import com.example.euterpediscos.Negocio.Beans.ItemPedido ;
import com.example.euterpediscos.Negocio.Beans.Pedido;
import com.example.euterpediscos.Negocio.Beans.Usuario ;
import com.example.euterpediscos.Negocio.Fachada ;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.text.Text;


import java.time.format.DateTimeFormatter;



public class DetalhesPedidoController {

    @FXML
    private Text tituloPedido;

    @FXML
    private Text numeroPedidoText;

    @FXML
    private Text dataPedidoText;

    @FXML
    private Text clientePedidoText;

    @FXML
    private Text statusPedidoText;

    @FXML
    private Text pagamentoPedidoText;

    @FXML
    private Text totalPedidoText;

    @FXML
    private ListView<String> itensPedidoList;

    @FXML
    private Label mensagemStatus;

    private Fachada fachada = Fachada.getInstance();

    private int idPedido;
    private Pedido pedidoAtual;


    public void carregarDetalhes(int idPedido) {
        this.idPedido = idPedido;
        carregarDados();
    }


    private void carregarDados() {
        try {
            pedidoAtual = fachada.consultarPedido(idPedido);

            if (pedidoAtual == null) {
                mensagemStatus.setText("Pedido não encontrado!");
                return;
            }


            tituloPedido.setText("Detalhes do Pedido #" + pedidoAtual.getIdPedido());
            numeroPedidoText.setText(String.valueOf(pedidoAtual.getIdPedido()));


            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            dataPedidoText.setText(pedidoAtual.getData().format(dtf));


            try {
                Usuario cliente = fachada.consultarUsuarioPorId(pedidoAtual.getIdCliente());
                clientePedidoText.setText(cliente.getNome() + " (CPF: " + cliente.getCpf() + ")");
            } catch (Exception e) {
                clientePedidoText.setText("Cliente ID: " + pedidoAtual.getIdCliente());
            }


            statusPedidoText.setText(pedidoAtual.getStatusPedido().getDescricao());


            String statusCor = getStatusColor(pedidoAtual.getStatusPedido().toString());
            statusPedidoText.setStyle("-fx-fill: " + statusCor + "; -fx-font-weight: bold;");

            pagamentoPedidoText.setText(pedidoAtual.getPagamento().getDescricao());


            carregarItens();


            double valorComDesconto = pedidoAtual.getPagamento().aplicarDesconto(pedidoAtual.getPrecoTotal());
            totalPedidoText.setText("R$ " + String.format("%.2f", valorComDesconto));

            mensagemStatus.setText("");

        } catch (Exception e) {
            mensagemStatus.setText("Erro ao carregar detalhes do pedido: " + e.getMessage());
            System.err.println("Erro ao carregar detalhes do pedido: " + e.getMessage());
            e.printStackTrace();
        }
    }


    private void carregarItens() {
        ObservableList<String> itens = FXCollections.observableArrayList();

        if (pedidoAtual == null) {
            itens.add("Nenhum item encontrado.");
            itensPedidoList.setItems(itens);
            return;
        }

        ItemPedido[] itensPedido = pedidoAtual.getItens();

        if (itensPedido == null || itensPedido.length == 0) {
            itens.add("Nenhum item neste pedido.");
        } else {
            for (ItemPedido item : itensPedido) {
                String linha = String.format("%s x%d = R$ %.2f",
                        item.getDisco().getNome(),
                        item.getQuantidade(),
                        item.getSubtotal()
                );
                itens.add(linha);
            }
        }

        itensPedidoList.setItems(itens);
    }


    private String getStatusColor(String status) {
        switch (status) {
            case "PENDENTE":
                return "#f39c12"; // Laranja
            case "PAGO":
                return "#2ecc71"; // Verde
            case "CANCELADO":
                return "#e74c3c"; // Vermelho
            case "ENTREGUE":
                return "#3498db"; // Azul
            default:
                return "#2c3e50"; // Cinza escuro
        }
    }


    @FXML
    private void handleVoltar() throws AcessoNegadoException {
        SceneManager sceneManager = SceneManager.getInstance();

        try {
            Usuario usuarioLogado = fachada.getUsuarioLogado();

            if (usuarioLogado != null && usuarioLogado.isFunc()) {

                sceneManager.trocarParaGerenciarPedidos();
            } else {

                sceneManager.trocarParaMeusPedidos();
            }
        } catch (Exception e) {

            sceneManager.trocarParaClienteDashboard();
        }
    }


    public void atualizarDados() {
        if (idPedido > 0) {
            carregarDados();
        }
    }


    public Pedido getPedidoAtual() {
        return pedidoAtual;
    }
}
