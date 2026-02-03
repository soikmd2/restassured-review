# Arquitetura do Projeto - RestAssured Training

Este documento descreve a arquitetura e decisões de design do projeto de treinamento RestAssured.

## Visão Geral

Este projeto segue uma arquitetura em camadas para testes de API REST, promovendo:
- **Separação de responsabilidades**
- **Reutilização de código**
- **Manutenibilidade**
- **Testabilidade**

## Diagrama de Camadas

```
┌─────────────────────────────────────────────┐
│         Tests Layer (JUnit 5)               │
│  - Smoke, CRUD, Contract, Negative Tests    │
└─────────────────┬───────────────────────────┘
                  │
┌─────────────────▼───────────────────────────┐
│         Clients Layer                       │
│  - AuthClient, BookingClient                │
│  - Abstrai lógica HTTP                      │
└─────────────────┬───────────────────────────┘
                  │
┌─────────────────▼───────────────────────────┐
│    Specs & Filters (RestAssured)           │
│  - RequestSpec, ResponseSpec                │
│  - Logging, Auth, Common Headers            │
└─────────────────┬───────────────────────────┘
                  │
┌─────────────────▼───────────────────────────┐
│         Support Layer                       │
│  - Models (POJOs com Lombok)                │
│  - Validators (Custom & ResponseValidator)  │
│  - Helpers (Retry, TestDataGenerator)       │
│  - Exceptions (Custom Exceptions)           │
│  - Config (Environment, API)                │
└─────────────────────────────────────────────┘
```

## Responsabilidades das Camadas

### 1. Tests Layer

**Responsabilidade:** Definir cenários de teste usando DSL fluente.

**Componentes:**
- `tests/` - Testes organizados por tipo
- `tests/categories/` - Anotações de tags (@Smoke, @Regression)
- `tests/examples/` - Exemplos de best practices

**Características:**
- Usa anotações Allure para documentação rica
- Aplica tags JUnit 5 para execução seletiva
- Foca no "o quê" testar, não no "como"

**Exemplo:**
```java
@TestTags.Smoke
@Epic("Booking Management")
@Test
void shouldCreateBooking() {
    BookingRequest booking = buildTestBooking();
    int id = bookingClient.createBooking(booking);
    assertThat(id).isPositive();
}
```

### 2. Clients Layer

**Responsabilidade:** Encapsular chamadas HTTP e fornecer API de alto nível.

**Componentes:**
- `AuthClient` - Autenticação
- `BookingClient` - Operações CRUD de bookings

**Características:**
- Retorna POJOs (não Response)
- Valida status codes internamente
- Lança exceções customizadas em falhas
- Usa specs reutilizáveis

**Exemplo:**
```java
public class BookingClient {
  public int createBooking(BookingRequest request) {
    BookingResponse response = given()
      .spec(ApiSpecs.requestSpec())
      .body(request)
    .when()
      .post("/booking")
    .then()
      .statusCode(200)
      .extract().as(BookingResponse.class);

    return response.getBookingid();
  }
}
```

### 3. Specs & Filters Layer

**Responsabilidade:** Centralizar configurações comuns de request/response.

**Componentes:**
- `ApiSpecs` - RequestSpec e ResponseSpec
- Custom Filters (log on failure, correlation ID)

