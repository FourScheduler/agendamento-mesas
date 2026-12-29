package br.com.foursys.agendamento_mesas.dto.request;

public record AlterarResponsavelMesaRequest(Long usuarioId, String objectId) {
    public AlterarResponsavelMesaRequest(Long usuarioId) {
        this(usuarioId, null);
    }
}
