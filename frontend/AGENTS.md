# Frontend

- Angular 21, TypeScript, CSS e componentes standalone.
- Porta local padrão: 4201; proxy `/api` e `/oauth2/authorization` para `http://localhost:8081`.
- As telas de login, planta, lista, administração e Minhas reservas usam `core/`, `shared/` e `features/`.
- No fluxo Microsoft, inicie o login pela API de Mesas, preserve o retorno à tela e apresente o perfil entregue pelo backend. Ao alterar o login, valide retorno, cancelamento, falha e navegação de `USUARIO` e `ADMIN`.
- O frontend consome somente a API própria. Nunca incluir chaves, senhas ou tokens em arquivos de ambiente Angular.
- Siga os tokens e as diretrizes nos [padrões visuais](../docs/padroes-visuais.md) ao criar telas.
- Execute `npm.cmd test -- --watch=false` e `npm.cmd run build` após mudanças.
