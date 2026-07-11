# Exemplos de API

## Registrar usuario

```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Usuario Teste","email":"user@frameflow.local","password":"senha-teste"}'
```

## Login

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"user@frameflow.local","password":"senha-teste"}'
```

Copie o valor de `token` retornado.

## Upload de video

```bash
curl -X POST http://localhost:8080/api/v1/videos \
  -H "Authorization: Bearer <token>" \
  -F "video=@sample.mp4;type=video/mp4"
```

A resposta retorna um `id` de processamento com status inicial `PENDING`.

## Listar videos do usuario

```bash
curl http://localhost:8080/api/v1/videos \
  -H "Authorization: Bearer <token>"
```

## Consultar status

```bash
curl http://localhost:8080/api/v1/videos/<videoJobId> \
  -H "Authorization: Bearer <token>"
```

## Download do ZIP

Disponivel apenas quando o status for `COMPLETED`.

```bash
curl -L http://localhost:8080/api/v1/videos/<videoJobId>/download \
  -H "Authorization: Bearer <token>" \
  -o frames.zip
```