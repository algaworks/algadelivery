# Migração Spring Boot 3.5.3 → 4.0.5

Registro das mudanças necessárias para atualizar os microserviços `courier-management` e `delivery-tracking` do Spring Boot 3.5.3 para o 4.0.5.

## Contexto

Spring Boot 4 traz:
- **Spring Framework 7.0** (mínimo Java 17, recomendado Java 21)
- **Hibernate ORM 7.x** (mudanças no mapeamento de UUID e coleções)
- **Jakarta EE 11** (Persistence 3.2, Validation 3.1, Servlet 6.1)
- **Spring Kafka 4.x** (renomeação de propriedades de configuração)
- **Spring Data 4.x** (separador `_` em derived queries deprecated)

O projeto já estava em boa posição: usava `jakarta.*`, Java 21, `RestClient` e não tinha Spring Security, o que eliminou a maioria dos problemas típicos de migração.

---

## Mudanças realizadas

### 1. Versão do Spring Boot (`pom.xml` — ambos os serviços)

```xml
<!-- DE -->
<version>3.5.3</version>

<!-- PARA -->
<version>4.0.5</version>
```

**Arquivos:**
- `microservices/courier-management/pom.xml`
- `microservices/delivery-tracking/pom.xml`

Esta única mudança puxa transitivamente Spring Framework 7, Hibernate ORM 7, Spring Data 4, Spring Kafka 4 e Jakarta EE 11 via BOM. Não foi necessário pinnar nenhuma dependência manualmente — o Lombok resolveu na versão 1.18.44 (acima do mínimo 1.18.34 exigido).

---

### 2. `@OrderBy` em coleções `@OneToMany` com `List`

**Motivo:** Hibernate 7 é mais estrito quanto à distinção entre listas ordenadas (`@OrderColumn`) e bags não ordenados (`List` sem ordem explícita). Sem declarar intenção, o Hibernate pode emitir erros ou avisos em runtime.

**`Courier.java`** (`courier-management`):
```java
// ANTES
@OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, mappedBy = "courier")
private List<AssignedDelivery> pendingDeliveries = new ArrayList<>();

// DEPOIS
@OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, mappedBy = "courier")
@OrderBy
private List<AssignedDelivery> pendingDeliveries = new ArrayList<>();
```

**`Delivery.java`** (`delivery-tracking`):
```java
// ANTES
@OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, mappedBy = "delivery")
private List<Item> items = new ArrayList<>();

// DEPOIS
@OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, mappedBy = "delivery")
@OrderBy
private List<Item> items = new ArrayList<>();
```

---

### 3. Derived queries com `_` → `@Query` explícita

**Motivo:** Spring Data 4 depreca o uso de `_` como separador de path em derived query methods (ex: `findByPendingDeliveries_id`).

**`CourierRepository.java`** (`courier-management`):
```java
// ANTES
boolean existsByPendingDeliveries_id(UUID deliveryId);
Optional<Courier> findByPendingDeliveries_id(UUID deliveryId);

// DEPOIS
@Query("SELECT CASE WHEN COUNT(c) > 0 THEN TRUE ELSE FALSE END FROM Courier c JOIN c.pendingDeliveries d WHERE d.id = :deliveryId")
boolean existsByPendingDeliveries_id(@Param("deliveryId") UUID deliveryId);

@Query("SELECT c FROM Courier c JOIN c.pendingDeliveries d WHERE d.id = :deliveryId")
Optional<Courier> findByPendingDeliveries_id(@Param("deliveryId") UUID deliveryId);
```

Os nomes dos métodos foram mantidos para não exigir alteração nos call sites.

---

### 4. Propriedades Kafka (`application.yml` — ambos os serviços)

**Motivo:** Spring Kafka 4 depreca `bootstrap-servers` aninhado em `consumer`/`producer`. No consumer, as propriedades `spring.json.trusted.packages` e `spring.json.type.mapping` passam a usar o escopo `.value.` para evitar ambiguidade.

**`courier-management/application.yml`:**
```yaml
# ANTES
spring:
  kafka:
    consumer:
      bootstrap-servers: localhost:9092
      properties:
        spring.json.trusted.packages: '*'
        spring.json.type.mapping: ...

# DEPOIS
spring:
  kafka:
    bootstrap-servers: localhost:9092      # movido para o nível raiz
    consumer:
      properties:
        spring.json.value.trusted.packages: '*'     # escopo .value.
        spring.json.value.type.mapping: ...          # escopo .value.
```

**`delivery-tracking/application.yml`:**
```yaml
# ANTES
spring:
  kafka:
    producer:
      bootstrap-servers: localhost:9092

# DEPOIS
spring:
  kafka:
    bootstrap-servers: localhost:9092      # movido para o nível raiz
    producer:
      # bootstrap-servers removido daqui
```

---

### 5. `KafkaTemplate` — ajustar tipo genérico

**Motivo:** No Spring Kafka 4, o bean auto-configurado é `KafkaTemplate<Object, Object>`. Injetar `KafkaTemplate<String, Object>` falha com `NoSuchBeanDefinitionException` porque a verificação de tipos genéricos ficou mais estrita.

**`IntegrationEventPublisherKafkaImpl.java`** (`delivery-tracking`):
```java
// ANTES
private final KafkaTemplate<String, Object> kafkaTemplate;
// ...
SendResult<String, Object> result = kafkaTemplate.send(topicName, key, event).join();

// DEPOIS
private final KafkaTemplate<Object, Object> kafkaTemplate;
// ...
SendResult<Object, Object> result = kafkaTemplate.send(topicName, key, event).join();
```

