package br.com.foursys.agendamento_mesas.administracao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.springframework.dao.DataIntegrityViolationException;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

class MigracaoResponsavelTests {
    @Test
    void atualizaBancoComSeedsSemPerderMesasUsuariosReservasNemAtribuirResponsaveis() {
        String url = "jdbc:h2:mem:migracao_admin;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1";
        String[] locations = {"classpath:db/migration/comum", "classpath:db/historico-main/migration",
                "classpath:db/historico-main/seed"};
        Flyway.configure().dataSource(url, "sa", "").locations(locations).target("8").load().migrate();
        var jdbc = new JdbcTemplate(new DriverManagerDataSource(url, "sa", ""));
        jdbc.update("insert into reservas (mesa_id, usuario_id, data, status, criada_em) "
                + "select m.id, u.id, '2026-10-26', 'CONFIRMADA', CURRENT_TIMESTAMP "
                + "from mesas m cross join usuarios u where m.codigo = '044' and u.id = (select min(id) from usuarios)");
        var mesas = jdbc.queryForList("select id, codigo, tipo, ativa, planta, posicao_x, posicao_y from mesas order by id");
        String consultaUsuarios = "select id, nome, email, senha_hash, perfil, ativo from usuarios order by id";
        String consultaReservas = "select id, usuario_id, mesa_id, data, status, criada_em from reservas order by id";
        var usuarios = jdbc.queryForList(consultaUsuarios);
        var reservas = jdbc.queryForList(consultaReservas);
        assertThat(reservas).hasSize(1);
        var flyway = Flyway.configure().dataSource(url, "sa", "")
                .locations(locations).target("11").load();
        assertThat(flyway.migrate().migrationsExecuted).isEqualTo(3);
        assertThat(jdbc.queryForList("select id, codigo, tipo, ativa, planta, posicao_x, posicao_y from mesas order by id")).isEqualTo(mesas);
        assertThat(jdbc.queryForList(consultaUsuarios)).isEqualTo(usuarios);
        assertThat(jdbc.queryForList(consultaReservas)).isEqualTo(reservas);
        assertThat(jdbc.queryForObject("select count(*) from mesas where responsavel_id is not null", Integer.class)).isZero();
        assertThat(flyway.migrate().migrationsExecuted).isZero();
        jdbc.update("update mesas set tipo = 'FIXA', ativa = true, responsavel_id = (select min(id) from usuarios) where codigo = '044'");
        assertThatThrownBy(() -> jdbc.update("update mesas set ativa = false where codigo = '044'"))
                .isInstanceOf(DataIntegrityViolationException.class).hasMessageContaining("ck_mesas_responsavel_ativo_fixa");
        assertThatThrownBy(() -> jdbc.update("update mesas set tipo = 'LIVRE' where codigo = '044'"))
                .isInstanceOf(DataIntegrityViolationException.class).hasMessageContaining("ck_mesas_responsavel_ativo_fixa");
    }
}
