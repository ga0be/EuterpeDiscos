package com.example.euterpediscos.Interfaces;

import com.example.euterpediscos.Exceptions.EntidadeNaoEncontradaException;
import com.example.euterpediscos.Exceptions.LoginExistenteException;
import com.example.euterpediscos.Negocio.Beans.Usuario;

public interface InterfaceUsuario {
    void salvar(Usuario usuario) throws LoginExistenteException;
    Usuario buscarPorId(int id) throws EntidadeNaoEncontradaException;
    Usuario buscarPorCpf(String cpf) throws EntidadeNaoEncontradaException;
    Usuario[] buscarTodos();
    Usuario[] buscarPorNome(String nome);
    void atualizar(Usuario usuario) throws EntidadeNaoEncontradaException;
    void remover(int id) throws EntidadeNaoEncontradaException;
    Usuario autenticar(String cpf, String senha);
    int getProximoId();
}
