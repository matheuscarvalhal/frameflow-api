# Execução local - FrameFlow

## Subir a stack

```bash
docker compose up --build -d
```

Serviços expostos:

- API e Swagger: http://localhost:8080
- Mailpit: http://localhost:8025
- Redpanda/Kafka: `localhost:9092`
- PostgreSQL: `localhost:5432`

As credenciais locais do PostgreSQL são definidas no ambiente de execução e não devem ser versionadas como segredo real.

## Operação

```bash
# Visualizar todos os serviços
docker compose ps

# Acompanhar cada responsabilidade separadamente
docker compose logs -f api
docker compose logs -f worker
docker compose logs -f notification

# Escalar o consumo paralelo
docker compose up -d --scale worker=3
```

## Fluxo básico

1. Registrar usuário: `POST /api/v1/auth/register`.
2. Autenticar: `POST /api/v1/auth/login`.
3. Enviar vídeo: `POST /api/v1/videos`, com campo multipart `video`.
4. Consultar: `GET /api/v1/videos`.
5. Baixar ZIP: `GET /api/v1/videos/{id}/download`.

Use `Authorization: Bearer <token>` nos endpoints protegidos.

## Notificações

Falhas de FFmpeg geram um evento no tópico `frameflow.notification.requested`. O serviço `notification` envia o e-mail para o endereço cadastrado. Os e-mails locais aparecem no Mailpit.

O consumidor tenta entregar quatro vezes no total, com intervalo de dois segundos. Depois disso, a mensagem é encaminhada ao tópico `frameflow.notification.requested.DLT`.