# 🤖 Protótipo de API para Análise de Fraude Comportamental

Este é um projeto de backend (API REST) construído com **Java 17**, **Spring Boot 3** e **MySQL 8**. O objetivo é prototipar um sistema de análise de fraude em tempo real, focado não apenas em regras transacionais, mas na **biometria comportamental** do usuário durante um fluxo de pagamento PIX.

O sistema analisa:
* O método de login (senha vs. biometria).
* A velocidade de navegação (tempo entre o login e o início do fluxo PIX).
* A quantia da transação.
* A forma como o usuário segura o celular (via dados simulados de acelerômetro).

---

## ✨ Funcionalidades Principais

* **API RESTful:** Endpoints para gerenciamento de clientes, autenticação e transações.
* **Motor de Regras de Fraude:** Um serviço que analisa cada transação com base em um conjunto de regras comportamentais.
* **Análise Comportamental:**
    * **Velocidade de Navegação:** Detecta se o usuário está agindo "rápido demais" (comportamento de bot).
    * **Contexto de Valor:** Cruza o método de login (menos seguro) com o valor da transação (alto).
    * **Análise de Posição:** Detecta se o celular está em uma posição incomum (ex: "deitado na mesa", "perfeitamente parado"), sugerindo um bot, emulador ou golpe de mão fantasma.
* **CRUD Completo:** Gerenciamento total de `Clientes` (Create, Read, Update, Delete) para satisfazer os requisitos do projeto.
* **Autenticação Stateless:** Usa um sistema de token (UUID) para gerenciar sessões de usuário.

---

## 🛠️ Stack Tecnológica

* **Backend:** Java 21+
* **Framework:** Spring Boot 3.x
    * `Spring Web`: Para os controllers REST.
    * `Spring Data JPA`: Para acesso aos dados.
    * `Spring Security`: Para controle de acesso (configurado para permitir acesso aos endpoints de teste).
* **Banco de Dados:** MySQL 8
* **Build/Dependência:** Maven
* **Testes:** Postman / Insomnia / cURL
* **Utilitários:** Lombok (para reduzir boilerplate)

---

## 🚀 Como Executar o Projeto

### 1. Pré-requisitos

* JDK 17 ou superior
* Maven 3.x+
* MySQL 8
* Git
* Um cliente de API (Postman, Insomnia ou cURL)

### 2. Configuração do Ambiente

1.  **Clone o Repositório:**
    ```bash
    git clone https://[URL_DO_SEU_REPOSITORIO]/analise-fraude-api.git
    cd analise-fraude-api
    ```

2.  **Crie o Banco de Dados:**
    Conecte-se ao seu MySQL e crie o schema:
    ```sql
    CREATE DATABASE analise_fraude_db;
    ```

3.  **Configure a Conexão:**
    Abra o arquivo `src/main/resources/application.properties` e insira suas credenciais do MySQL:
    ```properties
    spring.datasource.url=jdbc:mysql://localhost:3306/analise_fraude_db
    spring.datasource.username=root
    spring.datasource.password=sua_senha_do_mysql
    
    spring.jpa.hibernate.ddl-auto=update
    spring.jpa.show-sql=true
    ```

4.  **Crie Dados de Teste:**
    Para testar o fluxo de login, você precisa de um cliente. Rode o projeto uma vez para o Spring criar as tabelas. Depois, insira um cliente e sua conta:
    ```sql
    INSERT INTO clientes (nome, cpf, senha) 
    VALUES ('Usuario Teste', '12345678900', '1234');
    
    INSERT INTO contas (agencia, numero, saldo, cliente_id) 
    VALUES ('0001', '12345-6', 10000.00, 1);
    ```

5.  **Execute a Aplicação:**
    Use o wrapper do Maven para compilar e rodar o projeto:
    ```bash
    ./mvnw spring-boot:run
    ```
    (Ou rode a classe `AnalisefraudeApplication.java` pela sua IDE).

    A API estará rodando em `http://localhost:8080`.

---

## 🧪 Como Testar (Fluxos da API)

Use os comandos `curl` abaixo (ou o Postman) para simular os cenários.

### Fluxo 1: Transação Normal (Aprovada)
Simula um usuário real: faz login com biometria, espera, navega, e faz um PIX com o celular na mão.

**1. Login (Biometria)**
```bash
curl -X POST http://localhost:8080/auth/login \
-H "Content-Type: application/json" \
-d '{
    "cpf": "12345678900",
    "senha": "1234",
    "metodoLogin": "biometria"
}'
```
Resultado: Salve o "token" retornado (ex: TOKEN_BOM)

**2. (Aguarde 5 segundos...)**

**3. Iniciar Fluxo PIX (Clicou no botão)**
```bash
curl -X POST http://localhost:8080/api/pix/iniciar \
-H "Authorization: TOKEN_BOM"
```

**4. Confirmar Transação (Valor baixo, celular na mão)**
```bash
curl -X POST http://localhost:8080/api/pix/confirmar \
-H "Authorization: TOKEN_BOM" \
-H "Content-Type: application/json" \
-d '{
    "valor": 150.00,
    "chaveDestino": "normal@teste.com",
    "dadosSensor": {
        "acelerometroX": 0.25,
        "acelerometroY": 9.71,
        "acelerometroZ": 0.15
    }
}'
```
Resultado Esperado (HTTP 200 OK):
```bash
{
    "statusTransacao": "APROVADA",
    "motivo": null
}
```

### Fluxo 2: Transação de Fraude (Suspeita)
Simula um bot/fraude: login com senha, navegação instantânea, valor alto, e celular deitado (ou emulador).

**1. Login (Senha)**
```bash
curl -X POST http://localhost:8080/auth/login \
-H "Content-Type: application/json" \
-d '{
    "cpf": "12345678900",
    "senha": "1234",
    "metodoLogin": "senha"
}'
```
Resultado: Salve o "token" retornado (ex: TOKEN_FRAUDE)

**2. (Execute os próximos dois comandos IMEDIATAMENTE)**

**3. Iniciar Fluxo PIX (Instantâneo)**
```bash
curl -X POST http://localhost:8080/api/pix/iniciar \
-H "Authorization: TOKEN_FRAUDE"
```

**4. Confirmar Transação (Valor alto, celular na mesa)**
```bash
curl -X POST http://localhost:8080/api/pix/confirmar \
-H "Authorization: TOKEN_FRAUDE" \
-H "Content-Type: application/json" \
-d '{
    "valor": 5000.00,
    "chaveDestino": "fraude@golpe.com",
    "dadosSensor": {
        "acelerometroX": 0.0,
        "acelerometroY": 0.1,
        "acelerometroZ": 9.81
    }
}'
```
Resultado Esperado (HTTP 400 Bad Request):

```json
{
    "statusTransacao": "SUSPEITA",
    "motivo": "VELOCIDADE_NAVEGACAO_SUSPEITA,VALOR_ALTO_SEM_BIOMETRIA,POSICAO_INCOMUM_PARA_VALOR_ALTO"
}
```

### API Endpoints (CRUD)
Este projeto também inclui um CRUD completo para a entidade Cliente.

POST /api/clientes Cria um novo cliente e sua conta.

GET /api/clientes Lista todos os clientes.

GET /api/clientes/{id} Busca um cliente por ID.

PUT /api/clientes/{id} Atualiza o nome de um cliente.

DELETE /api/clientes/{id} Deleta um cliente.