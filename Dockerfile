FROM eclipse-temurin:25-jre AS builder
WORKDIR /application
COPY target/*.jar lwsapp.jar
RUN java -Djarmode=tools -jar lwsapp.jar extract --layers --destination extracted

FROM eclipse-temurin:25-jre
RUN apt-get update && apt-get install -y --no-install-recommends busybox \
    && rm -rf /var/lib/apt/lists/*
RUN useradd --system --uid 1001 spring
USER spring
WORKDIR /application
COPY --from=builder application/extracted/dependencies/ ./
COPY --from=builder application/extracted/spring-boot-loader/ ./
COPY --from=builder application/extracted/snapshot-dependencies/ ./
COPY --from=builder application/extracted/application/ ./
HEALTHCHECK CMD busybox wget -qO- http://localhost:8080/actuator/health || exit 1
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "lwsapp.jar"]