**Características:**
- DRY (Don't Repeat Yourself)
- Logging condicional (apenas em falhas)
- Headers padrão (Content-Type, Correlation-ID)
- Object Mapper configurado (Jackson)

**Exemplo:**
```java
public static RequestSpecification requestSpec() {
  return new RequestSpecBuilder()
    .setBaseUri(ApiConfig.baseUrl())
    .setContentType(ContentType.JSON)
    .addFilter(logOnFailure())
    .build();
}
```

### 4. Support Layer

#### 4.1 Models (POJOs)

**Responsabilidade:** Representar contratos da API.

**Características:**
- Lombok annotations (@Data, @Builder, @AllArgsConstructor)
- Serialização/deserialização automática (Jackson)
- Builders fluentes para construção

#### 4.2 Validators

**Responsabilidade:** Validações customizadas e expressivas.

**Componentes:**
- `ResponseValidator` - Validações genéricas de resposta
- `BookingValidator` - Validações de domínio específicas

**Características:**
- Fluent interface
- Mensagens de erro descritivas
- Reutilizáveis

#### 4.3 Helpers

**Responsabilidade:** Funcionalidades auxiliares.

**Componentes:**
- `TestDataGenerator` - Gera dados realistas (DataFaker)
- `RetryHelper` - Retry logic com backoff
- `ResponseHelper` - Utilitários de resposta

#### 4.4 Exceptions

**Responsabilidade:** Exceções específicas de domínio.

**Componentes:**
- `ApiTestException` - Base exception
- `AuthenticationException` - Falhas de auth
- `ResourceNotFoundException` - 404s
- `SchemaValidationException` - Falhas de contrato

**Características:**
- Capturam contexto (status code, response body)
- Mensagens descritivas
- Hierarquia de exceções

#### 4.5 Config

**Responsabilidade:** Gerenciar configurações de ambiente.

**Componentes:**
- `EnvironmentConfig` - Carrega properties por ambiente
- `ApiConfig` - Configurações específicas da API

**Características:**
- Múltiplos ambientes (dev, qa, prod)
- Hierarquia: SysProps > EnvVars > Properties
- Type-safe getters (String, int, boolean)

## Fluxo de Execução

```
1. Teste invoca Client method
   ↓
2. Client usa ApiSpecs.requestSpec()
   ↓
3. RestAssured aplica filters (logging, headers)
   ↓
4. Request enviado para API
   ↓
5. Response recebido
   ↓
6. Filters processam response (log on failure)
   ↓
7. Client extrai POJO ou lança exception
   ↓
8. Teste recebe resultado e valida
```

## Decisões de Design

### Por que Lombok?

- **Reduz boilerplate:** Getters, setters, builders gerados automaticamente
- **Código mais limpo:** Foco na lógica, não em código repetitivo
- **Builders fluentes:** Construção de objetos mais legível

### Por que Clients em vez de RestAssured direto nos testes?

- **Abstração:** Testes não precisam conhecer detalhes HTTP
- **Reutilização:** Mesma lógica HTTP usada em múltiplos testes
- **Refatoração:** Mudanças na API afetam apenas clients
- **Testabilidade:** Clients podem ser mockados se necessário

### Por que Custom Validators?

- **Expressividade:** Validações legíveis e auto-documentadas
- **Reutilização:** Mesmas validações em múltiplos testes
- **Consistência:** Padrão de validação em todo o projeto
- **Mensagens:** Erros mais descritivos que assertions genéricos

### Por que Múltiplos Ambientes?

- **Flexibilidade:** Testes em dev, qa, staging, prod
- **CI/CD:** Diferentes pipelines usam diferentes envs
- **Segurança:** Credenciais separadas por ambiente
- **Realismo:** Testes contra ambientes reais

### Por que Allure?

- **Visualização:** Relatórios visuais e interativos
- **Rastreabilidade:** Liga testes a features/stories
- **Debugging:** Anexos (screenshots, logs, requests)
- **Histórico:** Trend de execuções ao longo do tempo

## Boas Práticas Implementadas

### 1. Princípio DRY (Don't Repeat Yourself)

- Specs reutilizáveis
- Clients compartilhados
- Test data factories

### 2. SOLID Principles

- **Single Responsibility:** Cada classe tem uma responsabilidade
- **Open/Closed:** Extensível via herança/composition
- **Liskov Substitution:** Exceções seguem hierarquia
- **Interface Segregation:** Validators focados
- **Dependency Inversion:** Testes dependem de abstrações (clients)

### 3. Fail Fast

- Validações no client
- Exceções customizadas
- Logs imediatos em falhas

### 4. Test Independence

- Sem estado compartilhado
- Cada teste cria seus dados
- Limpeza após execução (quando possível)

### 5. Logging Inteligente

- Log apenas em falhas
- Logs estruturados
- Correlation IDs para rastreamento

## Extensibilidade

### Adicionando Novo Endpoint

1. Criar POJO em `models/`
2. Criar client em `clients/`
3. Adicionar schema em `resources/schemas/` (opcional)
4. Escrever testes em `tests/`

### Adicionando Novo Ambiente

1. Criar `environments/{env}.properties`
2. Executar com `-Denv={env}`

### Adicionando Nova Validação

1. Adicionar método em `ResponseValidator` (genérico)
2. Ou criar novo validator em `validators/` (específico)

## Tecnologias e Versões

- **Java:** 17+
- **RestAssured:** 6.0.0
- **JUnit 5:** 5.10.2
- **AssertJ:** 3.25.3
- **Lombok:** 1.18.32
- **Allure:** 2.27.0
- **DataFaker:** 2.3.1
- **Jackson:** 2.17.2

## Referências

- [Rest Assured Documentation](https://rest-assured.io/)
- [JUnit 5 User Guide](https://junit.org/junit5/docs/current/user-guide/)
- [Clean Code Principles](https://www.amazon.com/Clean-Code-Handbook-Software-Craftsmanship/dp/0132350882)
- [Test Pyramid](https://martinfowler.com/articles/practical-test-pyramid.html)
