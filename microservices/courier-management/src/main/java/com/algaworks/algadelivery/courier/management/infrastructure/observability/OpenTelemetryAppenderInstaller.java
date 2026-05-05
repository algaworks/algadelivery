package com.algaworks.algadelivery.courier.management.infrastructure.observability;

import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.instrumentation.logback.appender.v1_0.OpenTelemetryAppender;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class OpenTelemetryAppenderInstaller implements ApplicationRunner {

    private final OpenTelemetry openTelemetry;

    public OpenTelemetryAppenderInstaller(OpenTelemetry openTelemetry) {
        this.openTelemetry = openTelemetry;
    }

    @Override
    public void run(ApplicationArguments args) {
        OpenTelemetryAppender.install(openTelemetry);
    }
}
