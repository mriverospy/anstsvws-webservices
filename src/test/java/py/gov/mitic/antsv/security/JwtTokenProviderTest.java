package py.gov.mitic.antsv.security;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtTokenProviderTest {

    private static final String SECRETO =
            "Y2xhdmUtZGUtcHJ1ZWJhLXBhcmEtdGVzdHMtYW50c3YtMjAyNS1zb2xvLXRlc3Q=";

    private JwtTokenProvider provider;
    private UsuarioPrincipal principal;

    @BeforeEach
    void setUp() {
        provider = new JwtTokenProvider(new JwtProperties(SECRETO, 3_600_000L, 86_400_000L, "antsv-test"));
        provider.inicializar();

        principal = new UsuarioPrincipal(1L, "admin", "hash", "Administrador del Sistema",
                "admin@mitic.gov.py", true,
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN"),
                        new SimpleGrantedAuthority("usuarios:ver")));
    }

    @Test
    @DisplayName("el access token conserva subject, id de usuario y tipo")
    void accessTokenLlevaLosClaimsEsperados() {
        Claims claims = provider.validar(provider.generarAccessToken(principal), TipoTokenEnum.ACCESO);

        assertThat(claims.getSubject()).isEqualTo("admin");
        assertThat(claims.get(JwtTokenProvider.CLAIM_USUARIO_ID, Integer.class)).isEqualTo(1);
        assertThat(claims.get(JwtTokenProvider.CLAIM_TIPO, String.class)).isEqualTo("ACCESO");
        assertThat(claims.getId()).isNotBlank();
    }

    @Test
    @DisplayName("un refresh token no sirve como access token")
    void refreshNoSirveComoAcceso() {
        String refresh = provider.generarRefreshToken(principal);

        assertThat(provider.esValido(refresh, TipoTokenEnum.REFRESCO)).isTrue();
        assertThat(provider.esValido(refresh, TipoTokenEnum.ACCESO)).isFalse();
    }

    @Test
    @DisplayName("un token alterado se rechaza")
    void tokenAlteradoSeRechaza() {
        String token = provider.generarAccessToken(principal);
        String alterado = token.substring(0, token.length() - 2) + "xx";

        assertThatThrownBy(() -> provider.validar(alterado, TipoTokenEnum.ACCESO))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    @DisplayName("un secreto corto no deja arrancar la aplicacion")
    void secretoCortoFalla() {
        JwtTokenProvider corto = new JwtTokenProvider(
                new JwtProperties("YWJj", 3_600_000L, 86_400_000L, "antsv-test"));

        assertThatThrownBy(corto::inicializar)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("32 bytes");
    }
}
