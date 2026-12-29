package br.com.foursys.agendamento_mesas.dto.request;

public record AtribuirResponsavelRequest(Long usuarioId, String objectId) {
    public AtribuirResponsavelRequest(Long usuarioId) {
        this(usuarioId, null);
    }
}
