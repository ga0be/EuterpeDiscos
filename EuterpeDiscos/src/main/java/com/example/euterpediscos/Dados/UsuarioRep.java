package com.example.euterpediscos.Dados;

import com.example.euterpediscos.Exceptions.EntidadeNaoEncontradaException;
import com.example.euterpediscos.Exceptions.LoginExistenteException;
import com.example.euterpediscos.Exceptions.RepositoryException;
import com.example.euterpediscos.Interfaces.InterfaceUsuario;
import com.example.euterpediscos.Negocio.Beans.Usuario;

public class UsuarioRep implements InterfaceUsuario {

    private static UsuarioRep instance;
    private Usuario[] usuarios;
    private int tamanho;
    private static final int CAPACIDADE = 200;

    private UsuarioRep() {
        this.usuarios = new Usuario[CAPACIDADE];
        this.tamanho = 0;
    }

    public static UsuarioRep getInstance() {
        if (instance == null) {
            instance = new UsuarioRep();
        }
        return instance;
    }

    @Override
    public void salvar(Usuario usuario) throws LoginExistenteException {
        if (tamanho < CAPACIDADE) {
            // Verifica se CPF já existe
            try {
                buscarPorCpf(usuario.getCpf());
                throw new LoginExistenteException("CPF " + usuario.getCpf() + " já cadastrado");
            } catch (EntidadeNaoEncontradaException e) {
                // CPF não existe, pode cadastrar
            }

            usuario.setIdconta(getProximoId());
            usuarios[tamanho] = usuario;
            tamanho++;
        } else {
            throw new RepositoryException("Limite do repositório atingido!");
        }
    }

    @Override
    public Usuario buscarPorId(int id) throws EntidadeNaoEncontradaException {
        for (int i = 0; i < tamanho; i++) {
            if (usuarios[i].getIdconta() == id) {
                return usuarios[i];
            }
        }
        throw new EntidadeNaoEncontradaException("Usuário com ID " + id + " não encontrado");
    }

    @Override
    public Usuario buscarPorCpf(String cpf) throws EntidadeNaoEncontradaException {
        for (int i = 0; i < tamanho; i++) {
            if (usuarios[i].getCpf().equals(cpf)) {
                return usuarios[i];
            }
        }
        throw new EntidadeNaoEncontradaException("Usuário com CPF " + cpf + " não encontrado");
    }

    @Override
    public Usuario[] buscarTodos() {
        Usuario[] resultado = new Usuario[tamanho];
        for (int i = 0; i < tamanho; i++) {
            resultado[i] = usuarios[i];
        }
        return resultado;
    }

    @Override
    public Usuario[] buscarPorNome(String nome) {
        int count = 0;
        for (int i = 0; i < tamanho; i++) {
            if (usuarios[i].getNome().toLowerCase().contains(nome.toLowerCase())) {
                count++;
            }
        }

        Usuario[] resultado = new Usuario[count];
        int index = 0;
        for (int i = 0; i < tamanho; i++) {
            if (usuarios[i].getNome().toLowerCase().contains(nome.toLowerCase())) {
                resultado[index++] = usuarios[i];
            }
        }
        return resultado;
    }

    @Override
    public void atualizar(Usuario usuarioAtualizado) throws EntidadeNaoEncontradaException {
        for (int i = 0; i < tamanho; i++) {
            if (usuarios[i].getIdconta() == usuarioAtualizado.getIdconta()) {
                usuarios[i] = usuarioAtualizado;
                return;
            }
        }
        throw new EntidadeNaoEncontradaException("Usuário não encontrado para atualização");
    }

    @Override
    public void remover(int id) throws EntidadeNaoEncontradaException {
        int posicao = -1;
        for (int i = 0; i < tamanho; i++) {
            if (usuarios[i].getIdconta() == id) {
                posicao = i;
                break;
            }
        }

        if (posicao == -1) {
            throw new EntidadeNaoEncontradaException("Usuário com ID " + id + " não encontrado para remoção");
        }

        for (int i = posicao; i < tamanho - 1; i++) {
            usuarios[i] = usuarios[i + 1];
        }
        usuarios[tamanho - 1] = null;
        tamanho--;
    }

    @Override
    public Usuario autenticar(String cpf, String senha) {
        for (int i = 0; i < tamanho; i++) {
            if (usuarios[i].autenticar(cpf, senha)) {
                return usuarios[i];
            }
        }
        return null;
    }

    @Override
    public int getProximoId() {
        int maxId = 0;
        for (int i = 0; i < tamanho; i++) {
            if (usuarios[i].getIdconta() > maxId) {
                maxId = usuarios[i].getIdconta();
            }
        }
        return maxId + 1;
    }
}
