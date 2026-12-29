package br.com.foursys.agendamento_mesas.security;

import br.com.foursys.agendamento_mesas.model.Usuario;
import br.com.foursys.agendamento_mesas.enums.PerfilUsuario;
import java.time.Duration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/** Vincula fixtures locais a uma identidade sintética somente no classpath de teste. */
@Component
public class JwtTeste {
    private final JwtService jwt;
    private final JdbcTemplate db;

    public JwtTeste(JwtService jwt, JdbcTemplate db) {
        this.jwt = jwt;
        this.db = db;
    }

    public String gerarToken(Usuario u) {
        return gerarToken(u, Duration.ofHours(1));
    }

    public String gerarToken(Usuario u, Duration validade) {
        return gerarToken(u, validade, u.getPapel());
    }

    public String gerarToken(Usuario u, Duration validade, PerfilUsuario perfil) {
        String oid = "fixture-" + u.getId();
        db.update("UPDATE usuarios SET microsoft_tenant_id = ?, microsoft_object_id = ? WHERE id = ?",
            "teste", oid, u.getId());
        return jwt.gerarToken(new UsuarioAutenticado(u.getId(), u.getNome(), u.getEmail(), perfil,
            "teste", oid), validade);
    }
}
