package com.example.euterpediscos.Negocio;

import com.example.euterpediscos.Exceptions.*;
import com.example.euterpediscos.Negocio.Beans.Disco;
import com.example.euterpediscos.Negocio.Beans.Enums.Formato;
import com.example.euterpediscos.Negocio.Beans.Enums.Generos;
import com.example.euterpediscos.Negocio.Beans.Enums.Pagamento;
import com.example.euterpediscos.Negocio.Beans.Enums.StatusPedido;
import com.example.euterpediscos.Negocio.Beans.Pedido;
import com.example.euterpediscos.Negocio.Beans.Usuario;

import java.time.LocalDate;

public class Fachada {

    private static Fachada instance;
    private CadastroDisco cadastroDisco;
    private CadastroUsuario cadastroUsuario;
    private CadastroPedido cadastroPedido;
    private Usuario usuarioLogado;
    private Pedido carrinhoAtual;

    private Fachada() {
        this.cadastroDisco = new CadastroDisco();
        this.cadastroUsuario = new CadastroUsuario();
        this.cadastroPedido = new CadastroPedido(cadastroDisco);
        cadastroUsuario.criarAdminPadrao();
    }

    public static Fachada getInstance() {
        if (instance == null) {
            instance = new Fachada();
        }
        return instance;
    }


    public boolean login(String cpf, String senha) {
        usuarioLogado = cadastroUsuario.autenticar(cpf, senha);
        if (usuarioLogado != null) {
            System.out.println("Bem-vindo, " + usuarioLogado.getNome() + "!");

            // Verifica se há um pedido pendente para este cliente
            carrinhoAtual = null;
            Pedido[] pedidos = cadastroPedido.listarPedidosPorCliente(usuarioLogado.getIdconta());
            for (Pedido p : pedidos) {
                if (p.getStatusPedido() == StatusPedido.PENDENTE) {
                    carrinhoAtual = p;
                    break;
                }
            }

            // Se não houver pedido pendente, cria um novo carrinho
            if (carrinhoAtual == null) {
                carrinhoAtual = cadastroPedido.criarPedido(usuarioLogado.getIdconta(), Pagamento.PENDENTE);
            }
        }
        return usuarioLogado != null;
    }

    public void logout() {
        usuarioLogado = null;
        carrinhoAtual = null;
        System.out.println("Logout realizado com sucesso!");
    }

    public Pedido getCarrinhoAtual() {
        return carrinhoAtual;
    }

    public void adicionarAoCarrinho(int idDisco, int quantidade)
            throws EntidadeNaoEncontradaException, EstoqueInsuficienteException,
            PedidoInvalidoException, AcessoNegadoException {

        verificarUsuarioLogado();

        if (carrinhoAtual == null) {
            throw new AcessoNegadoException("Carrinho não inicializado. Faça login novamente.");
        }

        // Verifica se o pedido ainda está pendente
        if (carrinhoAtual.getStatusPedido() != StatusPedido.PENDENTE) {
            // Cria um novo carrinho
            carrinhoAtual = cadastroPedido.criarPedido(usuarioLogado.getIdconta(), Pagamento.PENDENTE);
        }

        // Adiciona item ao carrinho
        cadastroPedido.adicionarItem(carrinhoAtual.getIdPedido(), idDisco, quantidade);

        // Atualiza o carrinho
        carrinhoAtual = cadastroPedido.consultarPedido(carrinhoAtual.getIdPedido());
    }

    public void removerItemDoCarrinho(int indice)
            throws EntidadeNaoEncontradaException, PedidoInvalidoException, AcessoNegadoException {

        verificarUsuarioLogado();

        if (carrinhoAtual == null) {
            throw new AcessoNegadoException("Carrinho vazio.");
        }

        cadastroPedido.removerItem(carrinhoAtual.getIdPedido(), indice);
        carrinhoAtual = cadastroPedido.consultarPedido(carrinhoAtual.getIdPedido());
    }

    public void limparCarrinho() throws EntidadeNaoEncontradaException, AcessoNegadoException {
        verificarUsuarioLogado();

        if (carrinhoAtual == null) {
            return;
        }

        // Cancela o pedido pendente atual
        try {
            cadastroPedido.cancelarPedido(carrinhoAtual.getIdPedido());
        } catch (PedidoInvalidoException e) {
            // Se não puder cancelar, cria um novo
        }

        // Cria um novo carrinho vazio
        carrinhoAtual = cadastroPedido.criarPedido(usuarioLogado.getIdconta(), Pagamento.PENDENTE);
    }

