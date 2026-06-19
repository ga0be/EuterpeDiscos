package com.example.euterpediscos.Negocio;

import com.example.euterpediscos.Dados.DiscoRep;
import com.example.euterpediscos.Exceptions.EntidadeNaoEncontradaException;
import com.example.euterpediscos.Exceptions.EstoqueInsuficienteException;
import com.example.euterpediscos.Interfaces.InterfaceDisco;
import com.example.euterpediscos.Negocio.Beans.Disco;
import com.example.euterpediscos.Negocio.Beans.Enums.Formato;
import com.example.euterpediscos.Negocio.Beans.Enums.Generos;

public class CadastroDisco {

    private InterfaceDisco discoRep;

    public CadastroDisco() {
        this.discoRep = DiscoRep.getInstance();
    }

    public void cadastrarDisco(String nome, String artista, Generos genero, String ano,
                               Formato formato, int qtd, double precoVenda, double precoCusto) {
        Disco disco = new Disco(nome, artista, genero, ano, formato, qtd, precoVenda, precoCusto);
        discoRep.salvar(disco);
    }

    public void criarDiscosPadrao() {
        try {

            Disco[] existentes = discoRep.buscarTodos();
            if (existentes.length > 0) {
                return;
            }


            cadastrarDisco(
                    "Prato e Faca",
                    "Maria Christina Ferreira",
                    Generos.SAMBA,
                    "1976",
                    Formato.VINIL,
                    5,
                    89.90,
                    45.00
            );


            cadastrarDisco(
                    "Camaleão",
                    "Edu Lobo",
                    Generos.MPB,
                    "1973",
                    Formato.CD,
                    4,
                    79.90,
                    40.00
            );


            cadastrarDisco(
                    "Blood on the Tracks",
                    "Bob Dylan",
                    Generos.ROCK,
                    "1975",
                    Formato.DIGITAL,
                    10,
                    99.90,
                    50.00
            );

            System.out.println("Discos padrão criados com sucesso!");

        } catch (Exception e) {
            System.err.println("Erro ao criar discos padrão: " + e.getMessage());
        }
    }

    public Disco consultarPorId(int id) throws EntidadeNaoEncontradaException {
        return discoRep.buscarPorId(id);
    }

    public Disco consultarPorNome(String nome) throws EntidadeNaoEncontradaException {
        return discoRep.buscarPorNome(nome);
    }

    public Disco[] consultarPorArtista(String artista) {
        return discoRep.buscarPorArtista(artista);
    }

    public Disco[] consultarPorGenero(Generos genero) {
        return discoRep.buscarPorGenero(genero);
    }

    public Disco[] consultarPorFormato(Formato formato) {
        return discoRep.buscarPorFormato(formato);
    }

    public Disco[] listarTodos() {
        return discoRep.buscarTodos();
    }

    public void atualizarDisco(int id, String nome, String artista, Generos genero,
                               String ano, Formato formato, int qtd,
                               double precoVenda, double precoCusto) throws EntidadeNaoEncontradaException {
        Disco disco = discoRep.buscarPorId(id);
        disco.setNome(nome);
        disco.setArtista(artista);
        disco.setGenero(genero);
        disco.setAno(ano);
        disco.setFormato(formato);
        disco.setQtd(qtd);
        disco.setPrecoVenda(precoVenda);
        disco.setPrecoCusto(precoCusto);
        discoRep.atualizar(disco);
    }

    public void removerDisco(int id) throws EntidadeNaoEncontradaException {
        discoRep.remover(id);
    }

    public void baixarEstoque(int id, int quantidade) throws EntidadeNaoEncontradaException, EstoqueInsuficienteException {
        discoRep.baixarEstoque(id, quantidade);
    }

    public boolean verificarEstoque(int id, int quantidade) throws EntidadeNaoEncontradaException {
        return discoRep.existeEstoque(id, quantidade);
    }
}
