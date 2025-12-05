# Quick Setup Guide

## 1. PostgreSQL Setup (Windows)

### Install PostgreSQL
Download and install from: https://www.postgresql.org/download/windows/

### Create Database
Open SQL Shell (psql) and run:
```sql
CREATE DATABASE chatdb;
```

Or use pgAdmin 4 (comes with PostgreSQL installer).

## 2. RabbitMQ Setup (Windows)

### Install Erlang
Download from: https://www.erlang.org/downloads
Install with default settings.

### Install RabbitMQ
Download from: https://www.rabbitmq.com/download.html
Install with default settings.

### Start RabbitMQ
RabbitMQ runs as a Windows service automatically.

Or use Docker:
```powershell
docker compose up -d
```

## 3. Configure Application

Edit `src/main/resources/application.properties`:

```properties
# If your PostgreSQL has different credentials:
spring.datasource.username=your_username
spring.datasource.password=your_password

# If RabbitMQ has different credentials:
spring.rabbitmq.username=your_username
spring.rabbitmq.password=your_password
```

## 4. Run Application

```powershell
# Build
mvn clean install

# Run
mvn spring-boot:run
```

## 5. Test the Application

1. Open http://localhost:8080
2. Register a new user (e.g., "alice")
3. Open another browser window (or incognito)
4. Register another user (e.g., "bob")
5. Start chatting!

## Common Issues

### Port 8080 already in use
Change port in `application.properties`:
```properties
server.port=8081
```

### Cannot connect to PostgreSQL
- Check if PostgreSQL service is running
- Verify credentials
- Check if port 5432 is open

### Cannot connect to RabbitMQ
- Check if RabbitMQ service is running
- Check Windows Services (services.msc)
- Default credentials: guest/guest

## Environment Variables (Alternative to editing properties file)

Set these in your system or IDE:
```
DB_HOST=localhost
DB_PORT=5432
DB_NAME=chatdb
DB_USER=postgres
DB_PASSWORD=postgres
RABBITMQ_HOST=localhost
RABBITMQ_PORT=5672
RABBITMQ_USER=guest
RABBITMQ_PASS=guest
JWT_SECRET=your_secret_key_here
```