    public void finalizarCompraComPagamento(Pagamento pagamento)
            throws EntidadeNaoEncontradaException, PedidoInvalidoException,
            EstoqueInsuficienteException, AcessoNegadoException {

        verificarUsuarioLogado();

        if (carrinhoAtual == null || carrinhoAtual.getQtdItem() == 0) {
            throw new PedidoInvalidoException("Carrinho vazio. Adicione itens antes de finalizar.");
        }

        // Atualiza a forma de pagamento
        carrinhoAtual.setPagamento(pagamento);
        cadastroPedido.atualizarPedido(carrinhoAtual);

        // Finaliza o pedido
        cadastroPedido.finalizarPedido(carrinhoAtual.getIdPedido());

        // Recupera o pedido finalizado
        carrinhoAtual = cadastroPedido.consultarPedido(carrinhoAtual.getIdPedido());

        // Cria um novo carrinho vazio para futuras compras
        carrinhoAtual = cadastroPedido.criarPedido(usuarioLogado.getIdconta(), Pagamento.PENDENTE);
    }

    public Usuario getUsuarioLogado() {
        return usuarioLogado;
    }

    public boolean isFuncionarioLogado() {
        return usuarioLogado != null && usuarioLogado.isFunc();
    }

    // ========== CLIENTES ==========
    public void cadastrarCliente(String nome, String senha, String cpf, String email, String endereco)
            throws LoginExistenteException {
        cadastroUsuario.cadastrarCliente(nome, senha, cpf, email, endereco);
    }

    public Usuario[] listarTodosClientes() throws AcessoNegadoException {


        verificarFuncionario();

        Usuario[] todos = cadastroUsuario.listarTodos();
        int count = 0;

        // Conta quantos são clientes
        for (Usuario u : todos) {
            if (!u.isFunc()) {
                count++;
            }
        }

        // Cria array apenas com clientes
        Usuario[] clientes = new Usuario[count];
        int index = 0;
        for (Usuario u : todos) {
            if (!u.isFunc()) {
                clientes[index++] = u;
            }
        }

        return clientes;
    }

    // ========== FUNCIONÁRIOS ==========
    public void cadastrarFuncionario(String nome, String senha, String cpf, String email,
                                     String endereco, String cargo, LocalDate dataContratacao)
            throws LoginExistenteException, AcessoNegadoException {
        verificarFuncionario();
        cadastroUsuario.cadastrarFuncionario(nome, senha, cpf, email, endereco, cargo, dataContratacao, usuarioLogado);
    }

    // ========== DISCOS ==========
    public void cadastrarDisco(String nome, String artista, Generos genero, String ano,
                               Formato formato, int qtd, double precoVenda, double precoCusto)
            throws AcessoNegadoException {
        verificarFuncionario();
        cadastroDisco.cadastrarDisco(nome, artista, genero, ano, formato, qtd, precoVenda, precoCusto);
    }

    public Disco consultarDiscoPorId(int id) throws EntidadeNaoEncontradaException {
        return cadastroDisco.consultarPorId(id);
    }

    public Disco consultarDiscoPorNome(String nome) throws EntidadeNaoEncontradaException {
        return cadastroDisco.consultarPorNome(nome);
    }

    public Disco[] consultarDiscosPorArtista(String artista) {
        return cadastroDisco.consultarPorArtista(artista);
    }

    public Disco[] consultarDiscosPorGenero(Generos genero) {
        return cadastroDisco.consultarPorGenero(genero);
    }

    public Disco[] listarTodosDiscos() {
        return cadastroDisco.listarTodos();
    }

    public void atualizarDisco(int id, String nome, String artista, Generos genero,
                               String ano, Formato formato, int qtd,
                               double precoVenda, double precoCusto)
            throws EntidadeNaoEncontradaException, AcessoNegadoException {
        verificarFuncionario();
        cadastroDisco.atualizarDisco(id, nome, artista, genero, ano, formato, qtd, precoVenda, precoCusto);
    }

    public void removerDisco(int id) throws EntidadeNaoEncontradaException, AcessoNegadoException {
        verificarFuncionario();
        cadastroDisco.removerDisco(id);
    }

