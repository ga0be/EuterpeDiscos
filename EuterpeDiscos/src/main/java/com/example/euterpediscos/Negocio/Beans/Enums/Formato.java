package com.example.euterpediscos.Negocio.Beans.Enums;

public enum Formato {
    VINIL("Vinil"),
    CD("CD"),
    K7("K7"),
    DIGITAL("Digital");

    private String descricao;

    Formato(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
