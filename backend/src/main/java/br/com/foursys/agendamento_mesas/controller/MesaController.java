package br.com.foursys.agendamento_mesas.controller;

import br.com.foursys.agendamento_mesas.dto.response.MesaComOcupacaoResponse;
import br.com.foursys.agendamento_mesas.dto.response.MesaResponse;
import br.com.foursys.agendamento_mesas.service.MesaService;
import br.com.foursys.agendamento_mesas.dto.response.MinhaMesaFixaResponse;
import br.com.foursys.agendamento_mesas.security.UsuarioAutenticado;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/mesas")
public class MesaController {

    private final MesaService mesasService;
    private final Clock relogio;

    public MesaController(MesaService mesas, Clock relogio) {
        this.mesasService = mesas;
        this.relogio = relogio;
    }

    @GetMapping
    public List<MesaResponse> listar(@RequestParam(required = false) String termo,
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return mesasService.listar(termo).stream().map(mesa -> mesa.paraConsulta(usuario)).toList();
    }

    @GetMapping("/minha-fixa")
    public MinhaMesaFixaResponse minhaMesaFixa(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return mesasService.minhaMesaFixa(usuario.id());
    }

    @GetMapping("/disponiveis")
    public ResponseEntity<List<MesaResponse>> listarDisponiveis(
        @RequestParam LocalDate data
    ) {

        List<MesaResponse> listaMesasDisponiveis =
            mesasService.listarDisponiveis(data);

        return ResponseEntity
            .status(HttpStatus.OK)
            .body(listaMesasDisponiveis);
    }

    @GetMapping("/com-ocupacao")
    public ResponseEntity<List<MesaComOcupacaoResponse>> listarComOcupacao(
        @RequestParam(required = false) LocalDate data,
        @RequestParam(required = false) String termo
    ) {
        LocalDate dataConsulta = data != null ? data : LocalDate.now(relogio);
        List<MesaComOcupacaoResponse> lista = mesasService.listarComOcupacao(dataConsulta, termo);
        return ResponseEntity.ok(lista);
    }
}
