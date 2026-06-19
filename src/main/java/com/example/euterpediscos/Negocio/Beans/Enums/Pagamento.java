package com.example.euterpediscos.Negocio.Beans.Enums;

public enum Pagamento {
    PENDENTE("Pendente", 0.0),
    DINHEIRO("Dinheiro", 0.0),
    CARTAO_CREDITO("Cartão de Crédito", 0.0),
    CARTAO_DEBITO("Cartão de Débito", 0.0),
    PIX("PIX", 0.05),
    BOLETO("Boleto", 0.0);

    private String descricao;
    private double desconto;

    Pagamento(String descricao, double desconto) {
        this.descricao = descricao;
        this.desconto = desconto;
    }

    public String getDescricao() {
        return descricao;
    }

    public double getDesconto() {
        return desconto;
    }

    public double aplicarDesconto(double valor) {
        return valor * (1 - desconto);
    }
}

