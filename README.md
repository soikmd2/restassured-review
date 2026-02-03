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
src/test/java/com/example/restassured/
  ├── clients/              # API clients (camada de abstração)
  ├── config/               # Configurações (baseUrl, ambientes, etc.)
  ├── exceptions/           # Exceções customizadas
  ├── helpers/              # Utilitários (retry, generators, etc.)
  ├── models/               # POJOs com Lombok (request/response)
  ├── specs/                # RequestSpec/ResponseSpec reutilizáveis
  ├── tests/                # Testes organizados por categoria
  │   ├── categories/       # Anotações de tags (@Smoke, @Regression)
  │   └── examples/         # Exemplos de best practices
  └── validators/           # Validadores customizados

src/test/resources/
  ├── environments/         # Configs por ambiente (dev, qa, prod)
  ├── schemas/              # JSON schemas para contract testing
  └── testdata/             # Payloads e dados estáticos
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

---

# Best Practices

Esta seção documenta as melhores práticas implementadas neste projeto para testes de API REST com RestAssured.

## 1. Estrutura de Diretórios

O projeto segue uma estrutura organizada que separa responsabilidades:

**Benefícios:**
- Separação clara de responsabilidades
- Fácil navegação e manutenção
- Testes isolados e reutilizáveis
- Suporte a múltiplos ambientes

## 2. Padrões de Projeto

### 2.1 Builder Pattern (Lombok)

Todos os models usam `@Builder` para construção fluente:

```java
BookingRequest booking = BookingRequest.builder()
  .firstname("John")
  .lastname("Doe")
  .totalprice(123)
  .depositpaid(true)
  .bookingdates(BookingDates.builder()
    .checkin("2024-01-01")
    .checkout("2024-01-05")
    .build())
  .build();
```

**Vantagens:**
- Código mais legível
- Menos propenso a erros
- Permite criação parcial de objetos

### 2.2 Client Pattern

Clients abstraem chamadas HTTP e fornecem API limpa:

```java
public class BookingClient {
  public int createBooking(BookingRequest request) {
    return given().spec(requestSpec())
      .body(request)
    .when()
      .post("/booking")
    .then()
      .statusCode(200)
      .extract().as(BookingResponse.class)
      .getBookingid();
  }
}
```

**Vantagens:**
- Reutilização de código
- Testes mais limpos e focados
- Facilita refatoração

### 2.3 Page Object Pattern Adaptado

Specs centralizam configurações comuns:

```java
public static RequestSpecification requestSpec() {
  return new RequestSpecBuilder()
    .setBaseUri(ApiConfig.baseUrl())
    .setContentType(ContentType.JSON)
    .addFilter(logOnFailure())
    .build();
}
```

## 3. Configuração de Ambientes

Suporte a múltiplos ambientes via properties:

```bash
# Dev (padrão)
mvn test

# QA
mvn test -Denv=qa

# Override específico
mvn test -Dapi.baseUrl=https://custom.api.com
```

**Hierarquia de configuração:**
1. System Properties (`-D`)
2. Environment Variables
3. Properties File (env-specific)

## 4. Geração de Dados de Teste

Use `TestDataGenerator` (DataFaker) para dados realistas:

```java
BookingRequest booking = BookingRequest.builder()
  .firstname(TestDataGenerator.firstName())
  .lastname(TestDataGenerator.lastName())
  .totalprice(TestDataGenerator.randomPrice(100, 1000))
  .bookingdates(BookingDates.builder()
    .checkin(TestDataGenerator.futureDate(10))
    .checkout(TestDataGenerator.futureDate(15))
    .build())
  .build();
```

**Benefícios:**
- Dados variados a cada execução
- Detecta edge cases
- Testes mais robustos

## 5. Validações e Assertions

### 5.1 AssertJ (Fluent Assertions)

```java
assertThat(bookingId)
  .as("Booking ID should be positive")
  .isPositive()
  .isGreaterThan(0);

assertThat(booking.getFirstname())
  .isNotBlank()
  .hasSize(10)
  .startsWith("J");
```

### 5.2 Custom Validators

```java
// Validação fluente de resposta
ResponseValidator.validate(response)
  .statusCode(200)
  .contentType("application/json")
  .responseTimeBelow(2000)
  .jsonPathExists("bookingid")
  .jsonArrayNotEmpty("$");

// Validação de regras de negócio
BookingValidator.validate(booking);
```

## 6. Tratamento de Erros

Exceções customizadas com contexto:

```java
try {
  booking.getBooking(999999);
} catch (ResourceNotFoundException e) {
  // Exception já contém status code e response body
  System.out.println(e.getStatusCode());
  System.out.println(e.getResponseBody());
}
```

