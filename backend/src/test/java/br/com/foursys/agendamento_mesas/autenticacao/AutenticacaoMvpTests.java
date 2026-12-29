package br.com.foursys.agendamento_mesas.autenticacao;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.foursys.agendamento_mesas.enums.PerfilUsuario;
import br.com.foursys.agendamento_mesas.model.Usuario;
import br.com.foursys.agendamento_mesas.port.out.UsuarioRepositoryPort;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Testes do contrato de autenticação: login, perfil, proteção de rotas,
 * provisionamento admin e identidade resolvida pelo token.
 */
@ActiveProfiles("test")
@SpringBootTest
@AutoConfigureMockMvc
class AutenticacaoMvpTests {

    @Autowired MockMvc mvc;
    @Autowired UsuarioRepositoryPort usuarios;
    @Autowired br.com.foursys.agendamento_mesas.security.JwtTeste tokens;

    @Test
    void naoAceitaLoginLocalNemAcessoAnonimo() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/auth/perfil")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/auth/perfil").header("Authorization", "Bearer invalido"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    @org.springframework.transaction.annotation.Transactional
    void perfilLocalNaoSubstituiPapelDoEntra() throws Exception {
        var u = usuarios.salvar(new Usuario("Teste", "teste-role@example.invalid", PerfilUsuario.ADMIN, true));
        var token = tokens.gerarToken(u, Duration.ofMinutes(10), PerfilUsuario.USUARIO);
        mvc.perform(get("/api/auth/perfil").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk()).andExpect(jsonPath("$.perfil").value("USUARIO"));
        mvc.perform(get("/api/admin/usuarios").header("Authorization", "Bearer " + token))
            .andExpect(status().isForbidden());
    }
}
