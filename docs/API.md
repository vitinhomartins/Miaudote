# Referência da API

Base URL local:

```text
http://localhost:8080
```

As rotas protegidas exigem:

```http
Authorization: Bearer SEU_TOKEN
```

Os exemplos abaixo refletem os DTOs e mapeamentos presentes no código. UUIDs e valores são ilustrativos.

## Convenções

- Datas de nascimento: `YYYY-MM-DD`.
- Datas e horários de criação: formato ISO-8601 produzido por `LocalDateTime`.
- Identificadores: UUID.
- Os endpoints paginados recebem os parâmetros padrão do Spring Data, como `page`, `size` e `sort`.
- A listagem de animais usa tamanho padrão 12 e ordenação por `createdAt` decrescente.

## 1. Autenticação

### Registrar usuário

`POST /api/auth/register`

Acesso público. Retorna `201 Created`.

Corpo:

```json
{
  "name": "Maria Silva",
  "email": "maria@example.com",
  "password": "senha-com-8-caracteres"
}
```

Validações principais: nome entre 2 e 120 caracteres; e-mail válido com até 180 caracteres; senha entre 8 e 72 caracteres. O cadastro normaliza o e-mail para minúsculas e cria a conta com papel `USER`.

### Login

`POST /api/auth/login`

Acesso público. Retorna `200 OK`.

Corpo:

```json
{
  "email": "maria@example.com",
  "password": "senha-com-8-caracteres"
}
```

Resposta:

```json
{
  "token": "eyJ...",
  "tokenType": "Bearer",
  "expiresIn": 3600,
  "userId": "00000000-0000-0000-0000-000000000001",
  "name": "Maria Silva",
  "email": "maria@example.com",
  "role": "USER"
}
```

Use o token retornado no cabeçalho `Authorization` das rotas protegidas.

## 2. Usuário

### Consultar usuário autenticado

`GET /api/users/me`

Exige autenticação.

Resposta:

```json
{
  "id": "00000000-0000-0000-0000-000000000001",
  "name": "Maria Silva",
  "email": "maria@example.com",
  "role": "USER"
}
```

## 3. Animais

Valores aceitos nos campos enumerados:

- `species`: `DOG`, `CAT`.
- `sex`: `MALE`, `FEMALE`, `UNKNOWN`.
- `size`: `SMALL`, `MEDIUM`, `LARGE`.
- `status` na resposta: `AVAILABLE`, `IN_ADOPTION`, `ADOPTED`, `INACTIVE`.

### Listar animais disponíveis

`GET /api/animals`

Acesso público. Retorna uma página de animais com status `AVAILABLE`.

Parâmetros de paginação opcionais:

| Parâmetro | Padrão |
|---|---|
| `page` | `0` |
| `size` | `12` |
| `sort` | `createdAt,desc` |

Exemplo:

```http
GET /api/animals?page=0&size=12&sort=createdAt,desc
```

### Buscar animal por ID

`GET /api/animals/{id}`

Acesso público.

### Cadastrar animal

`POST /api/animals`

Exige papel `PROTECTOR` ou `ADMIN`. O usuário autenticado é registrado como responsável pelo cadastro. Retorna `201 Created`.

Corpo:

```json
{
  "name": "Nina",
  "species": "CAT",
  "breed": "SRD",
  "sex": "FEMALE",
  "size": "SMALL",
  "birthDate": "2025-09-10",
  "description": "Gatinha dócil e brincalhona procurando uma família.",
  "vaccinated": true,
  "neutered": false,
  "city": "Guarapuava",
  "state": "PR"
}
```

`birthDate` pode ser nulo, mas, quando informado, deve ser uma data passada. `breed`, `vaccinated` e `neutered` não são obrigatórios pelo DTO.

### Atualizar animal

`PUT /api/animals/{id}`

Exige papel `PROTECTOR` ou `ADMIN`. Além do papel, o serviço verifica se o usuário é o responsável pelo animal ou se possui papel de administrador.

O corpo usa a mesma estrutura de `POST /api/animals`.

### Desativar animal

`DELETE /api/animals/{id}`

Exige papel `PROTECTOR` ou `ADMIN` e valida a propriedade do animal, exceto para administradores. A operação altera o status para `INACTIVE` e retorna `204 No Content`; não remove o registro do banco.

## 4. Imagens de animais

Prefixo: `/api/animals/{animalId}/images`

A consulta é pública. Envio e exclusão exigem papel `PROTECTOR` ou `ADMIN`, além da verificação de propriedade do animal (exceto administrador).

### Enviar imagem

`POST /api/animals/{animalId}/images`

`Content-Type: multipart/form-data`

Campo do formulário:

- `file`: arquivo da imagem.

Retorna `201 Created`.

Restrições implementadas no serviço Cloudinary:

