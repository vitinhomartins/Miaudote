# Configuração do ambiente

Este documento descreve as configurações identificadas no `application.properties` e no `docker-compose.yml`.

## Variáveis de ambiente

| Variável | Obrigatória | Finalidade | Padrão |
|---|---:|---|---|
| `DB_URL` | Não | URL JDBC do PostgreSQL | `jdbc:postgresql://localhost:5432/miaudote_db` |
| `DB_USERNAME` | Não | Usuário do PostgreSQL | `miaudote` |
| `DB_PASSWORD` | Sim | Senha do PostgreSQL e valor usado pelo Compose | Sem padrão |
| `JWT_SECRET` | Sim | Chave Base64 para assinatura e validação dos JWTs | Sem padrão |
| `CLOUDINARY_CLOUD_NAME` | Sim | Nome da conta Cloudinary | Sem padrão |
| `CLOUDINARY_API_KEY` | Sim | Chave de API Cloudinary | Sem padrão |
| `CLOUDINARY_API_SECRET` | Sim | Segredo de API Cloudinary | Sem padrão |

`DB_URL` e `DB_USERNAME` possuem valores padrão na configuração da aplicação. `DB_PASSWORD`, `JWT_SECRET` e as três variáveis do Cloudinary são referenciadas sem valor padrão.

## Arquivo `.env.example`

Crie um arquivo `.env.example` na raiz do projeto e versione somente esse modelo:

```dotenv
DB_PASSWORD=troque_esta_senha
JWT_SECRET=gere_uma_chave_base64_de_32_bytes_ou_mais
CLOUDINARY_CLOUD_NAME=seu_cloud_name
CLOUDINARY_API_KEY=sua_api_key
CLOUDINARY_API_SECRET=sua_api_secret

# Opcionais: estes valores já possuem padrão no application.properties
DB_URL=jdbc:postgresql://localhost:5432/miaudote_db
DB_USERNAME=miaudote
```

Crie o `.env` real a partir desse modelo e mantenha-o fora do Git. Não coloque credenciais reais no `.env.example`.

## Atenção: Docker Compose e Spring Boot

O Docker Compose lê `.env` automaticamente para substituir `${DB_PASSWORD}` no `docker-compose.yml`.

O Spring Boot, por sua vez, **não carrega automaticamente um arquivo `.env`**. As variáveis também precisam estar disponíveis no processo que inicia a aplicação.

Na IntelliJ IDEA:

1. Abra **Run → Edit Configurations**.
2. Selecione a configuração da aplicação Spring Boot.
3. Localize **Environment variables**.
4. Informe `DB_PASSWORD`, `JWT_SECRET`, `CLOUDINARY_CLOUD_NAME`, `CLOUDINARY_API_KEY` e `CLOUDINARY_API_SECRET`.
5. Se necessário, informe também `DB_URL` e `DB_USERNAME`.
6. Salve e execute novamente.

Não inclua aspas extras ao redor dos valores no campo de variáveis de ambiente.

## Chave JWT

A implementação decodifica `JWT_SECRET` como Base64 e rejeita chaves com menos de 32 bytes. O token é assinado com HMAC SHA-256 (HS256).

Gere uma chave aleatória e exclusiva para cada ambiente. Não use a frase de exemplo do `.env.example` como chave real.

Exemplo de geração no PowerShell:

```powershell
$bytes = New-Object byte[] 32
[System.Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
[Convert]::ToBase64String($bytes)
```

Copie o resultado para o valor local de `JWT_SECRET`. Não publique esse resultado.

## PostgreSQL com Docker Compose

O `docker-compose.yml` define:

- Imagem `postgres:17-alpine`.
- Container `miaudote-postgres`.
- Banco `miaudote_db`.
- Usuário `miaudote`.
- Senha lida de `DB_PASSWORD`.
- Porta local `127.0.0.1:5432`.
- Volume nomeado `miaudote_data`.
- Healthcheck com `pg_isready`.

Comandos úteis:

```bash
docker compose up -d
docker compose ps
docker compose logs -f postgres
docker compose down
```

`docker compose down` preserva o volume. Para apagar também os dados persistidos, seria necessário remover explicitamente o volume; faça isso somente se realmente quiser perder o conteúdo do banco.

## Configurações da aplicação

O `application.properties` também define:

- Porta HTTP: `8080`.
- `spring.jpa.hibernate.ddl-auto=validate`.
- `spring.jpa.open-in-view=false`.
- Migrações Flyway em `classpath:db/migration`.
- Endpoints Actuator expostos: `health` e `info`.
- Detalhes do healthcheck ocultos na resposta (`show-details=never`).
- Expiração JWT: `3600` segundos (1 hora).
