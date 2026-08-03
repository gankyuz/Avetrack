package com.avetrack.domain;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

public final class SessaoUsuario {
    private final Usuario usuario;
    private final Instant instanteInicio;
    private final Duration duracao;

    public SessaoUsuario(Usuario usuario, Instant instanteInicio, Duration duracao) {
        this.usuario = Objects.requireNonNull(usuario, "usuario é obrigatório");
        this.instanteInicio = Objects.requireNonNull(instanteInicio, "instanteInicio é obrigatório");
        this.duracao = Objects.requireNonNull(duracao, "duracao é obrigatória");

        if (duracao.isNegative() || duracao.isZero()) {
            throw new IllegalArgumentException("duracao deve ser positiva");
        }
    }

    public boolean estaExpirada(Instant instanteAtual) {
        Objects.requireNonNull(instanteAtual, "instanteAtual é obrigatório");
        return !instanteAtual.isBefore(instanteInicio.plus(duracao));
    }

    public Usuario getUsuario() {
        return usuario;
    }
}
