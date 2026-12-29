package br.com.foursys.agendamento_mesas.security;

import br.com.foursys.agendamento_mesas.port.out.UsuarioRepositoryPort;
import java.util.Optional;
import org.springframework.stereotype.Service;

/** Revalida bloqueios locais sem conceder permissões pelo perfil gravado. */
@Service
public class UsuarioPorTokenService {

    private final UsuarioRepositoryPort usuarioRepositoryPort;

    public UsuarioPorTokenService(UsuarioRepositoryPort usuarioRepositoryPort) {
        this.usuarioRepositoryPort = usuarioRepositoryPort;
    }

    public Optional<UsuarioAutenticado> buscarAtivo(UsuarioAutenticado identidade) {
        var cadastro = usuarioRepositoryPort.buscarPorIdentidadeMicrosoft(identidade.tenantId(), identidade.objectId());
        if (cadastro.isEmpty()) return Optional.of(identidade.comId(null));
        return cadastro.filter(u -> u.isAtivo()).map(u -> identidade.comId(u.getId()));
    }
}
