package com.avetrack.port;

import com.avetrack.domain.Insumo;

public interface InsumoRepository {
    boolean existsByNomeAndCategoria(String nome, String categoria);

    Insumo save(Insumo insumo);
}
