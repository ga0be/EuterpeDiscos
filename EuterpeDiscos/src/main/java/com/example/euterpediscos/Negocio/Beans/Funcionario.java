package com.example.euterpediscos.Negocio.Beans;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

    public class Funcionario extends Usuario {
        private String cargo;
        private LocalDate dataContratacao;

        public Funcionario(String nome, String senha, String cpf, String email, String endereco,
                           String cargo, LocalDate dataContratacao) {
            super(nome, senha, cpf, email, endereco, true);
            this.cargo = cargo;
            this.dataContratacao = dataContratacao;
        }

        public String getCargo() {
            return cargo;
        }

        public void setCargo(String cargo) {
            this.cargo = cargo;
        }

        public LocalDate getDataContratacao() {
            return dataContratacao;
        }

        public void setDataContratacao(LocalDate dataContratacao) {
            this.dataContratacao = dataContratacao;
        }

        @Override
        public String toString() {
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            return "Funcionario{" +
                    "idconta=" + getIdconta() +
                    ", nome='" + getNome() + '\'' +
                    ", cpf='" + getCpf() + '\'' +
                    ", email='" + getEmail() + '\'' +
                    ", cargo='" + cargo + '\'' +
                    ", dataContratacao=" + dataContratacao.format(dtf) +
                    '}';
        }
    }

