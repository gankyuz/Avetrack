package com.avetrack.port;

import com.avetrack.domain.Usuario;

public interface SessionGateway {
    String abrirSessao(Usuario usuario);
}
