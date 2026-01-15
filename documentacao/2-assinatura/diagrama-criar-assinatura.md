# Diagramas de Sequência — Criar Assinatura

Este documento contém mini-diagramas Mermaid que representam o fluxo de criação de assinatura e seus cenários alternativos.

Checklist:
- Diagrama principal (caminho feliz)
- Cenário A: Usuário não encontrado (404)
- Cenário B: Plano inválido (400)
- Cenário C: Usuário já possui assinatura ativa (409)

---

## Diagrama Principal (Caminho feliz)

```mermaid
sequenceDiagram
    participant Cliente as Cliente
    participant Controller as AssinaturaController
    participant Service as AssinaturaService
    participant UsuarioSvc as UsuarioService
    participant DB as BancoDeDados
    participant Cache as RedisCache

    Cliente->>Controller: POST /v1/usuarios/{usuarioId}/assinaturas\n{ plano }
    Controller->>Controller: Validar payload (@Valid)
    Controller->>Service: criarAssinatura(usuarioId, plano)
    note right of Service: 1) Buscar usuário
    Service->>UsuarioSvc: buscarPorId(usuarioId)
    UsuarioSvc-->>Service: UsuarioResponseDTO (ou lança 404)

    note right of Service: 2) Validar que usuário não tem assinatura ativa
    Service->>DB: buscarAssinaturaAtivaPorUsuario(usuarioId)\n(or cache lookup)
    DB-->>Service: none (sem assinatura ativa)

    note right of Service: 3) Buscar plano
    Service->>DB: findPlanoByCodigo(plano)
    DB-->>Service: Plano (ou retorna vazio -> PlanoInvalido)

    note right of Service: 4) Criar e persistir assinatura
    Service->>DB: saveAssinatura(assinatura)
    DB-->>Service: assinaturaSalva (id gerado)

    note right of Service: 5) Registrar evento de criação
    Service->>DB: saveEventoAssinatura(AssinaturaEvento(CRIADA))
    DB-->>Service: eventoSalvo

    note right of Service: 6) Atualizar cache de assinatura ativa (@CachePut)
    Service->>Cache: atualizar chave "assinaturaAtiva:{usuarioId}"
    Cache-->>Service: ok

    Service-->>Controller: AssinaturaResponse
    Controller-->>Cliente: 201 Created\nLocation: /v1/usuarios/{usuarioId}/assinaturas/{assinaturaId}\nBody: AssinaturaResponse
```

---

## Cenário A — Usuário não encontrado (404)

```mermaid
sequenceDiagram
    participant Cliente as Cliente
    participant Controller as AssinaturaController
    participant Service as AssinaturaService
    participant UsuarioSvc as UsuarioService

    Cliente->>Controller: POST /v1/usuarios/{usuarioId}/assinaturas\n{ plano }
    Controller->>Service: criarAssinatura(usuarioId, plano)
    Service->>UsuarioSvc: buscarPorId(usuarioId)
    UsuarioSvc--xService: lança UsuarioNaoEncontradoException
    Service-->>Controller: propaga exceção
    Controller-->>Cliente: 404 Not Found\n(ApiErrorResponse)
```

---

## Cenário B — Plano inválido (400)

```mermaid
sequenceDiagram
    participant Cliente as Cliente
    participant Controller as AssinaturaController
    participant Service as AssinaturaService
    participant UsuarioSvc as UsuarioService
    participant DB as BancoDeDados

    Cliente->>Controller: POST /v1/usuarios/{usuarioId}/assinaturas\n{ plano: "INVALIDO" }
    Controller->>Service: criarAssinatura(usuarioId, plano)
    Service->>UsuarioSvc: buscarPorId(usuarioId)
    UsuarioSvc-->>Service: UsuarioResponseDTO
    Service->>DB: findPlanoByCodigo(plano)
    DB--xService: retorna vazio / inválido
    Service-->>Controller: lança PlanoInvalidoException
    Controller-->>Cliente: 400 Bad Request\n(ApiErrorResponse)
```

---

## Cenário C — Usuário já possui assinatura ativa (409)

```mermaid
sequenceDiagram
    participant Cliente as Cliente
    participant Controller as AssinaturaController
    participant Service as AssinaturaService
    participant UsuarioSvc as UsuarioService
    participant DB as BancoDeDados
    participant Cache as RedisCache

    Cliente->>Controller: POST /v1/usuarios/{usuarioId}/assinaturas\n{ plano }
    Controller->>Service: criarAssinatura(usuarioId, plano)
    Service->>UsuarioSvc: buscarPorId(usuarioId)
    UsuarioSvc-->>Service: UsuarioResponseDTO

    Service->>DB: buscarAssinaturaAtivaPorUsuario(usuarioId)
    alt cache hit or db returns active
        DB-->>Service: assinaturaAtiva
        Service-->>Controller: lança AssinaturaAtivaExistenteException
        Controller-->>Cliente: 409 Conflict\n(ApiErrorResponse)
    end
```

---

## Observações

- Neste documento, qualquer participação originalmente marcada como `*Repository` foi consolidada como `BancoDeDados` (participant `DB`) conforme solicitado.
- O `AssinaturaService` usa `@CachePut(cacheNames = "assinaturaAtiva", key = "#usuarioId", unless = "#result == null")` para atualizar o cache após criar a assinatura; por isso incluí `RedisCache` no diagrama principal.
- Exceções específicas (ex.: `UsuarioNaoEncontradoException`, `PlanoInvalidoException`, `AssinaturaAtivaExistenteException`) são tratadas pelo `GlobalExceptionHandler` e mapeadas para `ApiErrorResponse`.
- Nomes como `buscarAssinaturaAtivaPorUsuario`, `findPlanoByCodigo`, `saveAssinatura` e `saveEventoAssinatura` são conceituais — o objetivo é ilustrar as interações com o banco.

Arquivo: `documentacao/2-assinatura/diagrama-criar-assinatura.md`
