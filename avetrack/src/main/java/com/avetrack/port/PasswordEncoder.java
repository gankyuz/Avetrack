package com.avetrack.port;

public interface PasswordEncoder {
    boolean matches(String senha, String senhaHash);
}
