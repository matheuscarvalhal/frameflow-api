# Arquitetura da Entrega 5 - FrameFlow

## Visão geral

O FrameFlow utiliza arquitetura hexagonal dentro de cada processo e implantação distribuída orientada a eventos. A separação permite escalar o processamento sem replicar a API e evita acoplamento entre FFmpeg e SMTP.

```mermaid
flowchart LR
    Frontend --> API[FrameFlow API]
    API --> DB[(PostgreSQL)]
    API --> Storage[(Armazenamento)]
    API --> Jobs[[frameflow.video.process]]
    Jobs --> Worker[FrameFlow Worker]
    Worker --> DB
    Worker --> Storage
    Worker --> Notifications[[frameflow.notification.requested]]
    Notifications --> Notifier[FrameFlow Notification]
    Notifier --> SMTP[SMTP / Mailpit]
    Notifications -. falha após retentativas .-> DLT[[notification DLT]]
```

## Limites dos serviços

### FrameFlow API

- Autentica usuários com JWT.
- Recebe uploads e cria jobs `PENDING`.
- Publica jobs no Kafka.
- Consulta status e disponibiliza downloads.
- Não consome jobs nem executa FFmpeg.

### FrameFlow Worker

- Consome `frameflow.video.process` no grupo `frameflow-video-workers`.
- Altera o job para `PROCESSING`, `COMPLETED` ou `FAILED`.
- Executa FFmpeg e produz o ZIP.
- Publica evento de falha com contrato explícito.
- Pode ter várias réplicas no mesmo consumer group.

### FrameFlow Notification

- Consome `frameflow.notification.requested` em grupo próprio.
- Envia e-mail via SMTP.
- Realiza três retentativas com backoff.
- Encaminha falhas persistentes para `.DLT`.

## Decisões

A base de código e a imagem Docker são compartilhadas para evitar duplicação desnecessária no escopo acadêmico, mas os papéis são ativados por configuração e executados em processos e containers independentes. Cada serviço possui ciclo de vida, porta, logs, consumer group e escala próprios.

No Docker Compose, API e worker usam volumes compartilhados. Em produção, recomenda-se S3 ou serviço equivalente, banco sob gestão externa, secrets e observabilidade centralizada.