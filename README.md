# 🛒 Ecommerce System

Projeto backend para um sistema de e-commerce, utilizando tecnologias modernas e arquitetura limpa com **Spring Boot 3**, **Kafka**, **Elasticsearch**, **JWT**, entre outros.

---

## 🔧 Tecnologias Utilizadas

- Java 21 + Spring Boot 3
- Spring Data JPA (MySQL)
- Spring Security + JWT
- Spring Kafka
- Spring Data Elasticsearch
- MapStruct + Lombok
- Docker + Docker Compose
- Swagger OpenAPI

---

## 🚀 Como Rodar Localmente

### Pré-requisitos:
- Java 21
- Maven
- MySQL rodando em `localhost:3306`
- Kafka e Elasticsearch opcionais (via Docker)

### Passos:
```bash
# 1. Clone o projeto
git clone https://github.com/seu-usuario/ecommerce-system.git
cd ecommerce-system

# 2. Compile o projeto
./mvnw clean install

# 3. Rode a aplicação localmente
./mvnw spring-boot:run

Acesse: http://localhost:8081/swagger-ui.html

