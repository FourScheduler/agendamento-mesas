# Arquitetura do Agendamento de Mesas

Projeto independente baseado nos padrões técnicos do agendamento-salas.

| Componente | Tecnologia | Desenvolvimento |
| --- | --- | --- |
| Backend | Java 21, Spring Boot 4.1.0, Maven Wrapper 3.9.16 | http://localhost:8081 |
| Frontend | Angular 21, TypeScript, CSS, Node.js 22 | http://localhost:4201 |

O backend possui a aplicação Spring Boot com persistência MySQL (Flyway), autenticação local (Spring Security + JWT) e CORS para `/api/**` restrito à porta 4201 do frontend. O login Microsoft pode ser ativado por ambiente. O servidor inicia sem `.env`; configurações opcionais são documentadas em `backend/.env.example`. Em desenvolvimento o JWT usa segredo padrão no `application.yaml`, sobrescrevível por `JWT_SECRET`.

O frontend usa bootstrap standalone, HttpClient e tokens visuais. O componente raiz hospeda o `Layout` com a barra de navegação e `RouterOutlet`. As rotas `/login`, `/agendamento`, `/mapa` e `/minhas-reservas` preservam a organização da develop; a rota inicial redireciona para `/mapa`, com acesso autenticado, tanto para ADMIN quanto para USUARIO. Minhas reservas lista as reservas do usuário e, separadamente, suas mesas fixas atribuídas, sem permitir que o usuário remova a atribuição. Reservas diárias criadas por administradores em nome de um usuário também aparecem ao beneficiário, que pode cancelá-las; a autoria é persistida e preservada no cancelamento. Administradores consultam a lista completa em `/api/admin/reservas` e continuam podendo cancelar reservas de terceiros.

## Entrada e navegação

- A raiz `/` e rotas desconhecidas direcionam para `/mapa`. Sem sessão válida,
  o guard abre `/login`; o mapa não é liberado antes de autenticar.
- Após login sem retorno explícito, ADMIN e USUARIO entram em `/mapa`.
  Acessar `/login` com sessão válida também direciona para `/mapa`.
- Atualizar a página ou abrir um link direto preserva a rota e seus parâmetros.
  Quando existe token armazenado, o perfil é restaurado pela API antes de liberar
  o acesso. Token rejeitado retorna ao login; data e mesa válidas são preservadas
  para retorno ao mapa ou à lista após autenticar.
- Um retorno explícito para `/agendamento` continua sendo respeitado pelo login.
  A administração `/admin/mesas` permanece exclusiva de ADMIN; isso não altera
  o destino inicial comum aos dois perfis.
- Os botões **Listar mesas** do mapa e da administração levam
  a `/agendamento`. No mapa, o retorno leva a data e a mesa selecionada, quando
  houver. A administração abre a lista sem seleção explícita. Em Minhas reservas,
  o botão **Ver Mapa** leva a `/mapa`, sem data ou mesa explícitas.
- Voltar/avançar usa o histórico do Router e restaura a URL, inclusive a data.
  Não há um novo dashboard nem mudança de regras ou contratos de reserva.

`AuthService` compartilha a sessão entre as telas, persiste o token em `localStorage` e carrega o perfil real por `/api/auth/perfil` antes de liberar a navegação protegida após recarregar. Logout e respostas `401` limpam a sessão e retornam ao login. `ReservaDiaria` compartilha o estado e a confirmação entre a lista de mesas e o mapa. As duas telas usam data inteira, permitem revisar o solicitante e tratam `400`, `401` e `409`, atualizando a disponibilidade. A data é preservada por query param ao alternar entre lista e planta.

`PlantaMesas` consome IDs e coordenadas do catálogo completo e combina a disponibilidade da data escolhida. A confirmação no backend continua serializada por usuário e mesa em transação `READ_COMMITTED`. O proxy local encaminha `/api/**` para 8081; em produção a infraestrutura deve encaminhar `/api` ao backend no mesmo domínio.

