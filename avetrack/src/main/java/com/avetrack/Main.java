package com.avetrack;

import com.avetrack.domain.PerfilAcesso;
import com.avetrack.domain.Usuario;

public class Main {
    public static void main(String[] args) {
        Usuario usuario = new Usuario(
                "Mykael Bruno",
                "mykael",
                "hash",
                PerfilAcesso.GESTOR);

        System.out.printf(
                "Usuário %s pronto para acessar %s.%n",
                usuario.getNomeCompleto(),
                usuario.getPerfilAcesso().getPainelDestino());
    }
}
