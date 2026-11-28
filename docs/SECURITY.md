# Segurança e autenticação

O Miaudote utiliza Spring Security e tokens JWT para proteger os endpoints da API.

## Cadastro e senha

O endpoint público de cadastro cria contas com papel `USER`. O papel não é recebido no DTO de cadastro.

As senhas são codificadas com `BCryptPasswordEncoder` antes de serem persistidas. A aplicação não deve armazenar senhas em texto puro.

## JWT

Após cadastro ou login, a API retorna um token JWT. O token é assinado com HMAC SHA-256 (HS256) e contém:

- `iss`: emissor `miaudote`.
- `sub`: e-mail do usuário.
- `iat`: instante de emissão.
- `exp`: instante de expiração.
- `roles`: lista contendo o papel do usuário.

A validade configurada é de 3600 segundos (1 hora).

Para acessar rotas protegidas:

```http
Authorization: Bearer SEU_TOKEN
```

A chave usada para assinar e validar o token é lida de `JWT_SECRET`. O valor deve estar em Base64 e, após decodificado, conter pelo menos 32 bytes.

## Papéis

| Papel | Descrição no sistema |
|---|---|
| `USER` | Usuário padrão, pode solicitar adoção e consultar seus próprios dados e solicitações |
| `PROTECTOR` | Papel utilizado para operações de cadastro e gerenciamento de animais |
| `ADMIN` | Papel administrativo, autorizado pelas regras de segurança e por verificações específicas |

A implementação do cadastro público atribui `USER` automaticamente. A forma de promover contas a `PROTECTOR` ou `ADMIN` não é exposta por um endpoint nos controllers presentes no projeto analisado.

## Regras de autorização

- Cadastro, login e health check são públicos.
- Consultas GET de animais são públicas.
- Cadastro, atualização e desativação de animais exigem `PROTECTOR` ou `ADMIN`.
- Alteração e desativação de animal também verificam se o usuário é o responsável, exceto quando é administrador.
- Envio e exclusão de imagens exigem `PROTECTOR` ou `ADMIN` e verificam a propriedade do animal, exceto para administrador.
- Criação de solicitação exige autenticação; o solicitante não pode pedir o próprio animal.
- A decisão e conclusão de adoção são permitidas ao responsável pelo animal ou a um administrador.
- O cancelamento só pode ser feito pelo solicitante da solicitação, enquanto ela estiver pendente.
- A consulta das solicitações recebidas de um animal verifica se o usuário é seu responsável.

## Cuidados de implantação

1. Nunca versione `.env`, tokens ou credenciais.
2. Use uma chave JWT aleatória e exclusiva em cada ambiente.
3. Se uma chave ou senha real foi exposta, substitua-a.
4. Mantenha as credenciais do Cloudinary apenas em variáveis de ambiente.
5. Não exponha o PostgreSQL diretamente à internet.
6. Use HTTPS quando a API estiver acessível externamente.
7. Revise as permissões e o processo de criação de usuários `PROTECTOR` e `ADMIN` antes de disponibilizar o sistema publicamente.

## Observação sobre CORS

Não foi identificada configuração explícita de CORS nos arquivos analisados. Caso um frontend em outra origem precise consumir a API via navegador, será necessário configurar CORS de acordo com as origens permitidas.