## 7. Retry Logic

Para APIs instáveis:

```java
Response response = RetryHelper.retryRequest(
  () -> given().spec(requestSpec()).get("/booking"),
  maxAttempts: 3,
  delayMillis: 1000
);

// Ou com backoff exponencial
Response response = RetryHelper.retryWithBackoff(
  () -> given().spec(requestSpec()).get("/booking"),
  maxAttempts: 3,
  initialDelayMillis: 500
);
```

## 8. Categorização de Testes (Tags)

Use tags para executar subconjuntos:

```java
@TestTags.Smoke
@TestTags.Crud
@Test
void criticalFlowTest() { }
```

Execução seletiva:

```bash
# Apenas smoke tests
mvn test -Dgroups="smoke"

# Smoke e regression
mvn test -Dgroups="smoke | regression"

# Tudo exceto slow
mvn test -DexcludedGroups="slow"
```

## 9. Relatórios com Allure

Anotações para relatórios ricos:

```java
@Epic("Booking Management")
@Feature("CRUD Operations")
@Story("Create booking")
@Severity(SeverityLevel.CRITICAL)
@Test
void testBooking() {
  step("Create booking", () -> {
    // test code
  });
}
```

Gerar relatório:

```bash
mvn clean test
mvn allure:serve
```

## 10. Execução Paralela

Configurado no `pom.xml` para execução paralela dinâmica:

```xml
<properties>
  <property>
    <name>junit.jupiter.execution.parallel.enabled</name>
    <value>true</value>
  </property>
</properties>
```

**Atenção:** Garanta que testes sejam independentes e thread-safe!

## 11. Contract Testing

JSON Schema validation:

```java
given().spec(requestSpec())
.when()
  .get("/booking/{id}", bookingId)
.then()
  .body(matchesJsonSchemaInClasspath("schemas/booking.schema.json"));
```

**Benefícios:**
- Detecta breaking changes
- Documenta contrato da API
- Valida tipos e estrutura

## 12. Logging Inteligente

Log apenas em falhas (reduz ruído no CI):

```java
private static Filter logOnFailure() {
  return (req, res, ctx) -> {
    Response response = ctx.next(req, res);
    if (response.statusCode() >= 400) {
      new RequestLoggingFilter(System.out).filter(req, res, ctx);
      new ResponseLoggingFilter(System.out).filter(req, res, ctx);
    }
    return response;
  };
}
```

## 13. Libs Recomendadas

Este projeto já inclui:

| Lib | Propósito | Benefício |
|-----|-----------|-----------|
| **Rest Assured** | HTTP testing DSL | Sintaxe BDD fluente |
| **JUnit 5** | Test framework | Moderno, extensível |
| **AssertJ** | Assertions | Mais legível que Hamcrest |
| **Lombok** | Reduce boilerplate | Menos código, mais produtividade |
| **Allure** | Test reporting | Relatórios visuais e detalhados |
| **DataFaker** | Test data generation | Dados realistas e variados |
| **Jackson** | JSON ser/deser | Integração POJO automática |
| **JSON Schema Validator** | Contract testing | Validação de contratos |

## 14. Checklist de Boas Práticas

- [ ] Testes são independentes (podem rodar em qualquer ordem)
- [ ] Dados sensíveis em env vars (nunca hardcoded)
- [ ] Specs reutilizáveis para requests comuns
- [ ] Validações expressivas (AssertJ/Validators)
- [ ] Tags para categorização (@Smoke, @Regression)
- [ ] Contract tests para endpoints críticos
- [ ] Logs apenas em falhas (ou via debug flag)
- [ ] Retry logic para APIs instáveis
- [ ] Relatórios (Allure) configurados
- [ ] README atualizado com exemplos

## 15. Exemplos de Uso

Veja exemplos completos em:
- `EnhancedBookingTest.java` - Demonstra todas as best practices

Execute:

```bash
# Rodar exemplo específico
mvn test -Dtest=EnhancedBookingTest

# Rodar com Allure report
mvn clean test allure:serve

# Rodar apenas smoke tests
mvn test -Dgroups=smoke

# QA environment
mvn test -Denv=qa
```

---

## Recursos Adicionais

- [Rest Assured Documentation](https://rest-assured.io/)
- [Allure Framework](https://docs.qameta.io/allure/)
- [AssertJ Guide](https://assertj.github.io/doc/)
- [JUnit 5 User Guide](https://junit.org/junit5/docs/current/user-guide/)
- [JSON Schema](https://json-schema.org/)
