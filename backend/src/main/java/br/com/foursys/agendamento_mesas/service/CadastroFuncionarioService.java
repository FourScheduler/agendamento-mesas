package br.com.foursys.agendamento_mesas.service;

import br.com.foursys.agendamento_mesas.enums.PerfilUsuario;
import br.com.foursys.agendamento_mesas.web.DadosInvalidosException;
import br.com.foursys.agendamento_mesas.model.Usuario;
import br.com.foursys.agendamento_mesas.port.out.DiretorioFuncionariosPort;
import br.com.foursys.agendamento_mesas.port.out.UsuarioRepositoryPort;
import br.com.foursys.agendamento_mesas.security.UsuarioAutenticado;
import java.util.List;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CadastroFuncionarioService {
    private final UsuarioRepositoryPort usuarios;
    private final Optional<DiretorioFuncionariosPort> diretorio;

    public CadastroFuncionarioService(UsuarioRepositoryPort usuarios, Optional<DiretorioFuncionariosPort> diretorio) {
        this.usuarios = usuarios;
        this.diretorio = diretorio;
    }

    public List<DiretorioFuncionariosPort.Funcionario> pesquisar(String termo) {
        return diretorio.map(d -> d.pesquisar(termo)).orElseGet(List::of).stream()
            .filter(f -> usuarios.buscarPorIdentidadeMicrosoft(f.tenantId(), f.objectId()).isEmpty()).toList();
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public Long resolver(Long id, String objectId) {
        if (objectId == null) return id;
        if (id != null) throw new DadosInvalidosException("Informe apenas um identificador de funcionário.");
        var f = diretorio.flatMap(d -> d.obter(objectId))
            .orElseThrow(() -> new DadosInvalidosException("Funcionário indisponível no diretório."));
        return cadastrar(new UsuarioAutenticado(null, f.nome(), f.email(), PerfilUsuario.USUARIO,
            f.tenantId(), f.objectId()));
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public Long cadastrar(UsuarioAutenticado u) {
        if (u.id() != null) return u.id();
        // O índice único serializa primeiras gravações concorrentes. Um conflito de e-mail
        // nunca concede acesso ao registro anterior, pois só aceitamos o par tid/oid.
        usuarios.inserirSeAusente(u.tenantId(), u.objectId(), u.nome(), u.email(), u.perfil().name());
        return usuarios.buscarPorIdentidadeMicrosoft(u.tenantId(), u.objectId())
            .filter(Usuario::isAtivo).map(Usuario::getId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT,
                "Não foi possível vincular a identidade corporativa. Contate a administração."));
    }
}
