package com.avetrack.application;

import java.util.Objects;

import com.avetrack.domain.Insumo;
import com.avetrack.port.InsumoRepository;

public final class CadastroInsumoUseCase {
    private static final String INSUMO_DUPLICADO = "Insumo com nome e categoria duplicados";

    private final InsumoRepository insumoRepository;

    public CadastroInsumoUseCase(InsumoRepository insumoRepository) {
        this.insumoRepository = Objects.requireNonNull(insumoRepository);
    }

    public Insumo executar(
            String nome,
            String categoria,
            String unidadeMedida,
            String fornecedor,
            String referencia,
            int nivelMinimo) {
        if (insumoRepository.existsByNomeAndCategoria(nome, categoria)) {
            throw new IllegalArgumentException(INSUMO_DUPLICADO);
        }

        Insumo insumo = new Insumo(
                nome,
                categoria,
                unidadeMedida,
                fornecedor,
                referencia,
                nivelMinimo);
        return insumoRepository.save(insumo);
    }
}
