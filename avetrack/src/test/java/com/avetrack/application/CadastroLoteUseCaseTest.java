package com.avetrack.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.UUID;

import com.avetrack.domain.Lote;
import com.avetrack.port.LoteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CadastroLoteUseCaseTest {
	// Testa RF04 - Cadastro de lotes no sistema
    @Mock
    private LoteRepository loteRepository;

    private CadastroLoteUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new CadastroLoteUseCase(loteRepository);
    }

    @Test
    void testCadastroLoteComSucesso() {
        // Testa cadastro de lote com sucesso (Green)
		
		// Arrange
        UUID origemId = UUID.randomUUID();
        UUID instalacaoId = UUID.randomUUID();
        LocalDate dataEntrada = LocalDate.of(2025, 3, 1);
        ArgumentCaptor<Lote> captor = ArgumentCaptor.forClass(Lote.class);

        when(loteRepository.save(any(Lote.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Lote resultado = useCase.executar(
                "Frango",
                "Cobb",
                1000,
                dataEntrada,
                origemId,
                instalacaoId);

        // Assert
        assertThat(resultado).isNotNull();
        assertThat(resultado.getEspecie()).isEqualTo("Frango");
        assertThat(resultado.getRaca()).isEqualTo("Cobb");
        assertThat(resultado.getQuantidadeInicial()).isEqualTo(1000);
        
		// RN04
		assertThat(resultado.getCodigo()).startsWith("LOT-");

        verify(loteRepository).save(captor.capture());
        assertThat(captor.getValue().getEspecie()).isEqualTo("Frango");
    }

    @Test
    void testCodigoLoteEhAutoGerado() {
		// RN04

        // Arrange
        UUID origemId = UUID.randomUUID();
        UUID instalacaoId = UUID.randomUUID();
        LocalDate dataEntrada = LocalDate.of(2025, 3, 1);

        when(loteRepository.save(any(Lote.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Lote resultado1 = useCase.executar(
                "Frango",
                "Cobb",
                500,
                dataEntrada,
                origemId,
                instalacaoId);
        Lote resultado2 = useCase.executar(
                "Frango",
                "Cobb",
                500,
                dataEntrada,
                origemId,
                instalacaoId);

        // Assert
        assertThat(resultado1.getCodigo()).startsWith("LOT-");
        assertThat(resultado2.getCodigo()).startsWith("LOT-");
        assertThat(resultado1.getCodigo()).isNotEqualTo(resultado2.getCodigo());
    }
}
