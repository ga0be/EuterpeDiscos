package com.example.euterpediscos.Controllers;

import com.example.euterpediscos.Exceptions.AcessoNegadoException;
import com.example.euterpediscos.Negocio.Beans.Disco;
import com.example.euterpediscos.Negocio.Fachada ;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import com.example.euterpediscos.Controllers.*;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class SceneManager {

    private static SceneManager instance;
    private static Stage stage;


    private Scene loginScene;
    private Scene cadastroClienteScene;
    private Scene clienteDashboardScene;
    private Scene catalogoScene;
    private Scene carrinhoScene;
    private Scene finalizarCompraScene;
    private Scene meusPedidosScene;
    private Scene perfilClienteScene;
    private Scene funcionarioDashboardScene;
    private Scene gerenciarDiscosScene;
    private Scene formularioDiscoScene;
    private Scene gerenciarClientesScene;
    private Scene gerenciarPedidosScene;
    private Scene detalhesPedidoScene;
    private Scene pedidosClienteScene;
    private Scene relatoriosScene;


    private LoginController loginController;
    private CadastroClienteController cadastroClienteController;
    private ClienteDashboardController clienteDashboardController;
    private CatalogoController catalogoController;
    private CarrinhoController carrinhoController;
    private FinalizarCompraController finalizarCompraController;
    private MeusPedidosController meusPedidosController;
    private PerfilClienteController perfilClienteController;
    private FuncionarioDashboardController funcionarioDashboardController;
    private GerenciarDiscosController gerenciarDiscosController;
    private FormularioDiscoController formularioDiscoController;
    private GerenciarClientesController gerenciarClientesController;
    private GerenciarPedidosController gerenciarPedidosController;
    private DetalhesPedidoController detalhesPedidoController;
    private PedidosClienteController pedidosClienteController;

    private Map<String, Object> parametros = new HashMap<>();

    private SceneManager() {
        carregarTelas();
    }

    public static SceneManager getInstance() {
        if (instance == null) {
            instance = new SceneManager();
        }
        return instance;
    }

    public static void setStage(Stage stage) {
        SceneManager.stage = stage;
    }

    public static Stage getStage() {
        return stage;
    }


    public Scene getLoginScene() { return loginScene; }
    public Scene getCadastroClienteScene() { return cadastroClienteScene; }
    public Scene getClienteDashboardScene() { return clienteDashboardScene; }
    public Scene getCatalogoScene() { return catalogoScene; }
    public Scene getCarrinhoScene() { return carrinhoScene; }
    public Scene getFinalizarCompraScene() { return finalizarCompraScene; }
    public Scene getMeusPedidosScene() { return meusPedidosScene; }
    public Scene getPerfilClienteScene() { return perfilClienteScene; }
    public Scene getFuncionarioDashboardScene() { return funcionarioDashboardScene; }
    public Scene getGerenciarDiscosScene() { return gerenciarDiscosScene; }
    public Scene getFormularioDiscoScene() { return formularioDiscoScene; }
    public Scene getGerenciarClientesScene() { return gerenciarClientesScene; }
    public Scene getGerenciarPedidosScene() { return gerenciarPedidosScene; }
    public Scene getDetalhesPedidoScene() { return detalhesPedidoScene; }
    public Scene getPedidosClienteScene() { return pedidosClienteScene; }
    public Scene getRelatoriosScene() { return relatoriosScene; }


    public LoginController getLoginController() { return loginController; }
    public CadastroClienteController getCadastroClienteController() { return cadastroClienteController; }
    public ClienteDashboardController getClienteDashboardController() { return clienteDashboardController; }
    public CatalogoController getCatalogoController() { return catalogoController; }
    public CarrinhoController getCarrinhoController() { return carrinhoController; }
    public FinalizarCompraController getFinalizarCompraController() { return finalizarCompraController; }
    public MeusPedidosController getMeusPedidosController() { return meusPedidosController; }
    public PerfilClienteController getPerfilClienteController() { return perfilClienteController; }
    public FuncionarioDashboardController getFuncionarioDashboardController() { return funcionarioDashboardController; }
    public GerenciarDiscosController getGerenciarDiscosController() { return gerenciarDiscosController; }
    public FormularioDiscoController getFormularioDiscoController() { return formularioDiscoController; }
    public GerenciarClientesController getGerenciarClientesController() { return gerenciarClientesController; }
    public GerenciarPedidosController getGerenciarPedidosController() { return gerenciarPedidosController; }
    public DetalhesPedidoController getDetalhesPedidoController() { return detalhesPedidoController; }
    public PedidosClienteController getPedidosClienteController() { return pedidosClienteController; }
    //public RelatoriosController getRelatoriosController() { return relatoriosController; }


    public void setParametro(String key, Object value) {
        parametros.put(key, value);
    }

    public Object getParametro(String key) {
        return parametros.get(key);
    }

    public void limparParametros() {
        parametros.clear();
    }


    private void carregarTelas() {
        try {
            FXMLLoader loader = null;


            loader = new FXMLLoader(getClass().getResource("/com/example/euterpediscos/Login.fxml"));
            loginScene = new Scene(loader.load());
            loginController = loader.getController();
            loginScene.getStylesheets().add(getClass().getResource("/com/example/euterpediscos/css/styles.css").toExternalForm());


            loader = new FXMLLoader(getClass().getResource("/com/example/euterpediscos/CadastroCliente.fxml"));
            cadastroClienteScene = new Scene(loader.load());
            cadastroClienteController = loader.getController();
            cadastroClienteScene.getStylesheets().add(getClass().getResource("/com/example/euterpediscos/css/styles.css").toExternalForm());


            loader = new FXMLLoader(getClass().getResource("/com/example/euterpediscos/ClienteDashboard.fxml"));
            clienteDashboardScene = new Scene(loader.load());
            clienteDashboardController = loader.getController();
            clienteDashboardScene.getStylesheets().add(getClass().getResource("/com/example/euterpediscos/css/styles.css").toExternalForm());


            loader = new FXMLLoader(getClass().getResource("/com/example/euterpediscos/Catalogo.fxml"));
            catalogoScene = new Scene(loader.load());
            catalogoController = loader.getController();
            catalogoScene.getStylesheets().add(getClass().getResource("/com/example/euterpediscos/css/styles.css").toExternalForm());


            loader = new FXMLLoader(getClass().getResource("/com/example/euterpediscos/fxml/Carrinho.fxml"));
            carrinhoScene = new Scene(loader.load());
            carrinhoController = loader.getController();
            carrinhoScene.getStylesheets().add(getClass().getResource("/com/example/euterpediscos/css/styles.css").toExternalForm());


            loader = new FXMLLoader(getClass().getResource("/com/example/euterpediscos/fxml/FinalizarCompra.fxml"));
            finalizarCompraScene = new Scene(loader.load());
            finalizarCompraController = loader.getController();
            finalizarCompraScene.getStylesheets().add(getClass().getResource("/com/example/euterpediscos/css/styles.css").toExternalForm());


            loader = new FXMLLoader(getClass().getResource("/com/example/euterpediscos/fxml/MeusPedidos.fxml"));
            meusPedidosScene = new Scene(loader.load());
            meusPedidosController = loader.getController();
            meusPedidosScene.getStylesheets().add(getClass().getResource("/com/example/euterpediscos/css/styles.css").toExternalForm());


            loader = new FXMLLoader(getClass().getResource("/com/example/euterpediscos/fxml/PerfilCliente.fxml"));
            perfilClienteScene = new Scene(loader.load());
            perfilClienteController = loader.getController();
            perfilClienteScene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());


            loader = new FXMLLoader(getClass().getResource("/com/example/euterpediscos/fxml/FuncionarioDashboard.fxml"));
            funcionarioDashboardScene = new Scene(loader.load());
            funcionarioDashboardController = loader.getController();
            funcionarioDashboardScene.getStylesheets().add(getClass().getResource("/com/example/euterpediscos/css/styles.css").toExternalForm());


            loader = new FXMLLoader(getClass().getResource("/com/example/euterpediscos/fxml/GerenciarDiscos.fxml"));
            gerenciarDiscosScene = new Scene(loader.load());
            gerenciarDiscosController = loader.getController();
            gerenciarDiscosScene.getStylesheets().add(getClass().getResource("/com/example/euterpediscos/css/styles.css").toExternalForm());


            loader = new FXMLLoader(getClass().getResource("/com/example/euterpediscos/fxml/FormularioDisco.fxml"));
            formularioDiscoScene = new Scene(loader.load());
            formularioDiscoController = loader.getController();
            formularioDiscoScene.getStylesheets().add(getClass().getResource("/com/example/euterpediscos/css/styles.css").toExternalForm());


            loader = new FXMLLoader(getClass().getResource("/com/example/euterpediscos/fxml/GerenciarClientes.fxml"));
            gerenciarClientesScene = new Scene(loader.load());
            gerenciarClientesController = loader.getController();
            gerenciarClientesScene.getStylesheets().add(getClass().getResource("/com/example/euterpediscos/css/styles.css").toExternalForm());


            loader = new FXMLLoader(getClass().getResource("/com/example/euterpediscos/fxml/GerenciarPedidos.fxml"));
            gerenciarPedidosScene = new Scene(loader.load());
            gerenciarPedidosController = loader.getController();
            gerenciarPedidosScene.getStylesheets().add(getClass().getResource("/com/example/euterpediscos/css/styles.css").toExternalForm());


            loader = new FXMLLoader(getClass().getResource("/com/example/euterpediscos/fxml/DetalhesPedido.fxml"));
            detalhesPedidoScene = new Scene(loader.load());
            detalhesPedidoController = loader.getController();
            detalhesPedidoScene.getStylesheets().add(getClass().getResource("/com/example/euterpediscos/css/styles.css").toExternalForm());


            loader = new FXMLLoader(getClass().getResource("/com/example/euterpediscos/fxml/PedidosCliente.fxml"));
            pedidosClienteScene = new Scene(loader.load());
            pedidosClienteController = loader.getController();
            pedidosClienteScene.getStylesheets().add(getClass().getResource("/com/example/euterpediscos/css/styles.css").toExternalForm());


            loader = new FXMLLoader(getClass().getResource("/com/example/euterpediscos/fxml/Relatorios.fxml"));
            relatoriosScene = new Scene(loader.load());
            //relatoriosController = loader.getController();
            relatoriosScene.getStylesheets().add(getClass().getResource("/com/example/euterpediscos/css/styles.css").toExternalForm());

        } catch (IOException e) {
            System.err.println("Erro ao carregar telas: " + e.getMessage());
            e.printStackTrace();
        }
    }



    public void trocarParaLogin() {
        stage.setScene(loginScene);
        stage.setTitle("EuterpeDiscos - Login");
        stage.setResizable(false);
        if (loginController != null) {
            loginController.atualizarDados();
        }
    }

    public void trocarParaCadastroCliente() {
        stage.setScene(cadastroClienteScene);
        stage.setTitle("Loja de Discos - Cadastro");
        stage.setResizable(false);
        if (cadastroClienteController != null) {
            cadastroClienteController.limparCampos();
        }
    }

    public void trocarParaClienteDashboard() throws AcessoNegadoException{
        stage.setScene(clienteDashboardScene);
        stage.setTitle("Loja de Discos - Dashboard");
        stage.setResizable(true);

        if (clienteDashboardController != null) {
            clienteDashboardController.atualizarDados();
        }
    }

    public void trocarParaCatalogo() {
        stage.setScene(catalogoScene);
        stage.setTitle("Loja de Discos - Catálogo");
        stage.setResizable(true);

        if (catalogoController != null) {
            catalogoController.atualizarDados();
        }
    }

    public void trocarParaCarrinho() {
        stage.setScene(carrinhoScene);
        stage.setTitle("Loja de Discos - Carrinho");
        stage.setResizable(true);

        if (carrinhoController != null) {
            carrinhoController.atualizarDados();
        }
    }

    public void trocarParaFinalizarCompra() throws AcessoNegadoException {
        stage.setScene(finalizarCompraScene);
        stage.setTitle("Loja de Discos - Compra Finalizada");
        stage.setResizable(true);

        if (finalizarCompraController != null) {
            finalizarCompraController.atualizarDados();
        }
    }

    public void trocarParaMeusPedidos() {
        stage.setScene(meusPedidosScene);
        stage.setTitle("Loja de Discos - Meus Pedidos");
        stage.setResizable(true);

        if (meusPedidosController != null) {
            meusPedidosController.atualizarDados();
        }
    }

    public void trocarParaPerfilCliente() {
        stage.setScene(perfilClienteScene);
        stage.setTitle("Loja de Discos - Meu Perfil");
        stage.setResizable(true);

        if (perfilClienteController != null) {
            perfilClienteController.atualizarDados();
        }
    }

    public void trocarParaFuncionarioDashboard() {
        stage.setScene(funcionarioDashboardScene);
        stage.setTitle("Loja de Discos - Painel Administrativo");
        stage.setResizable(true);

        if (funcionarioDashboardController != null) {
            funcionarioDashboardController.atualizarDados();
        }
    }

    public void trocarParaGerenciarDiscos() {
        stage.setScene(gerenciarDiscosScene);
        stage.setTitle("Loja de Discos - Gerenciar Discos");
        stage.setResizable(true);

        if (gerenciarDiscosController != null) {
            gerenciarDiscosController.atualizarDados();
        }
    }

    public void trocarParaFormularioDisco() {
        stage.setScene(formularioDiscoScene);
        stage.setTitle("Loja de Discos - Formulário Disco");
        stage.setResizable(true);

        if (formularioDiscoController != null) {
            formularioDiscoController.limparCampos();
        }
    }

    public void trocarParaFormularioDiscoEdicao(Disco disco) {
        setParametro("discoEditando", disco);
        stage.setScene(formularioDiscoScene);
        stage.setTitle("Loja de Discos - Editar Disco");
        stage.setResizable(true);

        if (formularioDiscoController != null) {
            formularioDiscoController.carregarDiscoParaEdicao(disco);
        }
    }

    public void trocarParaGerenciarClientes() {
        stage.setScene(gerenciarClientesScene);
        stage.setTitle("Loja de Discos - Gerenciar Clientes");
        stage.setResizable(true);

        if (gerenciarClientesController != null) {
            gerenciarClientesController.atualizarDados();
        }
    }

    public void trocarParaGerenciarPedidos() {
        stage.setScene(gerenciarPedidosScene);
        stage.setTitle("Loja de Discos - Gerenciar Pedidos");
        stage.setResizable(true);

        if (gerenciarPedidosController != null) {
            gerenciarPedidosController.atualizarDados();
        }
    }

    public void trocarParaDetalhesPedido(int idPedido) {
        setParametro("idPedido", idPedido);
        stage.setScene(detalhesPedidoScene);
        stage.setTitle("Loja de Discos - Detalhes do Pedido");
        stage.setResizable(true);


        if (detalhesPedidoController != null) {
            detalhesPedidoController.carregarDetalhes(idPedido);
        }
    }

    public void trocarParaPedidosCliente(int idCliente) {
        setParametro("idCliente", idCliente);
        stage.setScene(pedidosClienteScene);
        stage.setTitle("Loja de Discos - Pedidos do Cliente");
        stage.setResizable(true);

        if (pedidosClienteController != null) {
            pedidosClienteController.carregarPedidos(idCliente);
        }
    }


}
