package br.com.foursys.agendamento_mesas.autenticacao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.foursys.agendamento_mesas.controller.MicrosoftSsoController;
import java.net.URI;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.util.UriComponentsBuilder;

@ActiveProfiles("test")
@SpringBootTest(properties = {
    "ENTRA_ENABLED=true",
    "ENTRA_TENANT_ID=8f3cafe0-bbf4-49a1-b476-76d5e343c5bc",
    "ENTRA_CLIENT_ID=4edb4f76-737e-46c4-a9b6-1b69eb4fec5f",
    "ENTRA_CLIENT_SECRET=segredo-de-teste",
    "ENTRA_REDIRECT_URI=http://localhost:4201/api/auth/sso/retorno/microsoft"
})
@AutoConfigureMockMvc
class MicrosoftSsoLegacyEnvTests {

    @Autowired private MockMvc mvc;

    @Test
    void chavesEntraLegadasHabilitamLoginMicrosoftEmMesas() throws Exception {
        var resposta = mvc.perform(get(MicrosoftSsoController.INICIO))
            .andExpect(status().isFound()).andReturn();
        URI destino = URI.create(resposta.getResponse().getHeader(HttpHeaders.LOCATION));
        assertThat(destino.getHost()).isEqualTo("login.microsoftonline.com");
        var parametros = UriComponentsBuilder.fromUri(destino).build().getQueryParams();
        assertThat(parametros.getFirst("redirect_uri"))
            .isEqualTo("http://localhost:4201/api/auth/sso/retorno/microsoft");
    }
}
