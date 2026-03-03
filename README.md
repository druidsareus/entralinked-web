# Entralinked Web Server - Multi-User VPS

A production-ready web server allowing multiple users to connect their Nintendo DS devices to Entralinked through a centralized VPS.

## Architecture

```
┌─────────────────────┐
│  Nintendo DS        │
│  (WiFi Connection)  │
└──────────┬──────────┘
           │
    ┌──────▼────────┐
    │   TLS 1.0/1.1 │
    │   Encrypted   │
    └──────┬────────┘
           │
    ┌──────▼─────────────────┐
    │  Nginx Reverse Proxy   │
    │  - Port 443 (HTTPS)    │
    │  - Port 29900 (GameSpy)│
    └──────┬─────────────────┘
           │
    ┌──────▼──────────────────────────┐
    │  Entralinked Web Server         │
    │  - User Management              │
    │  - Device Routing               │
    │  - Profile Management           │
    └──────┬──────────────────────────┘
           │
    ┌──────▼──────────────────────────┐
    │  User Instance Servers          │
    │  - Per-user Entralinked         │
    │  - GameSpy (port 29900)         │
    │  - DNS (port 53)                │
    │  - HTTP (port 80/443)           │
    └─────────────────────────────────┘
```

## Nintendo DS WiFi Standards Compliance

- **TLS 1.0/1.1**: DS devices only support TLS 1.0/1.1 (no TLS 1.2+)
- **GameSpy Protocol**: UDP-based on port 29900
- **DNS**: Standard DNS on port 53
- **HTTP**: Supports HTTP/1.1 only (no HTTP/2)

## Features

- **Multi-User Support**: Each user gets their own Entralinked instance
- **User Authentication**: Secure user registration and login
- **Device Management**: Manage multiple DS devices per user
- **Web Dashboard**: Monitor sync status and configure settings
- **REST API**: Complete API for third-party integrations
- **TLS Compatibility**: TLS 1.0/1.1 for DS devices, modern TLS for web

## Deployment

### Requirements
- Ubuntu 20.04 LTS or later
- Docker & Docker Compose
- 2GB RAM minimum per concurrent user
- PostgreSQL database
- Java 25 LTS (for Entralinked instances)

### Quick Start

```bash
docker-compose up -d
```

Access web dashboard: https://your-vps.com/dashboard

## Configuration

See [DEPLOYMENT.md](documentation/DEPLOYMENT.md) for detailed setup instructions.

## API Documentation

See [API.md](documentation/API.md) for REST API reference.

## Security Considerations

- All traffic encrypted with TLS 1.0/1.1 for DS compatibility
- User sessions managed with JWT tokens
- Database credentials stored in environment variables
- Per-user isolation for security
- Regular security updates for dependencies

## Performance

- Horizontal scaling: Add more servers for more concurrent users
- Nginx load balancing: Distributes traffic across instances
- Connection pooling: Efficient database usage
- Caching: Reduces database queries

## License

Same license as Entralinked
