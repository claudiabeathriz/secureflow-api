# secureflow-api

Este repositório contém a API backend do projeto SecureFlow, desenvolvida com Spring Boot (Java). O projeto fornece autenticação baseada em JWT e persiste dados em um banco PostgreSQL.

## Visão geral do projeto

- Linguagem / Plataforma: Java 17+ / Spring Boot
- Gerenciamento de dependências e build: Maven (inclui wrappers `mvnw` / `mvnw.cmd`)
- Banco de dados: PostgreSQL (via Docker Compose)
- Autenticação: JWT (classes principais em `src/main/java/com/secureflow/secureflow_api/security`)
- Estrutura de pacotes (resumo):
  - `auth` — controllers e DTOs relacionados à autenticação
  - `user` — entidade, repositório e serviços de usuário
  - `incident` — entidade, enums e repositório para incidentes
  - `security` — `CustomUserDetailsService`, `JwtService`, `JwtAuthenticationFilter`, `SecurityConfig`
  - `exception` — tratamento global de exceções e classes de erro

Arquitetura: aplicação web RESTful com camadas típicas (Controller → Service → Repository) e segurança via filtro JWT que valida tokens em cada requisição.

## Arquivos importantes

- `docker-compose.yml` — define o serviço do PostgreSQL (já presente no projeto)
- `src/main/resources/application.yml` — configurações de datasource e JPA
- `src/main/resources/application.properties` — nome da aplicação e `jwt.secret` padrão
- `mvnw`, `mvnw.cmd` — wrappers do Maven para Linux/macOS e Windows

Observação: o `docker-compose.yml` atual traz apenas o serviço do PostgreSQL. As instruções abaixo mostram como iniciar o banco com Docker Compose e como rodar a aplicação localmente ou em um contêiner Docker.

## Requisitos

- Docker e Docker Compose (versão compatível com o campo `docker-compose.yml`)
- Java 17+ (apenas se for executar a aplicação localmente sem Docker)
- Maven (opcional se usar os wrappers `mvnw` / `mvnw.cmd`)

## Variáveis de ambiente / configurações padrão

Por padrão o projeto usa as seguintes configurações (veja `src/main/resources/application.yml` e `application.properties`):

- DB URL: `jdbc:postgresql://localhost:5432/secureflow`
- DB usuário: `secureflow_user`
- DB senha: `secureflow_pass`
- jwt.secret: `MinhaChaveSuperSecretaMinhaChaveSuperSecreta123456` (mude isso em produção)

Essas credenciais coincidem com o `docker-compose.yml` presente no repositório.

## Como subir o projeto (passo a passo)

Opção A — Iniciar apenas o banco de dados com Docker Compose e rodar a aplicação localmente

1. Na raiz do projeto, suba o PostgreSQL com Docker Compose:

```powershell
docker-compose up -d
```

2. Verifique se o container do Postgres está rodando:

```powershell
docker ps --filter "name=secureflow-postgres"
```

3. Execute a aplicação com Maven (Windows PowerShell):

```powershell
.\mvnw.cmd spring-boot:run
```

ou empacote e rode o jar:

```powershell
.\mvnw.cmd -DskipTests package
java -jar target\secureflow-api-0.0.1-SNAPSHOT.jar
```

A aplicação por padrão escuta na porta 8080 (configuração padrão do Spring Boot). Se necessário, ajuste `spring.datasource.*` ou `jwt.secret` em `src/main/resources/application.yml` / `application.properties` ou usando variáveis de ambiente.

Opção B — Rodar tudo com Docker (imagem da aplicação)

O repositório não contém uma `Dockerfile` para a aplicação por padrão. Abaixo segue um exemplo de `Dockerfile` e um `docker-compose.override.yml` que você pode criar na raiz para subir o Postgres e a API em contêineres.

Exemplo de `Dockerfile` (criar na raiz do projeto):

```dockerfile
FROM eclipse-temurin:17-jdk-jammy
WORKDIR /app
COPY target/secureflow-api-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.jar"]
```

Exemplo de `docker-compose.override.yml` (criar na raiz):

```yaml
version: '3.8'
services:
  app:
    build: .
    image: secureflow-api:latest
    container_name: secureflow-api
    depends_on:
      - postgres
    ports:
      - "8080:8080"
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/secureflow
      SPRING_DATASOURCE_USERNAME: secureflow_user
      SPRING_DATASOURCE_PASSWORD: secureflow_pass
      JWT_SECRET: MinhaChaveSuperSecretaMinhaChaveSuperSecreta123456
    restart: unless-stopped

  postgres:
    # mantido do docker-compose.yml principal
    image: postgres:16
    environment:
      POSTGRES_DB: secureflow
      POSTGRES_USER: secureflow_user
      POSTGRES_PASSWORD: secureflow_pass
    volumes:
      - postgres_data:/var/lib/postgresql/data

volumes:
  postgres_data:
```

Passos para criar a imagem e subir com Docker Compose:

1. Empacote a aplicação (gera o jar) localmente:

```powershell
.\mvnw.cmd -DskipTests package
```

2. Suba os serviços com Docker Compose (este comando vai usar `docker-compose.yml` e o `docker-compose.override.yml` se presente):

```powershell
docker-compose up -d --build
```

3. Verifique os logs do container da aplicação:

```powershell
docker logs -f secureflow-api
```

## Testes

Rodar testes com Maven (Windows PowerShell):

```powershell
.\mvnw.cmd test
```

## Observações de segurança e produção

- Não mantenha `jwt.secret` no controle de versão; use variáveis de ambiente ou serviço de gerenciamento de segredos em produção.
- Configure corretamente `spring.jpa.hibernate.ddl-auto` para ambientes de produção (evite `update` em bases críticas).
- Mude as credenciais do banco e utilize conexões TLS entre serviços quando necessário.

## Contato / Contribuição

Para contribuições, abra uma issue ou um pull request. Inclua descrições claras e testes quando possível.

---

Arquivo gerado automaticamente: README com instruções para desenvolvimento e deploy local usando Docker Compose.

