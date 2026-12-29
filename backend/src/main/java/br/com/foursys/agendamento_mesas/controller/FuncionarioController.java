package br.com.foursys.agendamento_mesas.controller;

import br.com.foursys.agendamento_mesas.port.out.DiretorioFuncionariosPort.Funcionario;
import br.com.foursys.agendamento_mesas.service.CadastroFuncionarioService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class FuncionarioController {
    private final CadastroFuncionarioService cadastro;

    public FuncionarioController(CadastroFuncionarioService cadastro) {
        this.cadastro = cadastro;
    }

    @GetMapping("/api/admin/funcionarios")
    public List<Funcionario> pesquisar(@RequestParam String termo) {
        return cadastro.pesquisar(termo);
    }
}
