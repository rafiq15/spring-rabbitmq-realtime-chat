# Spring Chat with RabbitMQ - Secure Version

A real-time chat application built with Spring Boot, RabbitMQ, WebSocket, Hibernate JPA, and PostgreSQL with user authentication.

## Features

- ✅ **User Registration & Login** - Secure authentication with JWT tokens
- ✅ **User Management** - Store users in PostgreSQL database
- ✅ **Online/Offline Status** - Real-time user presence tracking
- ✅ **User List** - View all registered users with online/offline indicators
- ✅ **Real-time Messaging** - WebSocket-based instant messaging
- ✅ **Message Routing** - RabbitMQ for reliable message delivery
- ✅ **Secure** - Password encryption with BCrypt
- ✅ **Persistent Sessions** - JWT token stored in localStorage

## Technology Stack

- **Backend:** Spring Boot 3.2.0, Spring Security, Spring Data JPA
- **Database:** PostgreSQL
- **Message Broker:** RabbitMQ
- **Authentication:** JWT (JSON Web Tokens)
- **WebSocket:** STOMP over SockJS
- **Frontend:** HTML5, CSS3, Vanilla JavaScript

## Prerequisites

- Java 17+
- Maven 3.6+
- PostgreSQL 12+
- RabbitMQ 3.9+

## Database Setup

1. Install PostgreSQL and create a database:

```sql
CREATE DATABASE chatdb;
CREATE USER postgres WITH PASSWORD 'postgres';
GRANT ALL PRIVILEGES ON DATABASE chatdb TO postgres;
```

2. The application will automatically create tables on startup using Hibernate DDL auto-update.

## RabbitMQ Setup

1. Start RabbitMQ with Docker:
   ```bash
   docker compose up -d
   ```

   Or install locally:
   - **Windows:** Download from https://www.rabbitmq.com/download.html
   - **Linux:** `sudo apt-get install rabbitmq-server`
   - **Mac:** `brew install rabbitmq`

2. Enable RabbitMQ Management Plugin (optional):
   ```bash
   rabbitmq-plugins enable rabbitmq_management
   ```
   Access at: http://localhost:15672 (guest/guest)

## Configuration

Update `src/main/resources/application.properties` if needed:

```properties
# PostgreSQL Configuration
spring.datasource.url=jdbc:postgresql://localhost:5432/chatdb
spring.datasource.username=postgres
spring.datasource.password=postgres

# RabbitMQ Configuration
spring.rabbitmq.host=localhost
spring.rabbitmq.port=5672
spring.rabbitmq.username=guest
spring.rabbitmq.password=guest

# JWT Secret (change in production!)
jwt.secret=mySecretKeyForJWTTokenGenerationAndValidation12345678901234567890
jwt.expiration=86400000
```

## Running the Application

1. **Build the project:**
   ```bash
   mvn clean package
   ```

2. **Run the application:**
   ```bash
   mvn spring-boot:run
   ```

3. **Access the application:**
   Open your browser and navigate to: http://localhost:8080

## Usage

### Registration
1. Click on "Register here" link
2. Fill in username, email, and password (minimum 6 characters)
3. Optionally add your full name
4. Click "Register"

### Login
1. Enter your username and password
2. Click "Login"
3. You'll be connected to the chat immediately

### Chatting
1. View all registered users in the left sidebar
2. Online users are shown with green "● online" indicator
3. Offline users are shown with gray "● offline" indicator
4. Click on any user to start chatting
5. Type your message and press Enter or click Send

### Logout
- Click the "Disconnect" button in the top right

## API Endpoints

### Authentication
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - Login user
- `POST /api/auth/logout` - Logout user (requires JWT)

### Users
- `GET /api/auth/users` - Get all users with status
- `GET /api/auth/users/online` - Get only online users
- `GET /api/users` - Get online usernames (WebSocket)
- `GET /api/users/all` - Get all users with full details (requires JWT)

### WebSocket
- `STOMP /ws` - WebSocket endpoint
- `/app/chat.send` - Send message
- `/user/queue/messages` - Receive personal messages
- `/topic/users` - Receive user list updates

## Security Features

- **Password Encryption:** BCrypt hashing algorithm
- **JWT Tokens:** Secure token-based authentication
- **CORS Enabled:** Cross-origin requests allowed (configure for production)
- **Session Management:** Stateless JWT authentication
- **Protected Endpoints:** Authentication required for most endpoints

## Database Schema

### Users Table
```sql
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100),
    is_online BOOLEAN DEFAULT FALSE,
    last_seen TIMESTAMP,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);
```

## Troubleshooting

### PostgreSQL Connection Issues
- Ensure PostgreSQL is running
- Check database credentials in application.properties
- Verify database exists: `psql -U postgres -l`

### RabbitMQ Connection Issues
- Ensure RabbitMQ is running: `docker compose ps` or `systemctl status rabbitmq-server`
- Check RabbitMQ logs
- Verify connection: `rabbitmqctl status`

### WebSocket Connection Issues
- Check browser console for errors
- Ensure port 8080 is not blocked by firewall
- Clear browser cache and localStorage