- Arquivo não pode estar vazio.
- O tipo MIME deve começar com `image/`.
- Tamanho máximo de 5 MB.

### Listar imagens do animal

`GET /api/animals/{animalId}/images`

Retorna uma lista:

```json
[
  {
    "id": "00000000-0000-0000-0000-000000000002",
    "animalId": "00000000-0000-0000-0000-000000000001",
    "imageUrl": "https://res.cloudinary.com/...",
    "createdAt": "2026-11-28T12:00:00"
  }
]
```

### Excluir imagem

`DELETE /api/animals/{animalId}/images/{imageId}`

Exige papel `PROTECTOR` ou `ADMIN`, com verificação de propriedade. O serviço exclui o arquivo no Cloudinary e depois remove o registro no PostgreSQL. Retorna `204 No Content`.

## 5. Solicitações de adoção

Valores possíveis para `status`:

- `PENDING`
- `APPROVED`
- `REJECTED`
- `CANCELLED`

### Criar solicitação

`POST /api/adoptions`

Exige autenticação.

Corpo:

```json
{
  "animalId": "00000000-0000-0000-0000-000000000001"
}
```

A solicitação começa com status `PENDING`. O sistema impede solicitar o próprio animal, solicitar animal que não esteja disponível e criar outra solicitação ativa (`PENDING` ou `APPROVED`) para o mesmo animal pelo mesmo usuário.

### Listar minhas solicitações

`GET /api/adoptions/my-requests`

Exige autenticação. Retorna uma página com as solicitações feitas pelo usuário autenticado.

Parâmetros de paginação: `page`, `size` e `sort`.

### Listar solicitações recebidas para um animal

`GET /api/adoptions/animals/{animalId}`

Exige autenticação e valida que o usuário autenticado é o responsável pelo animal. Retorna uma página de solicitações daquele animal.

### Decidir solicitação

`PATCH /api/adoptions/{id}/decision`

Exige autenticação. Somente o responsável pelo animal ou um administrador pode decidir. A solicitação precisa estar `PENDING`.

Corpo para aprovar:

```json
{
  "status": "APPROVED"
}
```

Corpo para rejeitar:

```json
{
  "status": "REJECTED"
}
```

Ao aprovar, o animal passa para `IN_ADOPTION` e as demais solicitações `PENDING` para aquele animal são rejeitadas. O serviço só aceita `APPROVED` ou `REJECTED` como decisão.

### Cancelar solicitação

`PATCH /api/adoptions/{id}/cancel`

Exige autenticação. Somente o próprio solicitante pode cancelar, e apenas enquanto a solicitação estiver `PENDING`. O status passa para `CANCELLED`.

### Concluir adoção

`PATCH /api/adoptions/{id}/complete`

Exige autenticação. Somente o responsável pelo animal ou um administrador pode concluir. A solicitação precisa estar `APPROVED` e o animal precisa estar `IN_ADOPTION`. O status do animal passa para `ADOPTED`.

A implementação atual não altera o status da solicitação de adoção ao concluir; ela permanece `APPROVED`.

## 6. Saúde da aplicação

### Health check

`GET /actuator/health`

Acesso público. O endpoint é exposto pelo Spring Boot Actuator e os detalhes internos estão ocultos pela configuração atual.

## 7. Resumo das rotas e acesso

| Método | Rota | Acesso |
|---|---|---|
| POST | `/api/auth/register` | Público |
| POST | `/api/auth/login` | Público |
| GET | `/api/users/me` | Autenticado |
| GET | `/api/animals` | Público |
| GET | `/api/animals/{id}` | Público |
| POST | `/api/animals` | `PROTECTOR`, `ADMIN` |
| PUT | `/api/animals/{id}` | `PROTECTOR`, `ADMIN` + proprietário ou admin |
| DELETE | `/api/animals/{id}` | `PROTECTOR`, `ADMIN` + proprietário ou admin |
| POST | `/api/animals/{animalId}/images` | `PROTECTOR`, `ADMIN` + proprietário ou admin |
| GET | `/api/animals/{animalId}/images` | Público |
| DELETE | `/api/animals/{animalId}/images/{imageId}` | `PROTECTOR`, `ADMIN` + proprietário ou admin |
| POST | `/api/adoptions` | Autenticado |
| GET | `/api/adoptions/my-requests` | Autenticado |
| GET | `/api/adoptions/animals/{animalId}` | Autenticado + proprietário |
| PATCH | `/api/adoptions/{id}/decision` | Autenticado + proprietário ou admin |
| PATCH | `/api/adoptions/{id}/cancel` | Autenticado + solicitante |
| PATCH | `/api/adoptions/{id}/complete` | Autenticado + proprietário ou admin |
| GET | `/actuator/health` | Público |

O acesso efetivo também depende das verificações de propriedade executadas pelos serviços.
