package com.example.euterpediscos.Negocio.Beans;

import com.example.euterpediscos.Negocio.Beans.Enums.Formato;
import com.example.euterpediscos.Negocio.Beans.Enums.Generos;

import java.util.Objects;

public class Disco {
    private int id;
    private String nome;
    private String artista;
    private Generos genero;
    private String ano;
    private Formato formato;
    private int qtd;
    private double precoVenda;
    private double precoCusto;

    public Disco(String nome, String artista, Generos genero, String ano,
                 Formato formato, int qtd, double precoVenda, double precoCusto) {
        this.nome = nome;
        this.artista = artista;
        this.genero = genero;
        this.ano = ano;
        this.formato = formato;
        this.qtd = qtd;
        this.precoVenda = precoVenda;
        this.precoCusto = precoCusto;
    }

    // Getters e Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getArtista() {
        return artista;
    }

    public void setArtista(String artista) {
        this.artista = artista;
    }

    public Generos getGenero() {
        return genero;
    }

    public void setGenero(Generos genero) {
        this.genero = genero;
    }

    public String getAno() {
        return ano;
    }

    public void setAno(String ano) {
        this.ano = ano;
    }

    public Formato getFormato() {
        return formato;
    }

    public void setFormato(Formato formato) {
        this.formato = formato;
    }

    public int getQtd() {
        return qtd;
    }

    public void setQtd(int qtd) {
        this.qtd = qtd;
    }

    public double getPrecoVenda() {
        return precoVenda;
    }

    public void setPrecoVenda(double precoVenda) {
        this.precoVenda = precoVenda;
    }

    public double getPrecoCusto() {
        return precoCusto;
    }

    public void setPrecoCusto(double precoCusto) {
        this.precoCusto = precoCusto;
    }

    public double getLucro() {
        return precoVenda - precoCusto;
    }

    @Override
    public String toString() {
        return "Disco{" +
                "id=" + id +
                ", nome='" + nome + '\'' +
                ", artista='" + artista + '\'' +
                ", genero=" + genero +
                ", ano='" + ano + '\'' +
                ", formato=" + formato +
                ", qtd=" + qtd +
                ", precoVenda=" + precoVenda +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Disco disco = (Disco) o;
        return qtd == disco.qtd && Double.compare(precoVenda, disco.precoVenda) == 0 &&
                Objects.equals(nome, disco.nome) && Objects.equals(artista, disco.artista) &&
                genero == disco.genero && Objects.equals(ano, disco.ano) && formato == disco.formato;
    }

    @Override
    public int hashCode() {
        return Objects.hash(nome, artista, genero, ano, formato, qtd, precoVenda);
    }
}
