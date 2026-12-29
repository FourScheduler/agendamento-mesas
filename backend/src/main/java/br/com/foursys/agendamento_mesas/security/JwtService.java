package br.com.foursys.agendamento_mesas.security;

import br.com.foursys.agendamento_mesas.enums.PerfilUsuario;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.stereotype.Service;

/** Sessão assinada para uma identidade validada no Entra, mesmo sem ID local. */
@Service
public class JwtService {

    private final NimbusJwtEncoder encoder;
    private final NimbusJwtDecoder decoder;
    private final Duration expiracaoPadrao;

    public JwtService(
        @Value("${app.jwt.secret}") String segredo,
        @Value("${app.jwt.expiracao-horas}") long horasExpiracao
    ) {
        byte[] bytes = segredo.getBytes(StandardCharsets.UTF_8);
        if (segredo.isBlank()) {
            bytes = new byte[32];
            new java.security.SecureRandom().nextBytes(bytes);
        }
        SecretKeySpec chave = new SecretKeySpec(bytes, "HmacSHA256");

        this.encoder = new NimbusJwtEncoder(new ImmutableSecret<>(chave));

        this.decoder = NimbusJwtDecoder.withSecretKey(chave).macAlgorithm(MacAlgorithm.HS256).build();

        this.expiracaoPadrao = Duration.ofHours(horasExpiracao);
    }

    public String gerarToken(UsuarioAutenticado usuario) {
        return gerarToken(usuario, expiracaoPadrao);
    }

    public String gerarToken(UsuarioAutenticado usuario, Duration validade) {
        Instant agora = Instant.now();
        Instant expiracao = agora.plus(validade);
        // Validez vencida (usada em teste de token expirado): emissão também no
        // passado, pois o Spring Security exige expiresAt > issuedAt.
        Instant emissao = expiracao.isAfter(agora) ? agora : expiracao.minusSeconds(1);
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(usuario.objectId())
                .claim("tid", usuario.tenantId())
                .claim("nome", usuario.nome())
                .claim("email", usuario.email())
                .claim("perfil", usuario.perfil().name())
                .issuedAt(emissao)
                .expiresAt(expiracao)
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();

        return encoder
            .encode(JwtEncoderParameters.from(header, claims))
            .getTokenValue();
    }

    public UsuarioAutenticado extrairIdentidade(String token) {
        Jwt jwt = decoder.decode(token);
        if (!jwt.hasClaim("tid") || !jwt.hasClaim("perfil") || jwt.getSubject() == null) {
            throw new IllegalArgumentException("Sessão sem identidade corporativa.");
        }
        return new UsuarioAutenticado(null, jwt.getClaimAsString("nome"), jwt.getClaimAsString("email"),
            PerfilUsuario.valueOf(jwt.getClaimAsString("perfil")), jwt.getClaimAsString("tid"), jwt.getSubject());
    }
}
