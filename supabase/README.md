# Local Supabase Setup

## Prerequisites
- Docker and Docker Compose installed

## Starting Local Supabase

```bash
docker-compose up -d
```

## Accessing Services

- **Supabase Studio**: http://localhost:3000
- **API Gateway (Kong)**: http://localhost:8000
- **PostgreSQL**: localhost:5432
- **Auth API**: http://localhost:8000/auth/v1
- **REST API**: http://localhost:8000/rest/v1
- **Realtime**: ws://localhost:8000/realtime/v1

## Configuration

### Supabase URL
```
http://localhost:8000
```

### Anon Key (JWT)
For local development, use this JWT token:
```
eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJyb2xlIjoiYW5vbiIsImlhdCI6MTYxNjIzOTAyMn0.th8xDWM5RdLBfWP2WVjbdXAB0BLdXPp6h4s0mjr5m2E
```

Note: This is generated from the JWT secret in docker-compose.yml

## Stopping Supabase

```bash
docker-compose down
```

## Resetting Database

```bash
docker-compose down -v
docker-compose up -d
```

## Database Schema

The database includes:
- `profiles`: User profiles
- `games`: Game instances
- `game_players`: Players in each game
- `game_actions`: Game action history

All tables have Row Level Security (RLS) enabled.
