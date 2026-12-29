package br.com.foursys.agendamento_mesas.service;

import br.com.foursys.agendamento_mesas.dto.UsuarioResumo;
import br.com.foursys.agendamento_mesas.dto.response.LoginResponse;
import br.com.foursys.agendamento_mesas.security.JwtService;
import br.com.foursys.agendamento_mesas.security.UsuarioAutenticado;
import br.com.foursys.agendamento_mesas.security.UsuarioPorTokenService;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UsuarioPorTokenService usuarios;
    private final JwtService jwt;

    public AuthService(UsuarioPorTokenService usuarios, JwtService jwt) {
        this.usuarios = usuarios;
        this.jwt = jwt;
    }

    @Transactional(readOnly = true)
    public Optional<LoginResponse> loginMicrosoft(UsuarioAutenticado identidade) {
        return usuarios.buscarAtivo(identidade).map(u -> LoginResponse.comToken(jwt.gerarToken(u),
            new UsuarioResumo(u.id(), u.nome(), u.email(), u.perfil())));
    }
}
