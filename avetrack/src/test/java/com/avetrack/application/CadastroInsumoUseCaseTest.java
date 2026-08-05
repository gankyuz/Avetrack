package com.avetrack.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.avetrack.domain.Insumo;
import com.avetrack.port.InsumoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CadastroInsumoUseCaseTest {
	// Testa RF07 - Cadastro de insumos no sistema
    @Mock
    private InsumoRepository insumoRepository;

    private CadastroInsumoUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new CadastroInsumoUseCase(insumoRepository);
    }

    @Test
    void testCadastroInsumoComSucesso() {
		// Testa cadastro de insumo com sucesso (Green)

        // Arrange
        when(insumoRepository.existsByNomeAndCategoria("Ração", "Alimento"))
                .thenReturn(false);
        when(insumoRepository.save(any(Insumo.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Insumo resultado = cadastrarInsumoPadrao();

        // Assert
        assertThat(resultado).isNotNull();
        assertThat(resultado.getNome()).isEqualTo("Ração");
        assertThat(resultado.getCategoria()).isEqualTo("Alimento");
        assertThat(resultado.getUnidadeMedida()).isEqualTo("KG");
        assertThat(resultado.getFornecedor()).isEqualTo("Empresa XYZ");
        assertThat(resultado.getReferencia()).isEqualTo("REF-001");
        assertThat(resultado.getNivelMinimo()).isEqualTo(100);
    }

    @Test
    void testRejeicaoDuplicataInsumo() {
	// Testa rejeição de cadastro de insumo duplicado (Green)

        // Arrange
        when(insumoRepository.existsByNomeAndCategoria("Ração", "Alimento"))
                .thenReturn(true);

        // Act / Assert
        assertThatThrownBy(this::cadastrarInsumoPadrao)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Insumo com nome e categoria duplicados");

        verify(insumoRepository, never()).save(any(Insumo.class));
    }

    @Test
    void testNomeECategoryDevemSerUnicosJuntos() {
        // Arrange
        when(insumoRepository.existsByNomeAndCategoria("Ração", "Alimento"))
                .thenReturn(false);
        when(insumoRepository.save(any(Insumo.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Insumo insumo = cadastrarInsumoPadrao();

        // Assert
        assertThat(insumo.getNome()).isEqualTo("Ração");
        assertThat(insumo.getCategoria()).isEqualTo("Alimento");
        verify(insumoRepository).existsByNomeAndCategoria("Ração", "Alimento");
    }

    private Insumo cadastrarInsumoPadrao() {
        return useCase.executar(
                "Ração",
                "Alimento",
                "KG",
                "Empresa XYZ",
                "REF-001",
                100);
    }
}