O comportamento é idêntico: `String` é um `Object`, então o `.send(topic, key, event)` continua funcionando normalmente. `SendResult` carrega os mesmos tipos genéricos do `KafkaTemplate`, então ambas as linhas precisam ser atualizadas juntas.

Além disso, no Spring Boot 4 a autoconfiguration do Kafka foi extraída do `spring-boot-autoconfigure` para um módulo dedicado: **`org.springframework.boot:spring-boot-kafka`**. Esse módulo não é transitivo via `spring-kafka` — precisa ser declarado explicitamente no `pom.xml`. Sem ele, `ProducerFactory` e `KafkaTemplate` simplesmente não são registrados no contexto.

**`pom.xml`** (`courier-management` e `delivery-tracking`):
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-kafka</artifactId>
</dependency>
```

O pacote de `KafkaProperties` e `KafkaAutoConfiguration` também mudou:
- Spring Boot 3: `org.springframework.boot.autoconfigure.kafka.*`
- Spring Boot 4: `org.springframework.boot.kafka.autoconfigure.*`

---

### 6. Serializers/Deserializers Kafka — migrar para Jackson 3

**Motivo:** Spring Boot 4 migrou para **Jackson 3** (`tools.jackson.*`). Jackson 2 (`com.fasterxml.jackson.*`) está disponível apenas em escopo `test`. Os serializers `JsonSerializer` e `JsonDeserializer` do Spring Kafka usam Jackson 2 internamente e falham em runtime com `ClassNotFoundException: com.fasterxml.jackson.databind.JavaType`.

Spring Kafka 4 fornece versões equivalentes baseadas em Jackson 3:

**`courier-management/application.yml`** (consumer):
```yaml
# ANTES
spring.deserializer.value.delegate.class: org.springframework.kafka.support.serializer.JsonDeserializer
spring.json.type.mapping: >
  delivery-started-event:com.fasterxml.jackson.databind.JsonNode, ...

# DEPOIS
spring.deserializer.value.delegate.class: org.springframework.kafka.support.serializer.JacksonJsonDeserializer
spring.json.type.mapping: >
  delivery-started-event:tools.jackson.databind.JsonNode, ...
```

**`delivery-tracking/application.yml`** (producer):
```yaml
# ANTES
value-serializer: org.springframework.kafka.support.serializer.JsonSerializer

# DEPOIS
value-serializer: org.springframework.kafka.support.serializer.JacksonJsonSerializer
```

`JacksonJsonDeserializer` e `JacksonJsonSerializer` usam `tools.jackson.databind.*` (Jackson 3) disponível em compile scope no Spring Boot 4. As chaves de propriedade (`spring.json.trusted.packages`, `spring.json.type.mapping`) não mudaram.

---

### 6. `RestClient.Builder` — remover injeção, usar método estático

**Motivo:** No Spring Boot 4, `RestClient.Builder` deixou de ser auto-configurado como bean pelo `RestClientAutoConfiguration`. Injetar `RestClient.Builder` como parâmetro de `@Bean` falha com `NoSuchBeanDefinitionException`.

**`RestClientConfig.java`** (`delivery-tracking`):
```java
// ANTES
@Bean
public CourierAPIClient courierAPIClient(RestClient.Builder builder) {
    RestClient restClient = builder.baseUrl("http://localhost:8081").build();

// DEPOIS
@Bean
public CourierAPIClient courierAPIClient() {
    RestClient restClient = RestClient.builder().baseUrl("http://localhost:8081").build();
```

---

## O que NÃO precisou mudar

| Área | Motivo |
|------|--------|
| Imports `jakarta.*` | Já migrados do `javax.*` na versão 3.x |
| `ApiExceptionHandler` (ambos) | API do `ResponseEntityExceptionHandler` mantida no Spring Framework 7 |
| `CourierAPIClient` | `HttpServiceProxyFactory` e `RestClientAdapter` mantidos no Framework 7 |
| `IntegrationEventPublisherKafkaImpl` | `CompletableFuture.join()` sobre `KafkaTemplate.send()` continua funcional |
| Event handlers e domain events | `AbstractAggregateRoot` e `registerEvent` mantidos no Spring Data 4 |
| Maven wrapper (3.9.10) | Satisfaz o requisito mínimo do Spring Boot 4 (Maven 3.6.3+) |
| Docker Compose (infra) | PostgreSQL 17, Kafka 3.7, PgAdmin e Kafka UI — todos compatíveis |
| Dependências do `pom.xml` | Nenhuma versão explícita necessária, BOM gerencia tudo |

---

## Ponto de atenção pós-migração: UUID no PostgreSQL

**Hibernate 7 mapeia `UUID` para o tipo nativo `uuid` do PostgreSQL por padrão**, ao contrário do Hibernate 6 que usava `varchar(36)`.

Se o banco foi criado com `ddl-auto: update` via Spring Boot 3.x, as colunas `id` podem ser `varchar(36)`. Nesse caso, adicionar em ambos os `application.yml` para manter compatibilidade:

```yaml
spring:
  jpa:
    properties:
      hibernate:
        type:
          preferred_uuid_jdbc_type: CHAR
```

Para verificar o tipo atual no banco:
```sql
SELECT table_name, column_name, data_type
FROM information_schema.columns
WHERE column_name = 'id'
  AND table_name IN ('courier', 'assigned_delivery', 'delivery', 'item');
```

Se retornar `uuid` → nenhuma ação. Se retornar `character varying` → adicionar a propriedade acima ou migrar as colunas para o tipo `uuid`.
