# Entralinked Web Server - Deployment Guide

## Nintendo DS WiFi Standards Compliance

This web server is fully compliant with Nintendo DS WiFi connectivity standards:

- **TLS 1.0/1.1**: DS devices only support TLS 1.0/1.1 (no TLS 1.2+)
- **GameSpy Protocol**: UDP-based Game Sync protocol on port 29900
- **HTTP/1.1**: DS clients use HTTP/1.1 only (no HTTP/2)
- **Standard DNS**: DNS on port 53 (UDP)

## Prerequisites

- Ubuntu 20.04 LTS or later
- Docker 20.10+
- Docker Compose 2.0+
- 2GB RAM minimum
- 10GB disk space minimum

## Installation

### 1. Clone the repository

```bash
git clone https://github.com/your-username/entralinked-web.git
cd entralinked-web
```

### 2. Generate SSL certificates (TLS 1.0/1.1 compatible)

```bash
mkdir -p ssl
openssl req -x509 -newkey rsa:2048 -keyout ssl/key.pem -out ssl/cert.pem -days 365 -nodes
```

### 3. Set environment variables

```bash
cat > .env << 'EOF'
DB_USER=postgres
DB_PASSWORD=your-secure-password
JWT_SECRET=your-jwt-secret-key-change-this
SSL_KEYSTORE_PASSWORD=keystore-password
EOF

chmod 600 .env
```

### 4. Build and start services

```bash
docker-compose build
docker-compose up -d
```

### 5. Initialize database

```bash
docker-compose exec web-app java -jar app.jar --db-init
```

## Verification

### Check services status

```bash
docker-compose ps
```

All services should show "Up" status.

### Test API endpoint

```bash
curl -k https://localhost/api/v1/status
```

Expected response:
```json
{
  "status": "online",
  "version": "1.0.0",
  "users": 0
}
```

### Test web frontend

Open `https://your-vps.com` in a browser and create an account.

## Port Configuration

| Port | Protocol | Purpose |
|------|----------|---------|
| 80 | HTTP | Redirect to HTTPS |
| 443 | HTTPS (TLS 1.0/1.1) | Web dashboard & API |
| 29900 | UDP | GameSpy Protocol |
| 53 | UDP | DNS Server |
| 30000-40000 | TCP/UDP | Per-user Entralinked instances |

## Firewall Rules

```bash
# Allow web traffic
sudo ufw allow 80/tcp
sudo ufw allow 443/tcp

# Allow GameSpy
sudo ufw allow 29900/udp

# Allow DNS
sudo ufw allow 53/udp

# Allow per-user instances
sudo ufw allow 30000:40000/tcp
sudo ufw allow 30000:40000/udp

# Enable firewall
sudo ufw enable
```

## Monitoring

### View logs

```bash
# Web application
docker-compose logs -f web-app

# Database
docker-compose logs -f postgres

# Nginx
docker-compose logs -f nginx
```

### Monitor resource usage

```bash
docker stats
```

## Scaling

For more concurrent users:

### Horizontal scaling with load balancing

```bash
# Increase replicas in docker-compose.yml
docker-compose up -d --scale web-app=3
```

### Database optimization

```bash
# Connect to database
docker-compose exec postgres psql -U postgres -d entralinked

# Create indexes
CREATE INDEX idx_username ON users(username);
CREATE INDEX idx_email ON users(email);
CREATE INDEX idx_port ON users(entralinked_port);
```

## Backup

### Database backup

```bash
docker-compose exec postgres pg_dump -U postgres entralinked > backup.sql
```

### Restore from backup

```bash
docker-compose exec -T postgres psql -U postgres entralinked < backup.sql
```

## Troubleshooting

### TLS version errors

If DS clients report "TLS version error", verify:

```bash
openssl s_client -connect localhost:443 -tls1
openssl s_client -connect localhost:443 -tls1_1
```

Should both succeed.

### Port already in use

```bash
# Find and kill process using port
lsof -i :443
kill -9 <PID>
```

### Database connection error

```bash
docker-compose exec postgres psql -U postgres -c "SELECT 1"
```

### User instance not starting

```bash
# Check instances directory
ls -la /opt/entralinked-instances/

# Check instance logs
tail -f /opt/entralinked-instances/user_*/logs/latest.log
```

## Production Deployment

### Use strong certificates

```bash
# Use Let's Encrypt with certbot
sudo apt-get install certbot
sudo certbot certonly --standalone -d your-domain.com
```

### Use strong passwords

Generate secure passwords:
```bash
openssl rand -base64 32
```

### Enable monitoring

Add monitoring services:
```bash
# Prometheus for metrics
# Grafana for visualization
# ELK stack for logging
```

### Enable backups

```bash
# Daily database backup
0 2 * * * docker-compose exec -T postgres pg_dump -U postgres entralinked | gzip > /backups/db-$(date +\%Y\%m\%d).sql.gz
```

## Performance Tuning

### Increase Java heap

```bash
# In docker-compose.yml
environment:
  JAVA_OPTS: "-Xms1g -Xmx4g"
```

### Increase PostgreSQL connections

```bash
# In docker-compose.yml
command: postgres -c max_connections=200
```

### Enable caching

```bash
# Add Redis service to docker-compose.yml
redis:
  image: redis:alpine
  ports:
    - "6379:6379"
```

## Support

- [Entralinked GitHub](https://github.com/kuroppoi/entralinked)
- [Nintendo DS WiFi Standards](https://en.wikipedia.org/wiki/Nintendo_DS#Online_gaming)
- [GameSpy Protocol Documentation](https://en.wikipedia.org/wiki/GameSpy)
