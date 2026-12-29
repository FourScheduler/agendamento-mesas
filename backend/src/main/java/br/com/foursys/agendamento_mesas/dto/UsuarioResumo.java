package br.com.foursys.agendamento_mesas.dto;

import br.com.foursys.agendamento_mesas.enums.PerfilUsuario;

/** O ID local é nulo até a primeira operação que exija persistência. */
public record UsuarioResumo(
    Long id,
    String nome,
    String email,
    PerfilUsuario perfil
) {
}
