# Módulo 2 – Serviço de Identidade com API Gateway

Este repositório implementa o **Módulo 2** do projeto final da Marcela: um **serviço de identidade** com **login/cadastro de usuário** e emissão de **tokens JWT**, exposto para o mundo através de um **API Gateway**.

A solução é organizada em **múltiplos módulos Maven** e segue **Arquitetura Limpa** e princípios **SOLID**, separando claramente:

- **Domínio (regras de negócio)** → `identity-domain`
- **Aplicação / Infraestrutura (Spring Boot)** → `identity-spring`
- **Borda / Gateway HTTP** → `edge-gateway`

Tecnologias principais:

- **Java 21**
- **Spring Boot 3.3.5**
- **Spring Security + BCrypt**
- **Spring Data JPA + PostgreSQL**
- **JWT (jjwt)**
- **Spring Cloud Gateway**
- **Docker Compose**

---

## 1. Visão Geral da Arquitetura

### 1.1 Módulos do projeto

- `identity-domain/`  
  Núcleo de domínio (sem Spring):
  - `UserAccount` – entidade de usuário.
  - `IIdentityService` – contrato para cadastro/login.
  - `IUserAccountRepository` – porta de saída para persistência.

- `identity-spring/`  
  Implementação do serviço de identidade em Spring Boot:
  - `IdentityServiceApplication` – aplicação principal.
  - `IdentityApi` – REST controller (`/api/v1/identity`).
  - DTOs (`LoginRequest`, `LoginResponse`, `SignupRequest`, `SignupResponse`).
  - `IdentityServiceImpl` – implementação da regra de negócio usando o domínio.
  - Infra:
    - Persistência: `UserAccountEntity`, `UserAccountRepositoryJpa`, `UserAccountRepositoryAdapter`.
    - Segurança: `JwtService` (gera token JWT), `SecurityConfig` (configuração HTTP e BCrypt).

- `edge-gateway/`  
  **API Gateway** baseado em **Spring Cloud Gateway**:
  - `EdgeGatewayApplication` – aplicação principal.
  - `GatewayInfoApi` – endpoint de saúde `/gateway/info`.
  - Rota definida em `application.properties`:
    - Porta: `9010`
    - Rota para identidade: `/api/v1/identity/**` → `http://mod2-identity:7000`

### 1.2 Visão de alto nível

Fluxo básico:

