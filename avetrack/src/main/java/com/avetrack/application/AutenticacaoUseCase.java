package com.avetrack.application;

import java.time.Instant;
import java.util.Objects;

import com.avetrack.domain.Usuario;
import com.avetrack.port.PasswordEncoder;
import com.avetrack.port.SessionGateway;
import com.avetrack.port.UsuarioRepository;

public final class AutenticacaoUseCase {
    private static final String CREDENCIAIS_INVALIDAS = "Usuário ou senha inválidos";
    private static final String CONTA_BLOQUEADA =
            "Conta temporariamente bloqueada. Tente novamente em 15 minutos.";

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final SessionGateway sessionGateway;

    public AutenticacaoUseCase(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            SessionGateway sessionGateway) {
        this.usuarioRepository = Objects.requireNonNull(usuarioRepository);
        this.passwordEncoder = Objects.requireNonNull(passwordEncoder);
        this.sessionGateway = Objects.requireNonNull(sessionGateway);
    }

    public AuthenticationResult autenticar(String login, String senha, Instant instante) {
        Objects.requireNonNull(instante, "instante é obrigatório");

        Usuario usuario = usuarioRepository.findByLogin(login)
                .orElseThrow(() -> new IllegalArgumentException(CREDENCIAIS_INVALIDAS));

        if (usuario.estaBloqueado(instante)) {
            throw new IllegalStateException(CONTA_BLOQUEADA);
        }

        if (!passwordEncoder.matches(senha, usuario.getSenhaHash())) {
            usuario.registrarFalhaLogin(instante);
            usuarioRepository.save(usuario);

            if (usuario.estaBloqueado(instante)) {
                throw new IllegalStateException(CONTA_BLOQUEADA);
            }
            throw new IllegalArgumentException(CREDENCIAIS_INVALIDAS);
        }

        usuario.registrarLoginBemSucedido();
        usuarioRepository.save(usuario);
        String tokenSessao = sessionGateway.abrirSessao(usuario);

        return new AuthenticationResult(
                usuario,
                usuario.getPerfilAcesso().getPainelDestino(),
                tokenSessao);
    }
}
