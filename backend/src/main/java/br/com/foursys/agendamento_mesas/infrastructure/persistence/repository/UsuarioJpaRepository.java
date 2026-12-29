package br.com.foursys.agendamento_mesas.infrastructure.persistence.repository;

import br.com.foursys.agendamento_mesas.model.Usuario;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioJpaRepository extends JpaRepository<Usuario, Long> {
    @org.springframework.data.jpa.repository.Modifying
    @Query(value = """
        INSERT INTO usuarios (microsoft_tenant_id, microsoft_object_id, nome, email, perfil, ativo, criado_em)
        VALUES (:tenant, :oid, :nome, :email, :perfil, true, CURRENT_TIMESTAMP)
        ON DUPLICATE KEY UPDATE id = id
        """, nativeQuery = true)
    void inserirSeAusente(String tenant, String oid, String nome, String email, String perfil);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from Usuario u where u.id = :id")
    Optional<Usuario> buscarParaReserva(@Param("id") Long id);

    Optional<Usuario> findByEmail(String email);

    Optional<Usuario> findByMicrosoftTenantIdAndMicrosoftObjectId(String tenantId, String objectId);

    boolean existsByEmail(String email);

    @Query("select u from Usuario u where u.ativo = true order by u.nome, u.id")
    List<Usuario> findAllAtivos();

    @Query("""
        select u from Usuario u
        where u.ativo = true
          and (
            lower(u.nome) like lower(concat('%', :termo, '%'))
            or lower(u.email) like lower(concat('%', :termo, '%'))
          )
        order by u.nome
        """)
    List<Usuario> buscarAtivosPorTermo(@Param("termo") String termo, Pageable pageable);
}
