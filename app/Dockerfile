# Build stage
FROM maven:3.9-eclipse-temurin-23 AS builder
WORKDIR /app
COPY pom.xml .
COPY src ./src

# Compilar o projeto
RUN mvn clean package

# Runtime stage
FROM openjdk:23-slim
WORKDIR /app

# Criar usuário não-root
RUN groupadd -r javauser && useradd -r -g javauser javauser
USER javauser

# Copiar apenas o JAR construído
COPY --from=builder /app/target/*.jar app.jar

# Comando para executar a aplicação
ENTRYPOINT ["java", "-jar", "app.jar"]
