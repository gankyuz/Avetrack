package com.avetrack.application;

import java.util.Objects;

import com.avetrack.domain.Usuario;

public final class AuthenticationResult {
    private final Usuario usuario;
    private final String painelDestino;
    private final String tokenSessao;

    public AuthenticationResult(Usuario usuario, String painelDestino, String tokenSessao) {
        this.usuario = Objects.requireNonNull(usuario, "usuario é obrigatório");
        this.painelDestino = Objects.requireNonNull(painelDestino, "painelDestino é obrigatório");
        this.tokenSessao = Objects.requireNonNull(tokenSessao, "tokenSessao é obrigatório");
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public String getPainelDestino() {
        return painelDestino;
    }

    public String getTokenSessao() {
        return tokenSessao;
    }
}
