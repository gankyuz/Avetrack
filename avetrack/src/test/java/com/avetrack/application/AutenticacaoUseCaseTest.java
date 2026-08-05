package com.avetrack.application;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.avetrack.domain.PerfilAcesso;
import com.avetrack.domain.SessaoUsuario;
import com.avetrack.domain.Usuario;
import com.avetrack.port.PasswordEncoder;
import com.avetrack.port.SessionGateway;
import com.avetrack.port.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class AutenticacaoUseCaseTest {
	// Testa RF01 - Autenticacao de usuarios no sistema

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private SessionGateway sessionGateway;

    private AutenticacaoUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new AutenticacaoUseCase(usuarioRepository, passwordEncoder, sessionGateway);
    }

    // Testa com sucesso autenticação (Green)
	@Test
    void deveAutenticarUsuarioERedirecionarParaPainelDoPerfil() {
        // Arrange
        Usuario usuario = new Usuario(
                "Mykael Bruno",
                "mykael",
                "hash",
                PerfilAcesso.GESTOR);
        Instant instante = Instant.parse("2025-03-01T10:00:00Z");

        when(usuarioRepository.findByLogin("mykael")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("senhaCorreta", "hash")).thenReturn(true);
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(sessionGateway.abrirSessao(usuario)).thenReturn("token-123");

        // Act
        AuthenticationResult result = useCase.autenticar("mykael", "senhaCorreta", instante);

        // Assert
        assertThat(result.getUsuario().getNomeCompleto()).isEqualTo("Mykael Bruno");
        assertThat(result.getPainelDestino()).isEqualTo("/painel/gestor");
        assertThat(result.getTokenSessao()).isEqualTo("token-123");
        verify(sessionGateway).abrirSessao(usuario);
    }

	// Testa com falha autenticação (Green)
	@Test
    void deveFalharAutenticarUsuarioERedirecionarParaPainelDoPerfil() {
        // Arrange
        Usuario usuario = new Usuario(
                "Mykael Bruno",
                "mykael",
                "hash",
                PerfilAcesso.GESTOR);
        Instant instante = Instant.parse("2025-03-01T10:00:00Z");

        when(usuarioRepository.findByLogin("mykael")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("senhaCorreta", "hash")).thenReturn(true);
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(sessionGateway.abrirSessao(usuario)).thenReturn("token-123");

        // Act
        AuthenticationResult result = useCase.autenticar("mykael", "senhaErrada", instante);

        // Assert
        assertThat(result.getUsuario().getNomeCompleto()).isEqualTo("Mykael Bruno");
        assertThat(result.getPainelDestino()).isEqualTo("/painel/gestor");
        assertThat(result.getTokenSessao()).isEqualTo("token-123");
        verify(sessionGateway).abrirSessao(usuario);
    }

    
	// Testa falha de autenticação (Red)
    @Test
    void naoDeveAutenticarUsuarioERedirecionarParaPainelDoPerfil() {
        // Arrange
        Usuario usuario = new Usuario(
                "Mykael Bruno",
                "mykael",
                "hash",
                PerfilAcesso.GESTOR);
        Instant instante = Instant.parse("2025-03-01T10:00:00Z");

        when(usuarioRepository.findByLogin("mykael")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("senhaErrada", "hash")).thenReturn(false);

        // Act / Assert
		// Aqui é Act e Assert juntos, pois estamos testando a exceção lançada
        assertThatThrownBy(() -> useCase.autenticar("mykael", "senhaErrada", instante))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Usuário ou senha inválidos");

        assertThat(usuario.getTentativasFalhaLogin()).isEqualTo(1);
        verify(usuarioRepository).save(usuario);
        verify(sessionGateway, never()).abrirSessao(any(Usuario.class));
    }

    // Testa bloqueio de login após 5 tentativas falhas consecutivas (Green)
	// RN03
	@Test
    void deveBloquearLoginAposCincoTentativasFalhasConsecutivas() {
        // Arrange
        Usuario usuario = new Usuario(
                "Randerson",
                "randerson",
                "hash",
                PerfilAcesso.FUNCIONARIO);
        Instant instante = Instant.parse("2025-03-01T10:00:00Z");

        when(usuarioRepository.findByLogin("randerson")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("senhaErrada", "hash")).thenReturn(false);
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act / Assert
        for (int tentativa = 1; tentativa <= 4; tentativa++) {
            assertThatThrownBy(() -> useCase.autenticar("randerson", "senhaErrada", instante))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Usuário ou senha inválidos");
        }

        assertThatThrownBy(() -> useCase.autenticar("randerson", "senhaErrada", instante))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Conta temporariamente bloqueada. Tente novamente em 15 minutos.");

        assertThat(usuario.getTentativasFalhaLogin()).isEqualTo(5);
        verify(sessionGateway, never()).abrirSessao(any(Usuario.class));
    }

	// Testa expiração de sessão após inatividade de 30 minutos (Green)
    @Test
    void deveConsiderarSessaoExpiradaAposInatividadeDeTrintaMinutos() {
        // Arrange
        Usuario usuario = new Usuario(
                "Anna Beatriz",
                "anna.b",
                "hash",
                PerfilAcesso.GESTOR);
        SessaoUsuario sessao = new SessaoUsuario(
                usuario,
                Instant.parse("2025-03-01T10:00:00Z"),
                Duration.ofMinutes(30));

        // Act
        boolean expiradaAposLimite = sessao.estaExpirada(Instant.parse("2025-03-01T10:31:00Z"));
        boolean validaAntesLimite = sessao.estaExpirada(Instant.parse("2025-03-01T10:29:00Z"));

        // Assert
        assertThat(expiradaAposLimite).isTrue();
        assertThat(validaAntesLimite).isFalse();
    }
}
