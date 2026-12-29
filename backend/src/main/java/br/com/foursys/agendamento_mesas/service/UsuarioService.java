package br.com.foursys.agendamento_mesas.service;

import br.com.foursys.agendamento_mesas.dto.UsuarioAdminResumo;
import br.com.foursys.agendamento_mesas.port.out.UsuarioRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepositoryPort usuarioRepositoryPort;

    public UsuarioService(UsuarioRepositoryPort usuarioRepositoryPort) {
        this.usuarioRepositoryPort = usuarioRepositoryPort;
    }

    @Transactional(readOnly = true)
    public List<UsuarioAdminResumo> listarAtivos() {
        return usuarioRepositoryPort.listarAtivos();
    }

    @Transactional(readOnly = true)
    public List<UsuarioAdminResumo> buscarAtivos(String termo) {
        if (termo == null || termo.isBlank()) return List.of();
        return usuarioRepositoryPort.buscarAtivosPorTermo(termo.trim());
    }
}
