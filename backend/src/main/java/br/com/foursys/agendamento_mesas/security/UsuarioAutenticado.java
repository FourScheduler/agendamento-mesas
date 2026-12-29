package br.com.foursys.agendamento_mesas.security;

import br.com.foursys.agendamento_mesas.enums.PerfilUsuario;

public record UsuarioAutenticado(
    Long id,
    String nome,
    String email,
    PerfilUsuario perfil,
    String tenantId,
    String objectId
) {
    public UsuarioAutenticado comId(Long novoId) {
        return new UsuarioAutenticado(novoId, nome, email, perfil, tenantId, objectId);
    }
}