O filtro diário compartilha a validação de datas no frontend e registra em
`ReservaDiaria` a data cuja disponibilidade terminou de carregar. Trocar a data
ou atualizar invalida essa referência e a seleção antes da nova requisição.
`PlantaMesas.disponibilidadeConsultada` informa a conclusão ao mapa; a lista
registra a conclusão de sua própria consulta. Somente resultados da data atual
liberam seleção e confirmação. Ver [issue #11](https://github.com/FourScheduler/agendamento-mesas/issues/11).

O perfil `dev` é o padrão e inclui os dados de demonstração. `prod` ativa o cookie seguro e restringe detalhes de erro. `test` atende aos testes automatizados.

As [regras de reserva diária](fluxo-mvp.md) também se aplicam ao acesso corporativo.

## Login corporativo e primeiro acesso

**Disponível hoje.** Com `MICROSOFT_SSO_ENABLED=true`, o Spring Boot inicia o login no tenant configurado com OpenID Connect, código de autorização, PKCE e escopos `openid` e `profile`. Após validar o retorno, resolve o par `tid` e `oid` em um cadastro ativo e emite o JWT da aplicação. A conta local fornece o perfil. Veja as [rotas de autenticação](contratos-api-mvp.md).

**Regra aprovada para implantação.** A TI autoriza os funcionários elegíveis no aplicativo de Mesas. No primeiro login autorizado, o backend cria um único usuário no MySQL, sem senha local. Nos acessos seguintes reutiliza o mesmo ID interno. Cadastros inativos e colisões com e-mails já cadastrados exigem tratamento explícito para proteger vínculos existentes. O funcionário pode reservar imediatamente, respeitando as regras de disponibilidade e de mesa fixa.

O papel administrativo vem da App Role `ADMIN` atribuída no registro de **Mesas**. O backend usa o token validado destinado a essa aplicação para decidir o perfil efetivo. Funcionários autorizados sem esse papel recebem `USUARIO`. A TI controla as atribuições, incluindo a remoção do papel. A integração usa somente identidade Microsoft, sem chamadas ao Graph ou ao Outlook.

## Implantação corporativa

| Recurso | Preparação com a TI |
|---|---|
| Identidade | Registrar Mesas no tenant corporativo, definir quem pode entrar e excluir convidados fora do público autorizado. Obter Directory (tenant) ID e Application (client) ID. Cadastrar a plataforma Web e o retorno HTTPS no caminho `/api/auth/sso/retorno/microsoft`. Criar a App Role `ADMIN` para Users/Groups e atribuir as contas responsáveis em Enterprise applications. |
| Aplicação | Servir o Angular por HTTPS, encaminhar `/api` ao backend Java 21 no mesmo domínio e habilitar retorno direto a `/login`. Em múltiplas instâncias, validar a continuidade da sessão temporária durante o login. |
| Configuração | No backend, definir `MICROSOFT_TENANT_ID`, `MICROSOFT_CLIENT_ID`, `MICROSOFT_CLIENT_SECRET`, `MICROSOFT_SSO_REDIRECT_URI` e a chave `JWT_SECRET` da aplicação. Injetar segredos pelo mecanismo corporativo, com rotação. Ativar o perfil `prod` ao publicar. |
| Banco | Provisionar uma base MySQL persistente de Mesas por ambiente, com conexão privada protegida por TLS e acesso técnico para o backend e as migrações Flyway. Definir backup, retenção e teste de restauração com a equipe responsável. A hospedagem pode usar a plataforma MySQL já administrada pela TI. |
| Entrada em produção | Carregar o catálogo real e as atribuições validadas. Usar dados fictícios apenas em dev/teste. Homologar primeiro acesso, repetição do login, perda do papel administrativo e reserva concorrente com contas de teste. O MySQL temporário da CI serve apenas à execução da esteira. |

O backend oferece administração de mesas em `/api/admin/mesas`, restrita a `ADMIN`,
e listagem de usuários ativos em `/api/admin/usuarios`. `MesaAdminService` implementa
atribuição, troca, desfixação e ativação com transações e locks compatíveis com a reserva comum.
A persistência de mesas e reservas passa por portas em `port/out` e adaptadores JPA em
`infrastructure/persistence`. O catálogo administrativo inclui o responsável e
`/api/mesas/minha-fixa` devolve a atribuição da pessoa autenticada.

### Atualização de bancos com históricos Flyway diferentes

Antes do deploy, consulte `SELECT version, script FROM flyway_schema_history ORDER BY installed_rank`.

- Banco novo ou com `V5__atribuicao_mesas.sql` usa os perfis habituais.
- Banco com `V5__responsavel_mesa_fixa.sql` usa o perfil adicional `historico-main`.
  Mantenha-o nas próximas inicializações. Em desenvolvimento com os seeds antigos,
  configure `SPRING_PROFILES_ACTIVE=dev,historico-main`. Na hospedagem, acrescente
  `historico-main` ao final dos perfis do ambiente.
- Se o banco só tiver seeds anteriores à V5, `V3__mesa_inativa_demonstracao.sql`
  identifica a linhagem histórica da main. Bancos apenas com a V1 podem seguir o caminho padrão.

Os dois históricos conservam os scripts aplicados e convergem para as colunas de
autoria, idempotência e identidade Microsoft. As próximas migrações comuns devem
ser adicionadas em `db/migration/comum`. O histórico da main também conserva sua
restrição de banco para o responsável de mesa fixa ativa. Nos dois históricos,
as APIs de administração verificam essa regra antes de salvar.

## Integração contínua

GitHub Actions executa dois jobs independentes em pushes e pull requests para `main` e `develop`:

- Backend: Java 21, cache Maven, MySQL 8.4 isolado e `./mvnw --batch-mode verify` (testes H2/MySQL e empacotamento).
- Frontend: Node.js 22, cache npm, `npm ci`, `npm run build` e `npm test -- --watch=false`.

O teste de inicialização abre o servidor em porta aleatória e comprova que o contexto carrega sem serviços externos. Há testes de autenticação, catálogo, persistência e confirmação diária, incluindo concorrência e rollback. O CI provisiona o MySQL de testes sem depender de `.env` ou secrets externos.
