# Banco de dados e migrações

O Miaudote utiliza PostgreSQL e Spring Data JPA. O esquema é versionado com Flyway, cujas migrações ficam em `src/main/resources/db/migration`.

O Hibernate está configurado com `spring.jpa.hibernate.ddl-auto=validate`: ele valida se as entidades correspondem ao esquema, mas não substitui as migrações.

## Migrações

| Migração | Alteração |
|---|---|
| `V1__create_users_table.sql` | Cria a tabela `users` |
| `V2__create_animals_table.sql` | Cria a tabela `animals`, chaves estrangeiras, restrições e índices |
| `V3__create_adoption_requests.sql` | Cria `adoption_requests`, restrições, índices e índice único parcial |
| `V4__create_animal_images.sql` | Cria `animal_images`, chave estrangeira com exclusão em cascata e índice |
| `V5__add_public_id_to_animal_images.sql` | Adiciona `public_id` à tabela `animal_images` |

## Tabelas

### `users`

Armazena as contas de usuários.

| Coluna | Descrição |
|---|---|
| `id` | UUID, chave primária |
| `name` | Nome, obrigatório, até 120 caracteres |
| `email` | E-mail, obrigatório e único, até 180 caracteres |
| `password` | Senha armazenada como hash |
| `role` | Papel: `USER`, `PROTECTOR` ou `ADMIN` |
| `created_at` | Data e hora de criação |

A migração define uma restrição `CHECK` para limitar os papéis permitidos.

### `animals`

Armazena os animais cadastrados.

| Coluna | Descrição |
|---|---|
| `id` | UUID, chave primária |
| `name` | Nome do animal |
| `species` | `DOG` ou `CAT` |
| `breed` | Raça (opcional) |
| `sex` | `MALE`, `FEMALE` ou `UNKNOWN` |
| `size` | `SMALL`, `MEDIUM` ou `LARGE` |
| `birth_date` | Data de nascimento (opcional) |
| `description` | Descrição |
| `vaccinated` | Informação de vacinação (pode ser nula) |
| `neutered` | Informação de castração (pode ser nula) |
| `city` | Cidade |
| `state` | UF |
| `status` | `AVAILABLE`, `IN_ADOPTION`, `ADOPTED` ou `INACTIVE` |
| `created_by` | Usuário responsável pelo cadastro |
| `created_at` | Data e hora de criação |
| `updated_at` | Data e hora da última atualização |

`created_by` referencia `users(id)`. A migração cria índices para espécie, status, cidade/UF e responsável.

### `adoption_requests`

Registra pedidos de adoção.

| Coluna | Descrição |
|---|---|
| `id` | UUID, chave primária |
| `requester_id` | Usuário solicitante |
| `animal_id` | Animal solicitado |
| `status` | `PENDING`, `APPROVED`, `REJECTED` ou `CANCELLED` |
| `created_at` | Data e hora da solicitação |

As chaves estrangeiras apontam para `users` e `animals`. Há índices para solicitante, animal e status.

A migração V3 cria um índice único parcial para impedir mais de uma solicitação ativa para o mesmo par solicitante/animal. São consideradas ativas as solicitações com status `PENDING` ou `APPROVED`.

### `animal_images`

Armazena os metadados das imagens associadas aos animais.

| Coluna | Descrição |
|---|---|
| `id` | UUID, chave primária |
| `animal_id` | Animal associado |
| `image_url` | URL da imagem no Cloudinary |
| `created_at` | Data e hora do envio |
| `public_id` | Identificador público do arquivo no Cloudinary |

`animal_id` referencia `animals(id)` com `ON DELETE CASCADE`. O campo `public_id` foi adicionado na migração V5.

## Relacionamentos

- Um usuário pode cadastrar vários animais; cada animal possui um responsável (`created_by`).
- Um usuário pode criar várias solicitações de adoção.
- Um animal pode receber várias solicitações de adoção.
- Um animal pode possuir várias imagens.
- A exclusão de um animal no banco propaga a exclusão dos registros relacionados em `animal_images` por `ON DELETE CASCADE`.

## Inicialização local

O `docker-compose.yml` cria o banco `miaudote_db` e mantém os dados no volume Docker `miaudote_data`.

```bash
docker compose up -d
```

Ao iniciar a aplicação, Flyway aplica as migrações pendentes na ordem de versão.

## Banco de testes

O arquivo `src/test/resources/application.properties` aponta para `miaudote_test_db`. Esse banco precisa existir e estar acessível antes da execução dos testes.
