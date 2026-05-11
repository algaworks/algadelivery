# Referências: Observabilidade com Elastic Stack (ELK + OTel Java Agent)

Conteúdos, documentações e ferramentas utilizadas como base para implementar
observabilidade com OpenTelemetry + Elastic Stack nos microserviços do AlgaDelivery.

---

## Arquitetura implementada

```
Apps (rodando localmente no Windows)
  ├── OTel Java Agent (-javaagent na JVM)
  │     → OTLP HTTP → localhost:8200 (APM Server)
  │     → Elasticsearch → Kibana
  │     (traces + logs)
  │
  └── /actuator/prometheus
        → Prometheus scraping
        → Grafana
        (métricas JVM + aplicação)
```

---

## ⚠️ Dependência: Download do OTel Java Agent

O OpenTelemetry Java Agent **não é uma dependência Maven/Gradle** — ele deve ser
baixado manualmente e referenciado como `-javaagent` na inicialização da JVM.

| Item | Detalhe |
|------|---------|
| Versão utilizada | 2.16.0 |
| Caminho no projeto | `observability/elastic/opentelemetry-javaagent-2.16.0.jar` |
| Download (Maven Central) | https://repo1.maven.org/maven2/io/opentelemetry/javaagent/opentelemetry-javaagent/2.16.0/opentelemetry-javaagent-2.16.0.jar |
| Release Notes | https://github.com/open-telemetry/opentelemetry-java-instrumentation/releases/tag/v2.16.0 |

> O arquivo `.jar` está no `.gitignore`. Cada desenvolvedor deve baixá-lo
> localmente antes de iniciar os serviços com o agent.

**Comando PowerShell para download:**
```powershell
Invoke-WebRequest `
  -Uri "https://repo1.maven.org/maven2/io/opentelemetry/javaagent/opentelemetry-javaagent/2.16.0/opentelemetry-javaagent-2.16.0.jar" `
  -OutFile "observability/elastic/opentelemetry-javaagent-2.16.0.jar"
```

---

## Configuração do Agent — IntelliJ Run Configurations

Adicionar no campo **VM options** de cada serviço em **Run > Edit Configurations**:

**delivery-tracking:**
```
-javaagent:E:/Projetos/AlgaWorks/algadelivery/observability/elastic/opentelemetry-javaagent-2.16.0.jar
-Dotel.service.name=delivery-tracking
-Dotel.exporter.otlp.endpoint=http://localhost:8200
-Dotel.logs.exporter=otlp
-Dotel.metrics.exporter=none
-Dotel.traces.exporter=otlp
```

**courier-management:**
```
-javaagent:E:/Projetos/AlgaWorks/algadelivery/observability/elastic/opentelemetry-javaagent-2.16.0.jar
-Dotel.service.name=courier-management
-Dotel.exporter.otlp.endpoint=http://localhost:8200
-Dotel.logs.exporter=otlp
-Dotel.metrics.exporter=none
-Dotel.traces.exporter=otlp
```

> `otel.metrics.exporter=none` porque as métricas são coletadas pelo Prometheus
> via `/actuator/prometheus` — sem duplicação.

---

## OTel Java Agent

| Conteúdo | Link |
|----------|------|
| Repositório oficial | https://github.com/open-telemetry/opentelemetry-java-instrumentation |
| Getting Started | https://opentelemetry.io/docs/zero-code/java/agent/ |
| Configuração (todas as propriedades) | https://opentelemetry.io/docs/zero-code/java/agent/configuration/ |
| Frameworks suportados (Spring Boot, Kafka, JPA) | https://github.com/open-telemetry/opentelemetry-java-instrumentation/blob/main/docs/supported-libraries.md |
| Download — Maven Central | https://repo1.maven.org/maven2/io/opentelemetry/javaagent/opentelemetry-javaagent/ |

---

## Elastic APM Server

| Conteúdo | Link |
|----------|------|
| APM Server — Overview | https://www.elastic.co/guide/en/apm/guide/current/apm-overview.html |
| Suporte nativo a OTLP | https://www.elastic.co/guide/en/apm/guide/current/open-telemetry.html |
| APM Server Docker | https://www.elastic.co/guide/en/apm/guide/current/running-on-docker.html |

---

## Elasticsearch

| Conteúdo | Link |
|----------|------|
| Elasticsearch — Getting Started | https://www.elastic.co/guide/en/elasticsearch/reference/current/getting-started.html |
| Docker — Executar sem segurança (dev) | https://www.elastic.co/guide/en/elasticsearch/reference/current/docker.html |
| Cluster Health API | https://www.elastic.co/guide/en/elasticsearch/reference/current/cluster-health.html |

---

## Kibana

| Conteúdo | Link |
|----------|------|
| Kibana APM UI | https://www.elastic.co/guide/en/kibana/current/apm-ui.html |
| Trace waterfall | https://www.elastic.co/guide/en/kibana/current/apm-traces.html |
| Logs no APM (correlação trace + log) | https://www.elastic.co/guide/en/kibana/current/apm-logs.html |

---

## Prometheus + Grafana

| Conteúdo | Link |
|----------|------|
| Prometheus — Getting Started | https://prometheus.io/docs/introduction/overview/ |
| Configuração de scrape (prometheus.yml) | https://prometheus.io/docs/prometheus/latest/configuration/configuration/ |
| Micrometer Registry Prometheus | https://micrometer.io/docs/registry/prometheus |
| Grafana — Documentação | https://grafana.com/docs/grafana/latest/ |

---

## Decisões de arquitetura

### Por que OTel Java Agent em vez do Elastic APM Agent?

O **Elastic APM Agent 1.53.0** foi avaliado e descartado por incompatibilidade com
Spring Boot 4 (Spring Framework 7 + Hibernate 7): não conseguia identificar rotas
Spring MVC nem criar sub-spans para JPA e Kafka.

O **OTel Java Agent 2.16.0** é mantido pela comunidade OpenTelemetry e tem suporte
nativo ao Spring Boot 4, gerando traces completos com sub-spans de HTTP, JPA/SQL
e Kafka automaticamente.

### Por que o APM Server recebe OTLP diretamente?

O Elastic APM Server 8.x tem suporte nativo a OTLP na porta 8200. Não é necessário
nenhum coletor intermediário — o agent envia direto para o APM Server, que armazena
no Elasticsearch e expõe via Kibana APM.

### Por que Prometheus + Grafana para métricas e não ELK?

O `micrometer-registry-prometheus` já expõe métricas JVM e de aplicação via
`/actuator/prometheus`. Manter o Prometheus + Grafana evita duplicação e aproveita
a infraestrutura já existente. O OTel Java Agent está configurado com
`otel.metrics.exporter=none` para não duplicar métricas no ELK.

### Comparação com a branch LGTM (branch anterior)

| Critério | LGTM (branch anterior) | ELK + OTel Agent (esta branch) |
|----------|------------------------|--------------------------------|
| Traces | Grafana Tempo | Kibana APM |
| Logs | Grafana Loki | Kibana (via APM Server) |
| Métricas | Grafana Mimir + Prometheus | Grafana + Prometheus |
| Instrumentação | Spring OTel SDK (dependência Maven) | OTel Java Agent (JAR externo) |
| Sub-spans JPA/Kafka | Automático via SDK | Automático via agent bytecode |
| Setup | Zero-code (auto-config Spring) | Download manual do JAR |