```text
Cliente → Gateway (9010) → Serviço de Identidade (7000) → PostgreSQL (identitydb)
````

* O **cliente** chama sempre o **Gateway**.
* O Gateway repassa as requisições de `/api/v1/identity/**` para o serviço `identity-spring`.
* O serviço de identidade lida com cadastro, login e geração de JWT, persistindo os dados no PostgreSQL.

---

## 2. Fluxo de Autenticação (Signup + Login + JWT)

1. **Cadastro (`/signup`)**

   * O cliente envia `username` e `password`.
   * A senha é **hashada com BCrypt**.
   * O domínio `UserAccount` é salvo via `IUserAccountRepository`.
   * É retornado um `SignupResponse` com `id`, `username` e uma mensagem.

2. **Login (`/login`)**

   * O cliente envia `username` e `password`.
   * O serviço busca o usuário via `IUserAccountRepository`.
   * Faz **validação da senha** com BCrypt.
   * Se credenciais forem válidas, `JwtService` gera um **token JWT** com expiração configurável.
   * O token é retornado em `LoginResponse.token`.

> Observação: hoje o JWT é emitido e pronto para ser usado em chamadas futuras (ex.: via `Authorization: Bearer <token>`). As rotas `/api/v1/identity/**` estão liberadas na configuração atual, mas a infraestrutura de segurança já está preparada para evolução.

---

## 3. Endpoints REST

Todos os endpoints abaixo são expostos via **Gateway** na porta `9010`.

### 3.1 Cadastro de usuário

* **URL (via Gateway)**:
  `POST http://localhost:9010/api/v1/identity/signup`

* **Request body (JSON)**:

```json
{
  "username": "marcela",
  "password": "minha-senha-segura"
}
```

* **Response body (exemplo)**:

```json
{
  "id": 1,
  "username": "marcela",
  "message": "User created successfully"
}
```

---

### 3.2 Login

* **URL (via Gateway)**:
  `POST http://localhost:9010/api/v1/identity/login`

* **Request body (JSON)**:

```json
{
  "username": "marcela",
  "password": "minha-senha-segura"
}
```

* **Response body (exemplo)**:

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9..."
}
```

Esse token é gerado pelo `JwtService` usando:

* `security.jwt.secret` – segredo HMAC configurado em `application.properties`.
* `security.jwt.expiration-ms` – tempo de expiração em milissegundos (padrão: 1 hora).

---

### 3.3 Endpoint de status do Gateway

* **URL**:
  `GET http://localhost:9010/gateway/info`

* **Resposta (texto simples)**:

```text
Project Final - API Gateway Active
```

---

## 4. Execução com Docker Compose

### 4.1 Pré-requisitos

* Docker + Docker Compose
* Java 21 (para build local, se desejar)
* Porta `9010` livre (Gateway)
* Porta `5434` livre (PostgreSQL do módulo 2)

### 4.2 Build da aplicação

Na raiz do repositório (`project-final-mod2`):

```bash
./mvnw clean package -DskipTests
```

Isso gera os artefatos:

* `identity-domain/target/identity-domain-1.0.0.jar`
* `identity-spring/target/identity-spring-1.0.0.jar`
* `edge-gateway/target/edge-gateway-0.0.1-SNAPSHOT.jar`

### 4.3 Subindo os containers

Ainda na raiz:

```bash
docker compose up -d --build
```

Serviços que sobem:

* `mod2-db` – PostgreSQL (`localhost:5434` → interno `5432`)
* `mod2-identity` – serviço de identidade (porta interna `7000`)
* `mod2-gateway` – API Gateway (`localhost:9010`)

Para verificar se o Gateway está de pé:

```bash
curl http://localhost:9010/gateway/info
```

---

## 5. Testando diretamente nos containers

### 5.1 Testar via host (recomendado)

Com tudo rodando, você pode testar **direto do host**, passando pelo Gateway:

```bash
# Cadastro
curl -X POST "http://localhost:9010/api/v1/identity/signup" \
  -H "Content-Type: application/json" \
  -d '{
        "username": "user.teste",
        "password": "123456"
      }'

# Login
curl -X POST "http://localhost:9010/api/v1/identity/login" \
  -H "Content-Type: application/json" \
  -d '{
        "username": "user.teste",
        "password": "123456"
      }'
```

### 5.2 Testar de dentro do container do Gateway (opcional)

Você também pode chamar o serviço internamente, a partir do container `mod2-gateway`:

```bash
docker exec -it mod2-gateway sh

# Dentro do container:
curl -X POST "http://mod2-identity:7000/api/v1/identity/signup" \
  -H "Content-Type: application/json" \
  -d '{
        "username": "user.interno",
        "password": "123456"
      }'
```

Isso demonstra a comunicação interna entre **Gateway → Identity Service** na rede `mod2net`.

---

## 6. Arquitetura Limpa e SOLID

Este módulo foi modelado para evidenciar **baixo acoplamento** e **alta coesão**, seguindo **Clean Architecture** e **SOLID**:

* **Separação de camadas**

  * O **domínio** (`identity-domain`) não conhece nada de Spring, HTTP ou banco de dados.
  * A **camada Spring** (`identity-spring`) implementa os contratos do domínio e orquestra infraestrutura (JPA, Security, JWT).
  * O **Gateway** é uma borda isolada que apenas roteia chamadas HTTP.

* **Ports & Adapters**

  * `IUserAccountRepository` é a **porta**;
    `UserAccountRepositoryAdapter` + `UserAccountRepositoryJpa` são os **adapters** concretos.
  * Isso permite trocar a implementação de persistência sem quebrar a lógica de negócio.

* **Princípios SOLID (exemplos)**:

  * **S – Single Responsibility**
    Cada classe tem uma responsabilidade clara (ex.: `JwtService` só cuida de tokens; `IdentityServiceImpl` cuida da regra de negócio de identidade; `UserAccountRepositoryAdapter` faz a ponte domínio ↔ JPA).
  * **O – Open/Closed**
    É possível adicionar novas regras de negócio ou novas fontes de dados implementando as interfaces de domínio, sem modificar código já existente.
  * **D – Dependency Inversion**
    O domínio depende de **abstrações** (`IUserAccountRepository`), e não das implementações concretas de banco.

---


