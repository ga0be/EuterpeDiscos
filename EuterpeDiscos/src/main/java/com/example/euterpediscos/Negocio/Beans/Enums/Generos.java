package com.example.euterpediscos.Negocio.Beans.Enums;

public enum Generos {
    ROCK("Rock"),
    POP("Pop"),
    MPB("MPB"),
    SAMBA("Samba"),
    JAZZ("Jazz"),
    CLASSICO("Clássico"),
    ELETRONICA("Eletrônica"),
    HIP_HOP("Hip Hop"),
    FORRO("Forró"),
    OUTRO("Outro");

    private String descricao;

    Generos(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
