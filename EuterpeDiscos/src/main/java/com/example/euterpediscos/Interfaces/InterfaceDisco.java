package com.example.euterpediscos.Interfaces;

import com.example.euterpediscos.Exceptions.EntidadeNaoEncontradaException;
import com.example.euterpediscos.Exceptions.EstoqueInsuficienteException;
import com.example.euterpediscos.Negocio.Beans.Disco;
import com.example.euterpediscos.Negocio.Beans.Enums.Formato;
import com.example.euterpediscos.Negocio.Beans.Enums.Generos;

public interface InterfaceDisco {

    void salvar(Disco disco);
    Disco buscarPorId(int id) throws EntidadeNaoEncontradaException;
    Disco buscarPorNome(String nome) throws EntidadeNaoEncontradaException;
    Disco[] buscarTodos();
    Disco[] buscarPorArtista(String artista);
    Disco[] buscarPorGenero(Generos genero);
    Disco[] buscarPorFormato(Formato formato);
    void atualizar(Disco disco) throws EntidadeNaoEncontradaException;
    void remover(int id) throws EntidadeNaoEncontradaException;
    void baixarEstoque(int id, int quantidade) throws EntidadeNaoEncontradaException, EstoqueInsuficienteException;
    boolean existeEstoque(int id, int quantidade) throws EntidadeNaoEncontradaException;
    int getProximoId();
}
