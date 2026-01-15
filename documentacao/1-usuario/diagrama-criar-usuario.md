# Diagrama de Sequência — Criar Usuário

Este documento contém mini-diagramas (Mermaid) que representam, separadamente, o fluxo principal e os cenários alternativos do endpoint de criação de usuário.

Checklist do que será adicionado:
- Diagrama principal (caminho feliz): Cliente → Controller → Service → Cache miss → DB save → atualização do cache → resposta 201.
- Cenário 1: Payload inválido → resposta 400.
- Cenário 2: Cache hit indicando e-mail existente → resposta 409.
- Cenário 3: Cache miss + DB indica e-mail existente → atualização do cache + resposta 409.

---

## Diagrama Principal (Caminho feliz)

```mermaid
sequenceDiagram
    participant Cliente as Cliente
    participant Controller as UsuarioController
    participant Service as UsuarioService
    participant Cache as RedisCache
    participant DB as BancoDeDados

    Cliente->>Controller: POST /v1/usuarios\n{ nome, email, documento }
    Controller->>Controller: Validar payload (@Valid)
    Controller->>Service: criar(request)
    Service->>Cache: consultar chave "email:{email}:exists"\n(cache miss)
    Cache-->>Service: false
    Service->>DB: existsByEmail(email)
    DB-->>Service: false
    Service->>Service: mapear CriarUsuarioRequest -> Usuario (UsuarioMapper)
    Service->>DB: save(usuario)
    DB-->>Service: usuarioPersistido (id gerado)
    Service->>Cache: atualizar chave "email:{email}:exists" = true (via @CachePut)
    Service->>Controller: UsuarioResponseDTO
    Controller-->>Cliente: 201 Created\nLocation: /v1/usuarios/{id}\nBody: UsuarioResponseDTO
```

---

## Cenário A — Payload inválido

```mermaid
sequenceDiagram
    participant Cliente as Cliente
    participant Controller as UsuarioController

    Cliente->>Controller: POST /v1/usuarios\n{ nome: "", email: "inválido" }
    Controller->>Controller: Validação automática (@Valid) falha
    Controller-->>Cliente: 400 Bad Request\n(Erros de validação)
```

Observação: a validação é feita pelo framework antes do método do controller executar (representado como passo no controller).

---

## Cenário B — Cache hit: e-mail já cadastrado

```mermaid
sequenceDiagram
    participant Cliente as Cliente
    participant Controller as UsuarioController
    participant Service as UsuarioService
    participant Cache as RedisCache

    Cliente->>Controller: POST /v1/usuarios\n{ nome, email }
    Controller->>Service: criar(request)
    Service->>Cache: consultar chave "email:{email}:exists"
    Cache-->>Service: true
    Service-->>Controller: lança DataIntegrityViolationException
    Controller-->>Cliente: 409 Conflict\n(E-mail já cadastrado)
```

---

## Cenário C — Cache miss, banco indica e-mail já cadastrado

```mermaid
sequenceDiagram
    participant Cliente as Cliente
    participant Controller as UsuarioController
    participant Service as UsuarioService
    participant Cache as RedisCache
    participant DB as BancoDeDados

    Cliente->>Controller: POST /v1/usuarios\n{ nome, email }
    Controller->>Service: criar(request)
    Service->>Cache: consultar chave "email:{email}:exists"
    Cache-->>Service: false
    Service->>DB: existsByEmail(email)
    DB-->>Service: true
    Service->>Cache: atualizar chave "email:{email}:exists" = true
    Service-->>Controller: lança DataIntegrityViolationException
    Controller-->>Cliente: 409 Conflict\n(E-mail já cadastrado)
```

---

## Observações gerais

- Uso de `RedisCache` como participante conceitual; a implementação do projeto usa caching via `@CachePut`/`@Cacheable` com Redis.
- O `GlobalExceptionHandler` transforma exceções (ex.: DataIntegrityViolationException) em `ApiErrorResponse` com status apropriado (409/400).
- As mini-views facilitam o entendimento de caminhos isolados para documentação e revisões rápidas.

Arquivo: `documentacao/1-usuario/diagrama-criar-usuario.md`
