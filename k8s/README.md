# Kubernetes - FrameFlow API

Manifests Kubernetes próprios do projeto `frameflow-api`.

## Recursos

| Arquivo | Recurso |
| --- | --- |
| `00-configmap.yaml` | Configurações da API |
| `01-secret.template` | Modelo do Secret local, não aplicado automaticamente |
| `02-deployment.yaml` | Deployment da API |
| `03-service.yaml` | Service NodePort da API |

## Dependências Externas

A API depende da infraestrutura compartilhada em `Entrega 5/k8s`:

- PostgreSQL
- Redpanda/Kafka
- PVC `frameflow-uploads`
- PVC `frameflow-outputs`

## Criar Secret Local

Antes de aplicar a API, crie o Secret no cluster:

```powershell
kubectl create secret generic frameflow-api-secret -n frameflow --from-literal=DATABASE_PASSWORD=<senha-do-banco> --from-literal=JWT_SECRET=<segredo-jwt>
```

O arquivo `01-secret.template` serve apenas como referência e não deve conter valores reais.

## Aplicar

A partir da pasta `Entrega 5`:

```powershell
kubectl apply -f .\frameflow-api\k8s
```

## Validar

```powershell
kubectl get pods -n frameflow -l app=frameflow-api
kubectl logs -f deployment/frameflow-api -n frameflow
```

Com port-forward ativo:

```text
http://localhost:30080/actuator/health
http://localhost:30080/swagger-ui/index.html
```