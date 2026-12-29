package br.com.foursys.agendamento_mesas.infrastructure.persistence.adapter;

import br.com.foursys.agendamento_mesas.dto.UsuarioAdminResumo;
import br.com.foursys.agendamento_mesas.infrastructure.persistence.repository.UsuarioJpaRepository;
import br.com.foursys.agendamento_mesas.model.Usuario;
import br.com.foursys.agendamento_mesas.port.out.UsuarioRepositoryPort;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class UsuarioRepositoryAdapter implements UsuarioRepositoryPort {
    private final UsuarioJpaRepository usuarioJpaRepository;

    public UsuarioRepositoryAdapter(UsuarioJpaRepository usuarioJpaRepository) {
        this.usuarioJpaRepository = usuarioJpaRepository;
    }

    @Override
    public void inserirSeAusente(String tenant, String oid, String nome, String email, String perfil) {
        usuarioJpaRepository.inserirSeAusente(tenant, oid, nome, email, perfil);
    }

    @Override
    public Usuario salvar(Usuario usuario) {
        return usuarioJpaRepository.save(usuario);
    }

    @Override
    public void salvarESincronizar(Usuario usuario) {
        usuarioJpaRepository.saveAndFlush(usuario);
    }

    @Override
    public Optional<Usuario> buscarPorId(Long id) {
        return usuarioJpaRepository.findById(id);
    }

    @Override
    public Optional<Usuario> buscarPorEmail(String email) {
        return usuarioJpaRepository.findByEmail(email);
    }

    @Override
    public Optional<Usuario> buscarPorIdentidadeMicrosoft(String tenantId, String objectId) {
        return usuarioJpaRepository.findByMicrosoftTenantIdAndMicrosoftObjectId(tenantId, objectId);
    }

    @Override
    public void deletarTodos() {
        usuarioJpaRepository.deleteAll();
    }

    @Override
    public boolean existePorEmail(String email) {
        return usuarioJpaRepository.existsByEmail(email);
    }

    @Override
    public Optional<Usuario> buscarParaReserva(Long id) {
        return usuarioJpaRepository.buscarParaReserva(id);
    }

    @Override
    public long contarUsuarios() {
        return usuarioJpaRepository.count();
    }

    @Override
    public List<UsuarioAdminResumo> listarAtivos() {
        return  usuarioJpaRepository.findAllAtivos().stream().map(u -> new UsuarioAdminResumo(u.getId(), u.getNome(), u.getEmail(), u.getPapel(), u.isAtivo())).toList();
    }

    @Override
    public List<UsuarioAdminResumo> buscarAtivosPorTermo(String termo) {
        return usuarioJpaRepository.buscarAtivosPorTermo(termo, PageRequest.of(0, 20)).stream()
            .map(u -> new UsuarioAdminResumo(u.getId(), u.getNome(), u.getEmail(), u.getPapel(), u.isAtivo()))
            .toList();
    }
}
