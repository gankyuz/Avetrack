package com.avetrack.port;

import java.util.Optional;

import com.avetrack.domain.Usuario;

public interface UsuarioRepository {
    Optional<Usuario> findByLogin(String login);

    Usuario save(Usuario usuario);
}
