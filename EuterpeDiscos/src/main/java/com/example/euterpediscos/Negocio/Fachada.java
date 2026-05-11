package com.example.euterpediscos.Negocio;

import com.example.euterpediscos.Exceptions.*;
import com.example.euterpediscos.Negocio.Beans.Disco;
import com.example.euterpediscos.Negocio.Beans.Enums.Formato;
import com.example.euterpediscos.Negocio.Beans.Enums.Generos;
import com.example.euterpediscos.Negocio.Beans.Enums.Pagamento;
import com.example.euterpediscos.Negocio.Beans.Pedido;
import com.example.euterpediscos.Negocio.Beans.Usuario;

import java.time.LocalDate;

public class Fachada {

    private static Fachada instance;
    private CadastroDisco cadastroDisco;
    private CadastroUsuario cadastroUsuario;
    private CadastroPedido cadastroPedido;
    private Usuario usuarioLogado;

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

    // ========== AUTENTICAÇÃO ==========
    public boolean login(String cpf, String senha) {
        usuarioLogado = cadastroUsuario.autenticar(cpf, senha);
        return usuarioLogado != null;
    }

    public void logout() {
        usuarioLogado = null;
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

    // ========== FUNCIONÁRIOS (apenas admin pode cadastrar) ==========
    public void cadastrarFuncionario(String nome, String senha, String cpf, String email,
                                     String endereco, String cargo, LocalDate dataContratacao)
            throws LoginExistenteException, AcessoNegadoException {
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
}
