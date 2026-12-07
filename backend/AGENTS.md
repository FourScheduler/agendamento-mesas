# Backend

- Java 21, Spring Boot 4.1 e Maven.
- Pacote base: `br.com.foursys.agendamento_mesas`.
- Porta local padrão: 8081.
- Configuração opcional em `.env`, com exemplo versionado em `.env.example`.
- MySQL e Flyway mantêm identidades e reservas. Mudanças de vínculo ou credencial devem preservar IDs referenciados por reservas e mesas fixas. Consulte o [modelo de dados](../docs/modelo-dados-mvp.md).
- Para login corporativo e perfil, confira `MicrosoftSsoConfig`, `MicrosoftSsoController`, `AuthService` e os [contratos da API](../docs/contratos-api-mvp.md). Valide as alterações com `MicrosoftSsoTests` e, para unicidade e migrações, com o schema MySQL de teste descrito no [README](../README.md).
- Use controllers para HTTP, services para regras e DTOs/records para contratos. Use injeção por construtor e validação de entrada.
- Execute `./mvnw test` ou `.\mvnw.cmd test` após mudanças relacionadas ao backend.
