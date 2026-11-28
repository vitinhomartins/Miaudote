# Miaudote 🐾

API REST para uma plataforma de adoção responsável de cães e gatos. O Miaudote permite cadastrar animais, consultar os animais disponíveis, gerenciar solicitações de adoção e armazenar imagens dos animais.

O projeto foi desenvolvido com Java e Spring Boot, utilizando PostgreSQL para persistência, Flyway para versionamento do banco de dados, Spring Security com JWT para autenticação e Cloudinary para armazenamento de imagens.

## Funcionalidades

- Cadastro de usuários e autenticação por e-mail e senha.
- Emissão de token JWT para autenticação das requisições.
- Consulta dos dados do usuário autenticado.
- Cadastro, consulta, atualização e desativação de animais.
- Paginação na listagem de animais.
- Envio, listagem e exclusão de imagens de animais usando Cloudinary.
- Criação e acompanhamento de solicitações de adoção.
- Aprovação ou rejeição de solicitações pelo responsável pelo animal.
- Cancelamento de solicitações pelo solicitante.
- Conclusão do processo de adoção.
- Controle de acesso baseado nos papéis `USER`, `PROTECTOR` e `ADMIN`.
- Versionamento do esquema do banco com Flyway.

## Tecnologias

| Tecnologia | Utilização |
|---|---|
| Java 21 | Linguagem |
| Spring Boot 4.2.0 | Framework da aplicação |
| Spring Web MVC | API REST |
| Spring Data JPA / Hibernate | Persistência |
| Spring Security | Autenticação e autorização |
| OAuth2 Resource Server | Validação de JWT |
| PostgreSQL 17 | Banco de dados |
| Flyway | Migrações do banco |
| Cloudinary | Armazenamento de imagens |
| Maven | Gerenciamento de dependências e build |
| Docker Compose | Execução local do PostgreSQL |

## Organização do projeto

```text
src/
├── main/
│   ├── java/com/example/Miaudote/
│   │   ├── adoption/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── model/
│   │   │   ├── repository/
│   │   │   └── service/
│   │   ├── animal/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── model/
│   │   │   ├── repository/
│   │   │   └── service/
│   │   ├── auth/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   └── service/
│   │   ├── config/
│   │   ├── security/
│   │   ├── user/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── model/
│   │   │   └── repository/
│   │   └── MiaudoteApplication.java
│   └── resources/
│       ├── db/migration/
│       └── application.properties
└── test/
```

Os pacotes `common`, `organization` e `storage` aparecem na estrutura do projeto, mas não possuem implementações no código analisado.

## Pré-requisitos

- JDK 21.
- Docker e Docker Compose.
- Uma conta no Cloudinary e suas credenciais de API.
- Git (opcional, para versionamento).

## Configuração

### 1. Clone o repositório

```bash
git clone <URL_DO_REPOSITORIO>
cd Miaudote
```

### 2. Configure as variáveis de ambiente

A aplicação utiliza variáveis de ambiente para não manter credenciais no código-fonte.

Crie um arquivo `.env` na raiz do projeto, tomando como base o arquivo `.env.example`:

```dotenv
DB_PASSWORD=defina_uma_senha_local
JWT_SECRET=COLOQUE_UMA_CHAVE_BASE64_SEGURA
CLOUDINARY_CLOUD_NAME=seu_cloud_name
CLOUDINARY_API_KEY=sua_api_key
CLOUDINARY_API_SECRET=sua_api_secret
```

O arquivo `.env` é utilizado pelo Docker Compose para interpolar `DB_PASSWORD`. **O Spring Boot não carrega automaticamente esse arquivo**. Configure as mesmas variáveis no ambiente de execução da aplicação (por exemplo, em *Run/Debug Configurations* da IntelliJ IDEA).

A chave `JWT_SECRET` deve estar em Base64 e representar pelo menos 32 bytes (256 bits). Gere uma chave aleatória própria para cada ambiente. Não reutilize a chave publicada em exemplos ou conversas.

