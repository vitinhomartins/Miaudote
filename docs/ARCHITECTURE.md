# Arquitetura e regras de negócio

## Organização em camadas

O código está organizado por domínio funcional e separa responsabilidades em controllers, DTOs, models, repositories e services.

- **Controller:** recebe requisições HTTP, extrai dados e encaminha operações ao serviço.
- **DTO:** define os dados aceitos e retornados pela API.
- **Model:** representa entidades e enums do domínio persistidos no banco.
- **Repository:** abstrai consultas e operações de persistência com Spring Data JPA.
- **Service:** implementa regras de negócio e coordena repositórios e integrações externas.
- **Config/Security:** configura integrações, autenticação e autorização.

## Domínios

### Auth

Responsável por cadastro e login. O `AuthService` valida a existência do e-mail, codifica a senha com BCrypt, autentica credenciais e solicita ao `JwtService` a emissão do token.

### User

Representa usuários e disponibiliza a consulta do perfil autenticado por `GET /api/users/me`.

### Animal

Gerencia cadastro, consulta, atualização e desativação lógica de animais. Cada animal possui um responsável associado ao usuário que o cadastrou.

A listagem pública retorna apenas animais com status `AVAILABLE`.

### Adoption

Gerencia solicitações de adoção e suas transições de estado. O solicitante não pode solicitar o próprio animal e não pode manter solicitações ativas duplicadas para o mesmo animal.

### Imagens

O `AnimalImageService` coordena o envio e a exclusão de arquivos no Cloudinary e a persistência dos metadados no PostgreSQL. A entidade armazena a URL e o `public_id`.

## Fluxo de adoção

O fluxo implementado pode ser representado assim:

```text
Usuário autenticado
       |
       v
Cria solicitação para animal AVAILABLE
       |
       v
Solicitação PENDING
       |
       +------------------------+
       |                        |
       v                        v
Responsável rejeita       Responsável aprova
       |                        |
       v                        v
   REJECTED                APPROVED
                                |
                                v
                         Animal IN_ADOPTION
                                |
                                v
                         Responsável conclui
                                |
                                v
                          Animal ADOPTED
```

O solicitante também pode cancelar uma solicitação enquanto ela estiver `PENDING`, fazendo-a passar para `CANCELLED`.

Quando uma solicitação é aprovada, as outras solicitações ainda pendentes para o mesmo animal são rejeitadas.

## Estados

### Animal

| Estado | Significado |
|---|---|
| `AVAILABLE` | Disponível para adoção |
| `IN_ADOPTION` | Existe uma solicitação aprovada e o processo está em andamento |
| `ADOPTED` | A adoção foi concluída |
| `INACTIVE` | Cadastro desativado |

### Solicitação

| Estado | Significado |
|---|---|
| `PENDING` | Aguardando decisão |
| `APPROVED` | Aprovada |
| `REJECTED` | Rejeitada |
| `CANCELLED` | Cancelada pelo solicitante |

## Observações sobre o comportamento atual

- A conclusão da adoção atualiza o estado do animal para `ADOPTED`; o status da solicitação permanece `APPROVED`.
- A desativação de animal altera o status para `INACTIVE`, sem apagar o registro.
- Os pacotes `common`, `organization` e `storage` estão presentes, mas sem classes implementadas no material analisado.
- Não foram identificados controllers para administração de papéis ou gerenciamento de organizações.
