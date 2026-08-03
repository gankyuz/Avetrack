package com.avetrack.domain;

public enum PerfilAcesso {
    GESTOR("/painel/gestor"),
    FUNCIONARIO("/painel/funcionario"),
    TECNICO("/painel/tecnico");

    private final String painelDestino;

    PerfilAcesso(String painelDestino) {
        this.painelDestino = painelDestino;
    }

    public String getPainelDestino() {
        return painelDestino;
    }
}
