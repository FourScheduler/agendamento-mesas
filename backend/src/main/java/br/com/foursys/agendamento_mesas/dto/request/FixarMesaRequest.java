package br.com.foursys.agendamento_mesas.dto.request;

public record FixarMesaRequest(Long usuarioId, String objectId) {
    public FixarMesaRequest(Long usuarioId) {
        this(usuarioId, null);
    }
}
