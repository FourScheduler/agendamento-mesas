package br.com.foursys.agendamento_mesas.port.out;

import java.util.List;
import java.util.Optional;

/**
 * Pesquisa funcionários que ainda podem não ter cadastro em Mesas.
 * O login usa somente o Entra ID. Enquanto a TI avalia o acesso delegado
 * User.ReadBasic.All no Microsoft Graph, o simulador fornece dados fictícios
 * em desenvolvimento e testes. Substituir o adaptador após a autorização.
 * Nenhuma pesquisa grava usuários nem atribui permissões administrativas.
 */
public interface DiretorioFuncionariosPort {
    record Funcionario(String tenantId, String objectId, String nome, String email) {}

    /** Pesquisa por nome ou e-mail para o seletor administrativo. */
    List<Funcionario> pesquisar(String termo);

    /** Resolve novamente no servidor a identidade selecionada antes de gravar o vínculo. */
    Optional<Funcionario> obter(String objectId);
}
