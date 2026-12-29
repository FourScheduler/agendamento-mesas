package br.com.foursys.agendamento_mesas.infrastructure;

import br.com.foursys.agendamento_mesas.port.out.DiretorioFuncionariosPort;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("(dev | test | mysql-test) & !prod")
public class DiretorioSimulado implements DiretorioFuncionariosPort {
    private static final List<Funcionario> DADOS = List.of(
        new Funcionario("simulado", "mock-ana", "Ana Simulada", "ana@example.invalid"),
        new Funcionario("simulado", "mock-carlos", "Carlos Simulado", "carlos@example.invalid")
    );

    @Override
    public List<Funcionario> pesquisar(String termo) {
        String busca = termo.strip().toLowerCase(Locale.ROOT);
        return DADOS.stream().filter(f -> f.nome().toLowerCase(Locale.ROOT).contains(busca)
            || f.email().contains(busca)).toList();
    }

    @Override
    public Optional<Funcionario> obter(String objectId) {
        return DADOS.stream().filter(f -> f.objectId().equals(objectId)).findFirst();
    }
}
