## Launching the project

1. Clone or download the project.
2. Open a terminal in the project root.
3. Start the complete application:

```bash
docker compose up -d --build
```

To check the status of the services:
```bash
docker compose ps
```

To follow the application logs:
```bash
docker compose logs -f
```

To view the logs of a specific service:
```bash
docker compose logs -f event-service
docker compose logs -f reservation-service
docker compose logs -f notification-service
```

To stop the application:
```bash
docker compose down
```

## Available interfaces

API Gateway | http://localhost:8082 |
Eureka Dashboard | http://localhost:8761 |
Keycloak Administration | http://localhost:8180 |   => admin / admin123
RabbitMQ Management | http://localhost:15672 |   => eventhub / eventhub123
Notification Health Check | http://localhost:3000/health |

The RabbitMQ management interface uses the credentials configured in `docker-compose.yml`.

## users in keycloak
admin | eventhub123 | ADMIN |
organizer | eventhub123 | ORGANISATEUR |
participant | eventhub123 | PARTICIPANT |

```http
http://localhost:8180/realms/eventhub/protocol/openid-connect/token
```
Use `x-www-form-urlencoded` with these fields:
- `client_id`: `eventhub-client`
- `grant_type`: `password`
- `username`: the demo username
- `password`: the corresponding password
