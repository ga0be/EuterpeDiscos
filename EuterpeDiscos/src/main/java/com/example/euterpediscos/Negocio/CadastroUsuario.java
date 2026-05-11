package com.example.euterpediscos.Negocio;

import com.example.euterpediscos.Dados.UsuarioRep;
import com.example.euterpediscos.Exceptions.AcessoNegadoException;
import com.example.euterpediscos.Exceptions.EntidadeNaoEncontradaException;
import com.example.euterpediscos.Exceptions.LoginExistenteException;
import com.example.euterpediscos.Interfaces.InterfaceUsuario;
import com.example.euterpediscos.Negocio.Beans.Cliente;
import com.example.euterpediscos.Negocio.Beans.Funcionario;
import com.example.euterpediscos.Negocio.Beans.Usuario;

import java.time.LocalDate;

public class CadastroUsuario {
    private InterfaceUsuario usuarioRep;

    public CadastroUsuario() {
        this.usuarioRep = UsuarioRep.getInstance();
    }

    // Cliente
    public void cadastrarCliente(String nome, String senha, String cpf, String email, String endereco)
            throws LoginExistenteException {
        Cliente cliente = new Cliente(nome, senha, cpf, email, endereco);
        usuarioRep.salvar(cliente);
    }

    public void criarAdminPadrao() {
        try {
            // Verifica se já existe algum funcionário
            Usuario[] usuarios = usuarioRep.buscarTodos();
            for (Usuario u : usuarios) {
                if (u.isFunc()) {
                    return;
                }
            }

            // Cria admin padrão com LocalDate.now()
            Funcionario admin = new Funcionario(
                    "Administrador",
                    "admin123",
                    "000.000.000-00",
                    "admin@lojadiscos.com",
                    "Sede",
                    "adm",
                    LocalDate.now()
            );
            usuarioRep.salvar(admin);
            System.out.println("Administrador padrao criado com sucesso!");
        } catch (LoginExistenteException e) {
            System.out.println("Erro ao criar admin padrao: " + e.getMessage());
        }
    }

    // Funcionário (apenas admin pode cadastrar)
    public void cadastrarFuncionario(String nome, String senha, String cpf, String email,
                                     String endereco, String cargo, LocalDate dataContratacao,
                                     Usuario adminLogado)
            throws LoginExistenteException, AcessoNegadoException {

        if (adminLogado == null || !adminLogado.isFunc()) {
            throw new AcessoNegadoException("Apenas funcionários podem cadastrar novos funcionários");
        }

        Funcionario funcionario = new Funcionario(nome, senha, cpf, email, endereco, cargo, dataContratacao);
        usuarioRep.salvar(funcionario);
    }

    public Usuario autenticar(String cpf, String senha) {
        return usuarioRep.autenticar(cpf, senha);
    }

    public Usuario buscarPorId(int id) throws EntidadeNaoEncontradaException {
        return usuarioRep.buscarPorId(id);
    }

    public Usuario buscarPorCpf(String cpf) throws EntidadeNaoEncontradaException {
        return usuarioRep.buscarPorCpf(cpf);
    }

    public Usuario[] buscarPorNome(String nome) {
        return usuarioRep.buscarPorNome(nome);
    }

    public Usuario[] listarTodos() {
        return usuarioRep.buscarTodos();
    }

    public void atualizarUsuario(int id, String nome, String senha, String email, String endereco)
            throws EntidadeNaoEncontradaException {
        Usuario usuario = usuarioRep.buscarPorId(id);
        usuario.setNome(nome);
        usuario.setSenha(senha);
        usuario.setEmail(email);
        usuario.setEndereco(endereco);
        usuarioRep.atualizar(usuario);
    }

    public void removerUsuario(int id) throws EntidadeNaoEncontradaException {
        usuarioRep.remover(id);
    }
}
