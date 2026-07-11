# FrameFlow API

Microsserviço HTTP da plataforma FrameFlow. É responsável por autenticação, upload de vídeos, criação de jobs, consulta de status, download dos resultados e publicação de comandos no Kafka.

## Responsabilidades

- Cadastrar usuários.
- Autenticar usuários com JWT.
- Receber uploads de vídeo via `multipart/form-data`.
- Validar formato e tamanho dos arquivos.
- Salvar o arquivo original em volume compartilhado.
- Criar jobs com status `PENDING`.
- Publicar mensagens no Kafka para processamento assíncrono.
- Consultar jobs do usuário autenticado.
- Disponibilizar download do ZIP quando o processamento termina.
- Executar migrações do PostgreSQL com Liquibase.

A API não executa FFmpeg, não consome jobs e não envia e-mails. Essas responsabilidades ficam nos projetos `frameflow-worker` e `frameflow-notification`.

## Arquitetura

```mermaid
flowchart LR
    Front["frameflow-front"] -->|HTTP + JWT| API["frameflow-api"]
    API --> DB[(PostgreSQL)]
    API --> Files[(Uploads e outputs)]
    API --> Kafka[["frameflow.video.process"]]
    Kafka --> Worker["frameflow-worker"]
```

## Endpoints

| Método | Endpoint | Autenticação | Descrição |
| --- | --- | --- | --- |
| `POST` | `/api/v1/auth/register` | Não | Cadastra usuário |
| `POST` | `/api/v1/auth/login` | Não | Autentica e retorna JWT |
| `POST` | `/api/v1/videos` | Sim | Envia vídeo para processamento |
| `GET` | `/api/v1/videos` | Sim | Lista jobs do usuário |
| `GET` | `/api/v1/videos/{id}` | Sim | Consulta detalhes de um job |
| `GET` | `/api/v1/videos/{id}/download` | Sim | Baixa ZIP gerado |

Swagger local:

```text
http://localhost:8080/swagger-ui/index.html
```

No Kubernetes com port-forward:

```text
http://localhost:30080/swagger-ui/index.html
```

## Contrato Kafka Produzido

Tópico padrão: `frameflow.video.process`

```json
{
  "videoJobId": "06cbf2f1-1632-4867-ac45-0cba745f9483"
}
```

O payload leva apenas o identificador do job. O worker busca os dados completos no banco.

## Configuração

| Variável | Finalidade |
| --- | --- |
| `SERVER_PORT` | Porta HTTP da API |
| `DATABASE_URL` | URL JDBC do PostgreSQL |
| `DATABASE_USERNAME` | Usuário do banco |
| `DATABASE_PASSWORD` | Senha do banco |
| `KAFKA_BOOTSTRAP_SERVERS` | Brokers Kafka |
| `JWT_SECRET` | Segredo de assinatura JWT |
| `JWT_EXPIRATION_SECONDS` | Tempo de expiração do token |
| `UPLOAD_DIR` | Diretório dos uploads |
| `OUTPUT_DIR` | Diretório dos ZIPs |
| `VIDEO_TOPIC` | Tópico de jobs |
| `CORS_ALLOWED_ORIGINS` | Origens permitidas para o frontend |

## Kubernetes Próprio

Os manifests da API ficam em:

```text
frameflow-api/k8s
```

| Arquivo | Recurso |
| --- | --- |
| `00-configmap.yaml` | Variáveis da API, Kafka, banco, storage e CORS |
| `01-secret.template` | Modelo do Secret local, sem valores reais |
| `02-deployment.yaml` | Deployment da API |
| `03-service.yaml` | Service NodePort da API |

Antes de aplicar este serviço, crie o Secret local:

`powershell
kubectl create secret generic frameflow-api-secret -n frameflow --from-literal=DATABASE_PASSWORD=<senha-do-banco> --from-literal=JWT_SECRET=<segredo-jwt>
`md-placeholder

Aplicar somente este serviço, considerando que a infra já está aplicada:

```powershell
kubectl apply -f .\frameflow-api\k8s
```

Validar:

```powershell
kubectl get pods -n frameflow -l app=frameflow-api
kubectl logs -f deployment/frameflow-api -n frameflow
```

## Execução Local

Solução completa:

```powershell
docker compose up --build -d
```

Somente a API:

```powershell
mvn clean package
mvn spring-boot:run
```

A execução isolada exige PostgreSQL e Kafka disponíveis.

## Testes

```powershell
mvn test
```

## Observabilidade

- `GET /actuator/health`
- `GET /actuator/info`
- `GET /actuator/prometheus`

## Evoluções Recomendadas

- Usar object storage para uploads e ZIPs.
- Implementar outbox transacional para publicação Kafka.
- Adicionar tracing distribuído.
- Usar secrets gerenciados em ambiente produtivo.