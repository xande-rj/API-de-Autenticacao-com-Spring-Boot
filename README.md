# 🔐 API de Autenticação com Spring Boot

## 📌 Sobre o projeto

API REST desenvolvida com Spring Boot que implementa autenticação e autorização utilizando JWT (JSON Web Token).

O projeto simula um sistema de usuários com controle de acesso baseado em roles (USER e ADMIN).

---

## 🚀 Tecnologias utilizadas

* Java 17
* Spring Boot
* Spring Security
* JWT
* Spring Data JPA
* PostgreSQL
* Swagger (OpenAPI)
* Docker

---

## 🔑 Funcionalidades

* Cadastro de usuários
* Login com geração de token JWT
* Autenticação e autorização
* Controle de acesso por roles
* CRUD completo de usuários
* Validação de dados
* Tratamento de exceções

---

## 🔒 Segurança

* Senhas criptografadas com BCrypt
* Autenticação via JWT
* Rotas protegidas com Spring Security

---

## 📂 Estrutura do projeto

* Controller → endpoints da API
* Service → regras de negócio
* Repository → acesso ao banco
* DTO → transferência de dados
* Security → configuração de autenticação

---

## ▶️ Como rodar o projeto

### 1. Clonar repositório

git clone https://github.com/seuusuario/seu-projeto

### 2. Configurar banco de dados

Criar banco PostgreSQL e atualizar application.properties

### 3. Rodar aplicação

./mvnw spring-boot:run

---

## 📖 Documentação da API

Acesse:
http://localhost:8080/swagger-ui.html

---

## 🐳 Rodar com Docker

docker build -t api-auth .
docker run -p 8080:8080 api-auth

---

## 🎯 Objetivo

Projeto desenvolvido para estudo e demonstração de habilidades em desenvolvimento backend com Spring Boot.

---

## 👨‍💻 Autor

Alexandre Silva
