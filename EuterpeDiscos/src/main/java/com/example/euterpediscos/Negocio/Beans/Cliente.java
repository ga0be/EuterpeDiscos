package com.example.euterpediscos.Negocio.Beans;

import java.util.ArrayList;
import java.util.List;

public class Cliente extends Usuario {

    public Cliente(String nome, String senha, String cpf, String email, String endereco) {
        super(nome, senha, cpf, email, endereco, false);
    }

    @Override
    public String toString() {
        return super.toString();
    }
}