As variáveis `DB_URL` e `DB_USERNAME` são opcionais, pois possuem valores padrão no `application.properties`:

- `DB_URL`: `jdbc:postgresql://localhost:5432/miaudote_db`
- `DB_USERNAME`: `miaudote`

Consulte [Configuração](docs/CONFIGURATION.md) para mais detalhes.

### 3. Inicie o PostgreSQL

Na raiz do projeto:

```bash
docker compose up -d
```

O Compose inicia o PostgreSQL 17 Alpine com:

- Banco: `miaudote_db`
- Usuário: `miaudote`
- Porta local: `5432`
- Volume persistente: `miaudote_data`

A porta está vinculada a `127.0.0.1`, portanto o banco não é publicado em todas as interfaces de rede.

Para verificar o container:

```bash
docker compose ps
```

### 4. Execute a aplicação

No Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

No Linux/macOS:

```bash
./mvnw spring-boot:run
```

A API inicia, por padrão, em:

```text
http://localhost:8080
```

O Flyway executa as migrações pendentes na inicialização. O Hibernate está configurado com `ddl-auto=validate`, ou seja, valida o mapeamento das entidades em relação ao esquema existente em vez de criar ou alterar tabelas automaticamente.

## Autenticação

As rotas protegidas recebem o token JWT no cabeçalho:

```http
Authorization: Bearer SEU_TOKEN
```

O cadastro público cria usuários com o papel `USER`. Os papéis `PROTECTOR` e `ADMIN` existem no modelo e são utilizados pelas regras de autorização; o endpoint público de cadastro não permite escolher o papel.

Consulte [Segurança e autenticação](docs/SECURITY.md).

## Endpoints

A documentação dos endpoints, parâmetros, corpos das requisições e exemplos está em [Referência da API](docs/API.md).

| Área | Prefixo |
|---|---|
| Autenticação | `/api/auth` |
| Usuários | `/api/users` |
| Animais | `/api/animals` |
| Imagens de animais | `/api/animals/{animalId}/images` |
| Adoções | `/api/adoptions` |
| Saúde da aplicação | `/actuator/health` |

## Banco de dados

O esquema é gerenciado por cinco migrações Flyway:

1. `V1__create_users_table.sql`
2. `V2__create_animals_table.sql`
3. `V3__create_adoption_requests.sql`
4. `V4__create_animal_images.sql`
5. `V5__add_public_id_to_animal_images.sql`

Mais informações: [Banco de dados e migrações](docs/DATABASE.md).

## Imagens

As imagens são enviadas ao Cloudinary. A aplicação salva no PostgreSQL a URL segura retornada pelo serviço e o identificador público (`public_id`) utilizado para excluir o arquivo posteriormente.

O envio aceita arquivos com tipo MIME iniciado por `image/` e tamanho máximo de 5 MB.

## Testes

O projeto contém a estrutura inicial de testes do Spring Boot e um arquivo de configuração de banco de testes. Para executar os testes:

```powershell
.\mvnw.cmd test
```

O banco de testes configurado em `src/test/resources/application.properties` é `miaudote_test_db`. Prepare esse banco e as variáveis necessárias antes de executar os testes. A existência da configuração não significa que todos os fluxos da API já possuam testes automatizados.

## Segurança e cuidados antes de publicar

- Não versione `.env`, senhas, tokens ou chaves privadas.
- Mantenha `.env.example` apenas com valores fictícios.
- Gere uma nova chave `JWT_SECRET` para o ambiente publicado.
- Se uma credencial real já foi compartilhada ou exposta, faça sua rotação.
- Não exponha a porta do PostgreSQL publicamente.
- O endpoint de saúde disponível é `/actuator/health`.

## Documentação adicional

- [Configuração do ambiente](docs/CONFIGURATION.md)
- [Referência da API](docs/API.md)
- [Banco de dados e migrações](docs/DATABASE.md)
- [Segurança e autenticação](docs/SECURITY.md)
- [Arquitetura e regras de negócio](docs/ARCHITECTURE.md)
