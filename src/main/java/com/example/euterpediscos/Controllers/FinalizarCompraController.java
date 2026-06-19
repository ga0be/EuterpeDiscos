package com.example.euterpediscos.Controllers;

import com.example.euterpediscos.Exceptions.AcessoNegadoException;
import com.example.euterpediscos.Negocio.Beans.Pedido ;
import com.example.euterpediscos.Negocio.Fachada ;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.format.DateTimeFormatter;

public class FinalizarCompraController {

    @FXML
    private Text numeroPedidoText;

    @FXML
    private Text totalPedidoText;

    @FXML
    private Text dataPedidoText;

    @FXML
    private Text statusPedidoText;

    private Fachada fachada = Fachada.getInstance();

    private Pedido pedido;

    public void atualizarDados() throws AcessoNegadoException {
        Pedido[] pedidos = fachada.listarMeusPedidos();
        for (Pedido p : pedidos) {
            if (p.getStatusPedido().toString().equals("PAGO") ||
                    p.getStatusPedido().toString().equals("ENTREGUE")) {
                pedido = p;
                break;
            }
        }

        if (pedido != null) {
            numeroPedidoText.setText("Pedido #" + pedido.getIdPedido());
            totalPedidoText.setText("Total: R$ " + pedido.getPrecoTotal());
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            dataPedidoText.setText("Data: " + pedido.getData().format(dtf));
            statusPedidoText.setText("Status: " + pedido.getStatusPedido().getDescricao());
        }
    }

    @FXML
    private void handleVoltar() throws AcessoNegadoException{
        SceneManager sceneManager = SceneManager.getInstance();
        sceneManager.trocarParaClienteDashboard();
    }

}
