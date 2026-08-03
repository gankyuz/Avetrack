package com.avetrack.domain;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

public class Usuario {
    private static final int LIMITE_TENTATIVAS = 5;
    private static final Duration DURACAO_BLOQUEIO = Duration.ofMinutes(15);

    private final String nomeCompleto;
    private final String login;
    private final String senhaHash;
    private final PerfilAcesso perfilAcesso;
    private int tentativasFalhaLogin;
    private Instant bloqueadoAte;

    public Usuario(String nomeCompleto, String login, String senhaHash, PerfilAcesso perfilAcesso) {
        this.nomeCompleto = obrigatorio(nomeCompleto, "nomeCompleto");
        this.login = obrigatorio(login, "login");
        this.senhaHash = obrigatorio(senhaHash, "senhaHash");
        this.perfilAcesso = Objects.requireNonNull(perfilAcesso, "perfilAcesso é obrigatório");
    }

    public void registrarFalhaLogin(Instant instante) {
        Objects.requireNonNull(instante, "instante é obrigatório");
        tentativasFalhaLogin++;

        if (tentativasFalhaLogin >= LIMITE_TENTATIVAS) {
            bloqueadoAte = instante.plus(DURACAO_BLOQUEIO);
        }
    }

    public void registrarLoginBemSucedido() {
        tentativasFalhaLogin = 0;
        bloqueadoAte = null;
    }

    public boolean estaBloqueado(Instant instante) {
        Objects.requireNonNull(instante, "instante é obrigatório");
        return bloqueadoAte != null && instante.isBefore(bloqueadoAte);
    }

    public String getNomeCompleto() {
        return nomeCompleto;
    }

    public String getLogin() {
        return login;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public PerfilAcesso getPerfilAcesso() {
        return perfilAcesso;
    }

    public int getTentativasFalhaLogin() {
        return tentativasFalhaLogin;
    }

    public Instant getBloqueadoAte() {
        return bloqueadoAte;
    }

    private static String obrigatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " é obrigatório");
        }
        return valor;
    }
}
