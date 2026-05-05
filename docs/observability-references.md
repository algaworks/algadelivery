# Referências: Observabilidade com OpenTelemetry + LGTM Stack

Conteúdos, documentações e ferramentas utilizadas como base para implementar
observabilidade nos microserviços do AlgaDelivery.

---

## Vídeo de referência

| Conteúdo | Link |
|---|---|
| Spring Boot 4 + OpenTelemetry — Dan Vega | https://www.youtube.com/watch?v=bPJZBGMiDg0 |

---

## Spring Boot

| Conteúdo | Link |
|---|---|
| Spring Boot Actuator (endpoints de saúde e métricas) | https://docs.spring.io/spring-boot/reference/actuator/index.html |
| Observabilidade com OpenTelemetry no Spring Boot 4 | https://docs.spring.io/spring-boot/reference/actuator/tracing.html |
| Micrometer (métricas + Prometheus) | https://docs.spring.io/spring-boot/reference/actuator/metrics.html |
| spring-boot-starter-opentelemetry | https://docs.spring.io/spring-boot/reference/actuator/tracing.html#actuator.micrometer-tracing.tracers |

---

## OpenTelemetry

| Conteúdo | Link |
|---|---|
| OpenTelemetry Java — Getting Started | https://opentelemetry.io/docs/languages/java/getting-started/ |
| OpenTelemetry Java Instrumentation | https://github.com/open-telemetry/opentelemetry-java-instrumentation |
| OTel Logback Appender (envio de logs via OTLP) | https://github.com/open-telemetry/opentelemetry-java-instrumentation/tree/main/instrumentation/logback/logback-appender-1.0/library |
| OTLP Exporter (protocolo de exportação) | https://opentelemetry.io/docs/specs/otlp/ |

---

## Stack LGTM (Grafana)

| Ferramenta | Descrição | Link |
|---|---|---|
| grafana/otel-lgtm | Imagem Docker all-in-one: Grafana + Loki + Tempo + Mimir + OTel Collector | https://github.com/grafana/docker-otel-lgtm |
| Grafana | Dashboards e visualização | https://grafana.com/docs/grafana/latest/ |
| Grafana Loki | Agregação de logs | https://grafana.com/docs/loki/latest/ |
| Grafana Tempo | Distributed tracing | https://grafana.com/docs/tempo/latest/ |
| Grafana Mimir | Métricas de longo prazo (compatível com Prometheus) | https://grafana.com/docs/mimir/latest/ |

---

## Prometheus

| Conteúdo | Link |
|---|---|
| Prometheus — Getting Started | https://prometheus.io/docs/introduction/overview/ |
| Configuração de scrape (prometheus.yml) | https://prometheus.io/docs/prometheus/latest/configuration/configuration/ |
| Micrometer Registry Prometheus | https://micrometer.io/docs/registry/prometheus |

---

## Dashboards Grafana utilizados

| Dashboard | ID | Link |
|---|---|---|
| JVM Micrometer | 4701 | https://grafana.com/grafana/dashboards/4701 |
| Spring Boot Statistics | 19004 | https://grafana.com/grafana/dashboards/19004 |

---

## Decisões de arquitetura

### Por que LGTM em vez de ELK?

O stack **ELK** (Elasticsearch + Logstash + Kibana) foi substituído pelo **LGTM**
(Loki + Grafana + Tempo + Mimir) pelos seguintes motivos:

- **Simplicidade**: o container `grafana/otel-lgtm` sobe toda a stack com um único serviço no Docker Compose
- **Integração nativa**: Grafana é o único frontend para logs (Loki), traces (Tempo) e métricas (Mimir/Prometheus)
- **Correlação automática**: ao clicar em um trace no Tempo é possível ver os logs correspondentes no Loki sem configuração extra
- **Alinhamento com o vídeo**: a stack demonstrada por Dan Vega usa LGTM
- **Menor consumo de recursos**: Loki armazena apenas índices de metadados, o conteúdo dos logs fica em object storage — muito mais leve que o Elasticsearch

O ELK permanece como alternativa válida quando há necessidade de busca full-text avançada nos logs.
