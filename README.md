# Rest Assured Training Starter (Java + JUnit 5)

Starter repo para estudar **Rest Assured** com trilha incremental (intro → avançado),
incluindo exemplos, exercícios, estrutura de projeto e testes cobrindo:
- Getting started
- Setup/Specs reutilizáveis
- Auth (token via /auth e uso via Cookie)
- CRUD
- Contract (JSON Schema)
- Logs apenas quando falha

> API alvo (treino): **Restful-Booker** (pública). Em CI real, prefira ambiente controlado/stub.

## Requisitos
- Java 17+
- Maven 3.9+

## Executar
```bash
mvn test
```

### Base URL (opcional)
Por padrão:
- `https://restful-booker.herokuapp.com`

Override:
```bash
mvn -Dapi.baseUrl=https://restful-booker.herokuapp.com test
```

## Estrutura
```
src/test/java/com/example/restassured
  config/       -> leitura de config (baseUrl etc.)
  specs/        -> Request/Response specs e filtros
  clients/      -> clients finos para endpoints (Auth/Booking)
  models/       -> POJOs (request/response)
  tests/        -> testes (smoke, CRUD, contract, negativos)
src/test/resources
  schemas/      -> JSON schemas
  testdata/     -> payloads estáticos (opcional)
```

## Guia de estudo (sugestão)
### Módulo 1 — Intro
- Rode `BookingSmokeTest`
- Entenda `given/when/then`, status + content-type + asserts básicos

**Exercícios**
1) Adicione query params no `/booking` e valide resposta 200.
2) Crie um teste negativo para endpoint inexistente (404).

### Módulo 2 — Specs e DRY
- Veja `ApiSpecs` e como os testes usam `.spec(...)`
- Use `log().ifValidationFails()` (evitar barulho no CI)

**Exercícios**
1) Garanta que todos os testes usam `ApiSpecs.requestSpec()`.
2) Adicione header default de tracing (ex.: `X-Correlation-Id` com UUID).

### Módulo 3 — Auth + CRUD (capstone)
- Veja `BookingCrudTest`: cria booking, busca, atualiza e deleta (auth)

**Exercícios**
1) Faça um `@BeforeEach` que cria booking e um `@AfterEach` que tenta deletar.
2) Expanda negativos: 401 quando faltar token; 405 para métodos não suportados.

### Módulo 4 — Contract tests
- Veja `SchemaContractTest` com `json-schema-validator`

**Exercícios**
1) Ajuste o schema para ser mais estrito (required fields + types).
2) Separe schemas por versão (ex.: `v1/`).

## Notas importantes
- APIs públicas podem oscilar; se falhar, reexecute e investigue com logs on fail.
- Não commite segredos. Para APIs reais, use env vars e secret manager.
