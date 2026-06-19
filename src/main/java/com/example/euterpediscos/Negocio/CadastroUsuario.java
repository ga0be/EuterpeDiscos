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

            Usuario[] usuarios = usuarioRep.buscarTodos();
            for (Usuario u : usuarios) {
                if (u.isFunc()) {
                    return;
                }
            }


            Funcionario admin = new Funcionario(
                    "Administrador",
                    "admin123",
                    "000",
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

    public void criarClientesPadrao() {
        try {

            Usuario[] existentes = usuarioRep.buscarTodos();
            int countClientes = 0;
            for (Usuario u : existentes) {
                if (!u.isFunc()) {
                    countClientes++;
                }
            }

            if (countClientes > 0) {
                return;
            }


            Cliente cliente1 = new Cliente(
                    "Gabriel",
                    "123456",
                    "12345678910",
                    "gabriel@email.com",
                    "Rua das Casas"
            );
            usuarioRep.salvar(cliente1);

            // 2. Clara
            Cliente cliente2 = new Cliente(
                    "Clara",
                    "654321",
                    "12345678911",
                    "clara@email.com",
                    "Rua das Arvores"
            );
            usuarioRep.salvar(cliente2);

            // 3. Leticia
            Cliente cliente3 = new Cliente(
                    "Leticia",
                    "senha123",
                    "12345678912",
                    "leticia@email.com",
                    "Rua do MarP"
            );
            usuarioRep.salvar(cliente3);

            System.out.println("Clientes padrão criados com sucesso!");

        } catch (LoginExistenteException e) {
            System.err.println("Erro ao criar clientes padrão: " + e.getMessage());
        }
    }

    // Funcionário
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