    // ========== PEDIDOS ==========
    public Pedido criarPedido(Pagamento pagamento) throws AcessoNegadoException {
        verificarUsuarioLogado();
        return cadastroPedido.criarPedido(usuarioLogado.getIdconta(), pagamento);
    }

    public void adicionarItemAoCarrinho(int idPedido, int idDisco, int quantidade)
            throws EntidadeNaoEncontradaException, EstoqueInsuficienteException,
            PedidoInvalidoException, AcessoNegadoException {
        verificarUsuarioLogado();
        cadastroPedido.adicionarItem(idPedido, idDisco, quantidade);
    }

    public void removerItemDoCarrinho(int idPedido, int indice)
            throws EntidadeNaoEncontradaException, PedidoInvalidoException, AcessoNegadoException {
        verificarUsuarioLogado();
        cadastroPedido.removerItem(idPedido, indice);
    }

    public void finalizarCompra(int idPedido)
            throws EntidadeNaoEncontradaException, PedidoInvalidoException,
            EstoqueInsuficienteException, AcessoNegadoException {
        verificarUsuarioLogado();
        cadastroPedido.finalizarPedido(idPedido);
    }

    public void cancelarPedido(int idPedido)
            throws EntidadeNaoEncontradaException, PedidoInvalidoException, AcessoNegadoException {
        verificarUsuarioLogado();
        cadastroPedido.cancelarPedido(idPedido);
    }

    public Pedido consultarPedido(int idPedido)
            throws EntidadeNaoEncontradaException, AcessoNegadoException {
        verificarUsuarioLogado();
        Pedido pedido = cadastroPedido.consultarPedido(idPedido);

        // Verifica se o usuário tem permissão para ver o pedido
        if (!isFuncionarioLogado() && pedido.getIdCliente() != usuarioLogado.getIdconta()) {
            throw new AcessoNegadoException("Você só pode consultar seus próprios pedidos");
        }
        return pedido;
    }

    public Pedido[] listarMeusPedidos() throws AcessoNegadoException {
        verificarUsuarioLogado();
        return cadastroPedido.listarPedidosPorCliente(usuarioLogado.getIdconta());
    }

    public Pedido[] listarPedidosPorCliente(int idCliente) throws AcessoNegadoException {
        verificarFuncionario();
        return cadastroPedido.listarPedidosPorCliente(idCliente);
    }

    public Pedido[] listarPedidosPorStatus(StatusPedido status) throws AcessoNegadoException {
        verificarFuncionario();
        return cadastroPedido.listarPedidosPorStatus(status);
    }

    public Pedido[] listarTodosPedidos() throws AcessoNegadoException {
        verificarFuncionario();
        return cadastroPedido.listarTodosPedidos();
    }

    // ========== MÉTODOS PRIVADOS ==========
    private void verificarUsuarioLogado() throws AcessoNegadoException {
        if (usuarioLogado == null) {
            throw new AcessoNegadoException("É necessário estar logado para realizar esta operação");
        }
    }

    private void verificarFuncionario() throws AcessoNegadoException {
        if (usuarioLogado == null || !usuarioLogado.isFunc()) {
            throw new AcessoNegadoException("Apenas funcionários podem realizar esta operação");
        }
    }

    public Usuario consultarUsuarioPorId(int id) throws EntidadeNaoEncontradaException {
        return cadastroUsuario.buscarPorId(id);
    }

    public Usuario consultarUsuarioPorCpf(String cpf) throws EntidadeNaoEncontradaException, AcessoNegadoException {
        verificarFuncionario();
        return cadastroUsuario.buscarPorCpf(cpf);
    }

    public Usuario[] buscarUsuarioPorNome(String nome) throws AcessoNegadoException {
        verificarFuncionario();
        return cadastroUsuario.buscarPorNome(nome);
    }

    public void removerUsuario(int id) throws EntidadeNaoEncontradaException, AcessoNegadoException {
        verificarFuncionario();
        cadastroUsuario.removerUsuario(id);
    }

    public void atualizarUsuario(int id, String nome, String senha, String email, String endereco)
            throws EntidadeNaoEncontradaException, AcessoNegadoException {
        verificarUsuarioLogado();
        cadastroUsuario.atualizarUsuario(id, nome, senha, email, endereco);
    }
}
