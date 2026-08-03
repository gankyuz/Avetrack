package com.avetrack.domain;

public final class Insumo {
    private final String nome;
    private final String categoria;
    private final String unidadeMedida;
    private final String fornecedor;
    private final String referencia;
    private final int nivelMinimo;

    public Insumo(
            String nome,
            String categoria,
            String unidadeMedida,
            String fornecedor,
            String referencia,
            int nivelMinimo) {
        this.nome = obrigatorio(nome, "nome");
        this.categoria = obrigatorio(categoria, "categoria");
        this.unidadeMedida = obrigatorio(unidadeMedida, "unidadeMedida");
        this.fornecedor = obrigatorio(fornecedor, "fornecedor");
        this.referencia = obrigatorio(referencia, "referencia");

        if (nivelMinimo < 0) {
            throw new IllegalArgumentException("nivelMinimo não pode ser negativo");
        }
        this.nivelMinimo = nivelMinimo;
    }

    public String getNome() {
        return nome;
    }

    public String getCategoria() {
        return categoria;
    }

    public String getUnidadeMedida() {
        return unidadeMedida;
    }

    public String getFornecedor() {
        return fornecedor;
    }

    public String getReferencia() {
        return referencia;
    }

    public int getNivelMinimo() {
        return nivelMinimo;
    }

    private static String obrigatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " é obrigatório");
        }
        return valor;
    }
}
