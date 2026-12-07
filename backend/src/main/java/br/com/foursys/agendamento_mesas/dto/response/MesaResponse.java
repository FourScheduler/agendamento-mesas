package br.com.foursys.agendamento_mesas.dto.response;

import br.com.foursys.agendamento_mesas.enums.TipoMesa;
import br.com.foursys.agendamento_mesas.enums.PerfilUsuario;
import br.com.foursys.agendamento_mesas.security.UsuarioAutenticado;
import br.com.foursys.agendamento_mesas.model.Mesa;
import br.com.foursys.agendamento_mesas.model.Usuario;

public record MesaResponse(
    Long id,
    String codigo,
    String regiao,
    TipoMesa tipo,
    boolean ativa,
    String ocupante,
    UsuarioResponsavel responsavel,
    ReferenciaVisual referenciaVisual
) {
    public record UsuarioResponsavel(Long id, String nome, String email) {}
    public record ReferenciaVisual(String planta, Integer x, Integer y) {}

    public MesaResponse paraConsulta(UsuarioAutenticado usuario) {
        if (responsavel == null || usuario.perfil() == PerfilUsuario.ADMIN
                || responsavel.id().equals(usuario.id())) return this;
        return new MesaResponse(id, codigo, regiao, tipo, ativa, ocupante, null, referenciaVisual);
    }

    public static MesaResponse de(Mesa mesa) {
        Usuario responsavel = mesa.getResponsavel();
        return new MesaResponse(
            mesa.getId(),
            mesa.getCodigo(),
            mesa.getRegiao(),
            mesa.getTipo(),
            mesa.isAtiva(),
            mesa.getOcupante(),
            responsavel == null ? null
                : new UsuarioResponsavel(responsavel.getId(), responsavel.getNome(), responsavel.getEmail()),
            new ReferenciaVisual(
                mesa.getPlanta(),
                mesa.getPosicaoX(),
                mesa.getPosicaoY()));
    }
}
