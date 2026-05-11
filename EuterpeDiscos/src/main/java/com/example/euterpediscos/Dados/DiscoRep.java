package com.example.euterpediscos.Dados;

import com.example.euterpediscos.Exceptions.EntidadeNaoEncontradaException;
import com.example.euterpediscos.Exceptions.EstoqueInsuficienteException;
import com.example.euterpediscos.Exceptions.RepositoryException;
import com.example.euterpediscos.Interfaces.InterfaceDisco;
import com.example.euterpediscos.Negocio.Beans.Disco;
import com.example.euterpediscos.Negocio.Beans.Enums.Formato;
import com.example.euterpediscos.Negocio.Beans.Enums.Generos;

import java.io.Serializable;

public class DiscoRep implements InterfaceDisco {
    private static DiscoRep instance;
    private Disco[] discos;
    private int tamanho;
    private static final int CAPACIDADE = 200;

    private DiscoRep() {
        this.discos = new Disco[CAPACIDADE];
        this.tamanho = 0;
    }

    public static DiscoRep getInstance() {
        if (instance == null) {
            instance = new DiscoRep();
        }
        return instance;
    }

    @Override
    public void salvar(Disco disco) {
        if (tamanho < CAPACIDADE) {
            disco.setId(getProximoId());
            discos[tamanho] = disco;
            tamanho++;
        } else {
            throw new RepositoryException("Limite do repositório atingido!");
        }
    }

    @Override
    public Disco buscarPorId(int id) throws EntidadeNaoEncontradaException {
        for (int i = 0; i < tamanho; i++) {
            if (discos[i].getId() == id) {
                return discos[i];
            }
        }
        throw new EntidadeNaoEncontradaException("Disco com ID " + id + " não encontrado");
    }

    @Override
    public Disco buscarPorNome(String nome) throws EntidadeNaoEncontradaException {
        for (int i = 0; i < tamanho; i++) {
            if (discos[i].getNome().equalsIgnoreCase(nome)) {
                return discos[i];
            }
        }
        throw new EntidadeNaoEncontradaException("Disco com nome '" + nome + "' não encontrado");
    }

    @Override
    public Disco[] buscarTodos() {
        Disco[] resultado = new Disco[tamanho];
        for (int i = 0; i < tamanho; i++) {
            resultado[i] = discos[i];
        }
        return resultado;
    }

    @Override
    public Disco[] buscarPorArtista(String artista) {
        int count = 0;
        for (int i = 0; i < tamanho; i++) {
            if (discos[i].getArtista().toLowerCase().contains(artista.toLowerCase())) {
                count++;
            }
        }

        Disco[] resultado = new Disco[count];
        int index = 0;
        for (int i = 0; i < tamanho; i++) {
            if (discos[i].getArtista().toLowerCase().contains(artista.toLowerCase())) {
                resultado[index++] = discos[i];
            }
        }
        return resultado;
    }

    @Override
    public Disco[] buscarPorGenero(Generos genero) {
        int count = 0;
        for (int i = 0; i < tamanho; i++) {
            if (discos[i].getGenero() == genero) {
                count++;
            }
        }

        Disco[] resultado = new Disco[count];
        int index = 0;
        for (int i = 0; i < tamanho; i++) {
            if (discos[i].getGenero() == genero) {
                resultado[index++] = discos[i];
            }
        }
        return resultado;
    }

    @Override
    public Disco[] buscarPorFormato(Formato formato) {
        int count = 0;
        for (int i = 0; i < tamanho; i++) {
            if (discos[i].getFormato() == formato) {
                count++;
            }
        }

        Disco[] resultado = new Disco[count];
        int index = 0;
        for (int i = 0; i < tamanho; i++) {
            if (discos[i].getFormato() == formato) {
                resultado[index++] = discos[i];
            }
        }
        return resultado;
    }

    @Override
    public void atualizar(Disco discoAtualizado) throws EntidadeNaoEncontradaException {
        for (int i = 0; i < tamanho; i++) {
            if (discos[i].getId() == discoAtualizado.getId()) {
                discos[i] = discoAtualizado;
                return;
            }
        }
        throw new EntidadeNaoEncontradaException("Disco não encontrado para atualização");
    }

    @Override
    public void remover(int id) throws EntidadeNaoEncontradaException {
        int posicao = -1;
        for (int i = 0; i < tamanho; i++) {
            if (discos[i].getId() == id) {
                posicao = i;
                break;
            }
        }

        if (posicao == -1) {
            throw new EntidadeNaoEncontradaException("Disco com ID " + id + " não encontrado para remoção");
        }

        for (int i = posicao; i < tamanho - 1; i++) {
            discos[i] = discos[i + 1];
        }
        discos[tamanho - 1] = null;
        tamanho--;
    }

    @Override
    public void baixarEstoque(int id, int quantidade) throws EntidadeNaoEncontradaException, EstoqueInsuficienteException {
        Disco disco = buscarPorId(id);
        if (disco.getQtd() < quantidade) {
            throw new EstoqueInsuficienteException("Estoque insuficiente para o disco: " + disco.getNome() +
                    ". Disponível: " + disco.getQtd() + ", Solicitado: " + quantidade);
        }
        disco.setQtd(disco.getQtd() - quantidade);
        atualizar(disco);
    }

    @Override
    public boolean existeEstoque(int id, int quantidade) throws EntidadeNaoEncontradaException {
        Disco disco = buscarPorId(id);
        return disco.getQtd() >= quantidade;
    }

    @Override
    public int getProximoId() {
        int maxId = 0;
        for (int i = 0; i < tamanho; i++) {
            if (discos[i].getId() > maxId) {
                maxId = discos[i].getId();
            }
        }
        return maxId + 1;
    }
}
