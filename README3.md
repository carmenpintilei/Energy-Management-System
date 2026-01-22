# Energy Management System — Advanced Microservices Platform

**Project developed for the "Distributed Systems" course, Year IV, Semester I**

This project represents a comprehensive distributed application for energy management and monitoring. The system enables users to manage their personal devices, view real-time energy consumption with interactive charts, receive live notifications via WebSocket, and interact with an AI-powered customer support chatbot. Administrators have full control over users, devices, and system-wide monitoring.

---

## Project Overview

This is an extended Energy Management System built on a microservices architecture that includes:

- **Real-time monitoring** with hourly energy consumption aggregation
- **WebSocket communication** for live updates and notifications
- **AI-powered customer support** using Google Gemini API
- **Device energy consumption tracking** with historical data
- **Load balancing** across multiple monitoring service instances
- **Notification system** for alerts and events
- **User authentication** with JWT and role-based access control
- **Message-driven architecture** using RabbitMQ

---

## System Architecture

The application follows a fully containerized microservices model where components communicate via HTTP, RabbitMQ, and WebSocket protocols.

### Architectural Diagram

```
                        User/Admin
                             ↓
                    Frontend (React + Vite)
                             ↓
                  Traefik Reverse Proxy
                             ↓
    ┌────────────────────────┴────────────────────────┐
    ↓                        ↓                        ↓
Auth Service          User Service            Device Service
    ↓                        ↓                        ↓
PostgreSQL             PostgreSQL              PostgreSQL
(ds_auth)              (ds_user)               (ds_device)
                                                      ↓
                                                  RabbitMQ
                                                   (Events)
                                                      ↓
                                          Load Balancing Service
                                                      ↓
                        ┌─────────────────┬───────────┴───────────┐
                        ↓                 ↓                       ↓
              Monitoring Service #1  Monitoring #2      Monitoring #3
              (ingestion-queue-1)   (ingestion-queue-2) (ingestion-queue-3)
                        └─────────────────┴───────────┬───────────┘
                                                      ↓
                                              PostgreSQL
                                            (ds_monitoring)
                                                      ↓
                                          Frontend Dashboard
                                             (Charts.js)

                        WebSocket Service ←→ Frontend (Real-time)
                                ↑
                            RabbitMQ
                         (Notifications)

                        Chat Service (AI) ←→ Frontend (Support)
                                ↓
                          Gemini API
                                ↓
                          PostgreSQL
                           (ds_chat)
```

---

## Main Components

| Component | Type | Technology | Port | Description |
|-----------|------|------------|------|-------------|
| Frontend | UI | React 18 + Vite + Nginx | 5173 / 80 | Web interface for users and administrators |
| Reverse Proxy | Gateway | Traefik v3.2 | 80, 8080 | Request routing and load balancing |
| Auth Service | Backend | Spring Boot 3.x | 8081 | Authentication, JWT tokens, role management |
| User Service | Backend | Spring Boot 3.x | 8082 | User CRUD operations and management |
| Device Service | Backend | Spring Boot 3.x | 8083 | Device CRUD, assignment to users |
| Monitoring Service (x3) | Backend | Spring Boot 3.x | Internal | Energy consumption data processing |
| Chat Service | Backend | Spring Boot 3.x | 8088 | AI-powered customer support chatbot |
| WebSocket Service | Backend | Spring Boot 3.x | 8087 | Real-time notifications and messaging |
| Load Balancing Service | Backend | Spring Boot 3.x | Internal | Message distribution to monitoring instances |
| RabbitMQ Broker | Message Queue | RabbitMQ 3 | 5672 / 45672 | Event-driven messaging |
| PostgreSQL (x5) | Database | PostgreSQL 16 | 5433–5438 | Separate database per service |

---

## Technology Stack

### Frontend Technologies
- **React 18** with Vite build tool
- **Axios** for HTTP requests
- **Chart.js** for data visualization and energy consumption graphs
- **WebSocket Client** for real-time communication
- **Nginx** for production deployment
- Modern responsive design with pastel color scheme

### Backend Technologies
- **Java 17 / 21**
- **Spring Boot 3.x**
- **Spring Security** with JWT authentication
- **Spring Data JPA** / Hibernate ORM
- **Spring AMQP** for RabbitMQ integration
- **Spring WebSocket** with STOMP protocol
- **PostgreSQL 16**
- **Maven** for dependency management

### AI Integration
- **Google Gemini API** for natural language processing
- **RestTemplate** for external API communication
- **Jackson** for JSON parsing
- Secure API key management via environment variables

### DevOps & Infrastructure
- **Docker** containerization
- **Docker Compose** for orchestration
- **Traefik** reverse proxy and load balancer
- Multi-stage Docker builds for optimization
- Persistent volumes for database storage
- Docker network: `sd_net`
- Health checks for service availability

---

## Installation and Setup

### Prerequisites
- Docker Engine 20.x or higher
- Docker Compose v2.x or higher
- Git
- Available ports: 80, 5173, 5672, 8080-8088, 5433-5438, 45672

### Step 1: Clone Repository
```bash
git clone <repository-url>
cd sd_project
```

### Step 2: Create Docker Network
```bash
docker network create sd_net
```

### Step 3: Configure Environment Variables
Create a `.env` file in the root directory with your Gemini API key:
```
GEMINI_API_KEY=your_gemini_api_key_here
```

To obtain a Gemini API key:
1. Visit https://makersuite.google.com/app/apikey
2. Create a new API key
3. Copy and paste it into the `.env` file

### Step 4: Build and Start All Services
```bash
docker compose up --build
```

This command will:
- Build all Spring Boot microservices from source
- Start 5 PostgreSQL database instances
- Launch RabbitMQ message broker with management UI
- Deploy 3 monitoring service replicas for load balancing
- Start WebSocket and Chat services
- Build and serve React frontend with Nginx
- Configure Traefik routing automatically

### Step 5: Verify Deployment
```bash
docker ps
```

Expected active containers:
- `frontend`
- `reverse-proxy`
- `auth_service`
- `user_service`
- `device_service`
- `monitoring_service_1`
- `monitoring_service_2`
- `monitoring_service_3`
- `chat_service`
- `websocket_microservice`
- `load_balancing_service`
- `rabbitmq`
- `db-auth`, `db-user`, `db-device`, `db-monitoring`, `db_chat`

---

## Application Access Points

| Component | URL | Description |
|-----------|-----|-------------|
| Frontend | http://localhost:5173 | Main user interface |
| Traefik Dashboard | http://localhost:8080 | Routing and service health |
| RabbitMQ Management | http://localhost:45672 | Message queue monitoring |
| Auth Service API | http://localhost/auth/api/auth | Authentication endpoints |
| User Service API | http://localhost/user/api/users | User management |
| Device Service API | http://localhost/device/api/devices | Device management |
| Chat Service | http://localhost:8088 | AI chatbot endpoints |
| WebSocket Service | ws://localhost:8087 | Real-time connections |

### Default Credentials

**RabbitMQ:**
- Username: `guest`
- Password: `guest`

**PostgreSQL:**
- Username: `postgres`
- Password: `root` (auth, user, device, monitoring)
- Password: `postgres` (chat)

---

## Authentication and Authorization

### User Registration and Role Assignment

- The **first user** to register automatically becomes **ADMIN**
- All subsequent users are assigned the **USER** role
- Roles cannot be changed after registration (by design)

### Role-Based Permissions

| Role | Permissions |
|------|-------------|
| **ADMIN** | • Full CRUD on users<br>• Full CRUD on devices<br>• Assign/unassign devices to users<br>• View all consumption data<br>• Access admin dashboard |
| **USER** | • View only personal devices<br>• Monitor own energy consumption<br>• View consumption charts<br>• Receive notifications<br>• Use AI chatbot |

### JWT Token Configuration
- Secret Key: `carmencarmencarmencarmencarmencarmencarmencarmennn`
- Expiration: 86400000 ms (24 hours)
- Tokens must be included in `Authorization: Bearer <token>` header

---

## API Documentation

### Auth Service (`/auth/api/auth`)

**Public Endpoints:**
- `POST /register` — Register new user
  ```json
  {
    "username": "user@example.com",
    "password": "securePassword123"
  }
  ```
- `POST /login` — Authenticate and receive JWT token
  ```json
  {
    "username": "user@example.com",
    "password": "securePassword123"
  }
  ```

**Protected Endpoints:**
- `GET /validate?token=<jwt>` — Validate JWT token
- `GET /is-admin?token=<jwt>` — Check if user has ADMIN role

**Internal Endpoints:**
- `DELETE /internal/{id}` — Delete user (called by User Service)

### User Service (`/user/api/users`)

All endpoints require valid JWT token.

- `GET /getAllUsers` — List all users (ADMIN only)
- `GET /user/{id}` — Get user by ID
- `PUT /updateUser/{id}` — Update user information
  ```json
  {
    "username": "updated@example.com",
    "age": 25,
    "address": "New Address"
  }
  ```
- `DELETE /deleteUser/{id}` — Delete user (ADMIN only)

### Device Service (`/device/api/devices`)

All endpoints require valid JWT token.

- `GET /getAllDevices` — List all devices (ADMIN only)
- `GET /user/{userId}` — Get devices for specific user
- `POST /createDevice` — Create new device
  ```json
  {
    "description": "Smart Refrigerator",
    "maxConsumption": 150.5,
    "userId": "user-uuid"
  }
  ```
- `PUT /updateDevice/{id}` — Update device information
- `DELETE /deleteDevice/{id}` — Delete device
- `PUT /{deviceId}/assign/{userId}` — Assign device to user (ADMIN only)
- `PUT /{deviceId}/unassign/{userId}` — Unassign device from user (ADMIN only)

### Monitoring Service (Internal)

Accessible through frontend dashboard.

- `GET /api/monitoring/{deviceId}/consumption?date=YYYY-MM-DD` — Get hourly consumption for specific date
- Returns array of hourly consumption values for visualization

### Chat Service (`/chat`)

- `POST /chat/ask` — Send question to AI chatbot
  ```json
  {
    "userId": "user-uuid",
    "question": "How can I reduce my energy consumption?"
  }
  ```
  Response:
  ```json
  {
    "response": "To reduce energy consumption, consider...",
    "timestamp": "2026-01-22T21:45:00"
  }
  ```
- `GET /chat/history/{userId}` — Retrieve chat history for user

### WebSocket Service

**Connection Endpoint:** `ws://localhost:8087/ws`

**Subscription Channels:**
- `/topic/notifications` — System-wide notifications
- `/topic/alerts` — Energy consumption alerts
- `/user/queue/messages` — User-specific messages

---

## Monitoring Data Flow

### Architecture Overview

1. **Data Generation** (simulated in this implementation)
   - Data Simulator generates realistic energy consumption measurements
   - Measurements include: `deviceId`, `timestamp`, `measurement` (in kWh)

2. **Message Publishing**
   - Consumption data is published to RabbitMQ exchange: `device-events-exchange`
   - Messages routed to `device.created`, `device.updated`, `device.deleted` routing keys

3. **Load Balancing**
   - Load Balancing Service receives consumption measurements
   - Distributes messages across 3 dedicated queues using round-robin:
     - `ingestion-queue-1`
     - `ingestion-queue-2`
     - `ingestion-queue-3`

4. **Data Processing**
   - 3 Monitoring Service replicas consume from their assigned queues
   - Each service aggregates measurements by hour
   - Hourly consumption calculated as sum of measurements per hour

5. **Data Persistence**
   - All monitoring replicas write to shared PostgreSQL database
   - Table: `hourly_consumption`
   - Columns: `id`, `device_id`, `timestamp`, `energy_consumption`

6. **Data Visualization**
   - Frontend fetches hourly data via REST API
   - Chart.js renders interactive line/bar charts
   - Real-time updates pushed via WebSocket

### Example Consumption Message

```json
{
  "deviceId": "550e8400-e29b-41d4-a716-446655440000",
  "timestamp": "2026-01-22T21:30:00Z",
  "measurement": 7.22
}
```

---

## AI Customer Support

### Overview

The Chat Service integrates **Google Gemini API** to provide intelligent, context-aware customer support for energy management questions.

### Core Features

- Natural language understanding
- Energy consumption advice
- Device management help
- Troubleshooting assistance
- Chat history persistence

### Implementation Details

**Service Class:** `GeminiService.java`

**Key Methods:**
- `getAnswer(String question)` — Sends question to Gemini API and returns response
- Uses `RestTemplate` for HTTP communication
- Implements error handling and fallback responses
- Parses JSON response using Jackson

**API Integration:**
```java
String apiUrl = "https://generativelanguage.googleapis.com/v1beta/models/gemini-pro:generateContent?key=" + apiKey;

// Request body
{
  "contents": [{
    "parts": [{"text": "user question here"}]
  }]
}
```

### Example Usage

**Request:**
```bash
POST http://localhost:8088/chat/ask
Content-Type: application/json

{
  "userId": "user-123",
  "question": "How can I reduce my energy consumption during peak hours?"
}
```

**Response:**
```json
{
  "response": "To reduce energy consumption during peak hours, consider these strategies:\n\n1. Shift high-energy tasks to off-peak hours (typically after 9 PM)\n2. Use programmable thermostats to reduce heating/cooling during peaks\n3. Minimize use of major appliances like dishwashers and washing machines\n4. Enable 'eco mode' on devices that support it\n5. Monitor your consumption dashboard to identify peak usage patterns",
  "timestamp": "2026-01-22T21:45:30Z"
}
```

### Benefits

- 24/7 availability
- Instant responses
- Personalized advice
- Reduces support workload
- Improves user experience

---

## WebSocket Real-Time Communication

### Overview

The WebSocket microservice enables bidirectional, real-time communication between the server and connected clients using the STOMP protocol over WebSocket.

### Capabilities

- **Live Notifications:** System events pushed to users instantly
- **Real-time Data Updates:** Consumption data updates without polling
- **Chat Messaging:** Support for real-time chat applications
- **System Alerts:** Critical notifications (threshold exceeded, device offline, etc.)

### Connection Details

**WebSocket Endpoint:** `ws://localhost:8087/ws`

**Protocol:** STOMP (Simple Text Oriented Messaging Protocol)

**Supported Destinations:**
- `/topic/notifications` — Broadcast to all users
- `/topic/alerts` — Energy consumption alerts
- `/user/queue/messages` — Private user messages
- `/user/{userId}/queue/notifications` — User-specific notifications

### Example Events

**Energy Threshold Alert:**
```json
{
  "type": "THRESHOLD_EXCEEDED",
  "deviceId": "device-uuid",
  "deviceName": "Smart Refrigerator",
  "currentConsumption": 175.5,
  "maxConsumption": 150.0,
  "timestamp": "2026-01-22T21:45:00Z"
}
```

**Device Status Change:**
```json
{
  "type": "DEVICE_STATUS",
  "deviceId": "device-uuid",
  "status": "ONLINE",
  "timestamp": "2026-01-22T21:45:00Z"
}
```

### Benefits

- No page refresh required
- Sub-second latency
- Reduced server load (no polling)
- Enhanced user experience
- Instant feedback

---

## Load Balancing Architecture

### Overview

The system implements load balancing for the Monitoring Service to handle high-throughput energy consumption data using RabbitMQ-based message distribution.

### Architecture Components

1. **Load Balancing Service**
   - Receives all device consumption events
   - Implements round-robin distribution algorithm
   - Routes messages to one of 3 dedicated queues

2. **Monitoring Service Replicas (3 instances)**
   - Each instance consumes from a dedicated queue
   - Independent processing for parallel throughput
   - Shared database for consistent data storage

3. **Queue Configuration**
   - `ingestion-queue-1` → `monitoring_service_1`
   - `ingestion-queue-2` → `monitoring_service_2`
   - `ingestion-queue-3` → `monitoring_service_3`

### Benefits

- **Horizontal Scalability:** Add more replicas as needed
- **High Availability:** Service continues if one replica fails
- **Increased Throughput:** 3x processing capacity
- **Load Distribution:** Even distribution prevents bottlenecks
- **Fault Tolerance:** Failed messages can be reprocessed

### Configuration

Each monitoring service is configured with its dedicated queue:

```yaml
monitoring_service_1:
  environment:
    MONITORING_QUEUE: ingestion-queue-1

monitoring_service_2:
  environment:
    MONITORING_QUEUE: ingestion-queue-2

monitoring_service_3:
  environment:
    MONITORING_QUEUE: ingestion-queue-3
```

---

## Reverse Proxy Configuration — Traefik

### Overview

Traefik v3.2 serves as the API Gateway, handling request routing, load balancing, and service discovery.

### Routing Rules

| URL Prefix | Target Service | Internal Port | StripPrefix |
|------------|----------------|---------------|-------------|
| `/auth/*` | Auth Service | 8080 | Yes |
| `/user/*` | User Service | 8080 | Yes |
| `/device/*` | Device Service | 8080 | Yes |
| `/` | Frontend | 80 | No |

### How It Works

**StripPrefix Middleware** removes the prefix before forwarding requests:

```
Client Request: http://localhost/auth/api/auth/login
          ↓
Traefik matches: /auth/*
          ↓
Strips prefix: /auth
          ↓
Forwards to Auth Service: /api/auth/login
```

### Dashboard

Access Traefik Dashboard at: **http://localhost:8080**

View:
- Active services and their health status
- Routing rules and configurations
- Request metrics and logs
- Load balancer status

---

## Database Structure

### Auth Database (`ds_auth`)

**Table: `users`**
| Column | Type | Description |
|--------|------|-------------|
| id | UUID | Primary key |
| username | VARCHAR | Unique username/email |
| password | VARCHAR | BCrypt hashed password |
| role | VARCHAR | ADMIN or USER |

### User Database (`ds_user`)

**Table: `users`**
| Column | Type | Description |
|--------|------|-------------|
| id | UUID | Primary key (matches auth ID) |
| username | VARCHAR | Username/email |
| age | INTEGER | User age |
| address | VARCHAR | User address |
| role | VARCHAR | ADMIN or USER |

### Device Database (`ds_device`)

**Table: `devices`**
| Column | Type | Description |
|--------|------|-------------|
| id | UUID | Primary key |
| description | VARCHAR | Device name/description |
| max_consumption | DOUBLE | Maximum consumption in kWh |
| user_id | UUID | Foreign key to user |

### Monitoring Database (`ds_monitoring`)

**Table: `hourly_consumption`**
| Column | Type | Description |
|--------|------|-------------|
| id | BIGINT | Primary key |
| device_id | UUID | Foreign key to device |
| timestamp | TIMESTAMP | Hour timestamp |
| energy_consumption | DOUBLE | Total kWh for the hour |

### Chat Database (`ds_chat`)

**Table: `chat_messages`**
| Column | Type | Description |
|--------|------|-------------|
| id | BIGINT | Primary key |
| user_id | UUID | User who asked question |
| message | TEXT | User's question |
| response | TEXT | AI's response |
| timestamp | TIMESTAMP | Message timestamp |

---

## Inter-Service Communication

### Internal Endpoints

Microservices communicate via internal HTTP endpoints that bypass JWT authentication for trusted service-to-service calls.

**Example: User Deletion Flow**

1. Admin deletes user via User Service
2. User Service calls Auth Service internal endpoint
3. Both services delete user records atomically

```java
// In UserService
restTemplate.exchange(
    "http://reverse-proxy/auth/api/auth/internal/" + userId,
    HttpMethod.DELETE,
    null,
    Void.class
);
```

### RabbitMQ Event-Driven Communication

Services publish events to RabbitMQ for asynchronous communication:

**Event Types:**
- `DeviceCreatedEvent`
- `DeviceUpdatedEvent`
- `DeviceDeletedEvent`
- `UserDeletedEvent`

**Example Event:**
```json
{
  "eventType": "DEVICE_CREATED",
  "deviceId": "device-uuid",
  "userId": "user-uuid",
  "maxConsumption": 150.0,
  "timestamp": "2026-01-22T21:45:00Z"
}
```

---

## Useful Commands

### Docker Management

| Command | Description |
|---------|-------------|
| `docker compose up --build` | Build and start all services |
| `docker compose up -d` | Start in detached mode |
| `docker compose down` | Stop all containers |
| `docker compose down -v` | Stop and delete volumes (reset databases) |
| `docker compose restart <service>` | Restart specific service |
| `docker compose logs <service>` | View logs for service |
| `docker compose logs -f <service>` | Follow logs in real-time |
| `docker ps` | List running containers |
| `docker exec -it <container> bash` | Access container shell |

### Database Access

```bash
# Connect to auth database
docker exec -it db-auth psql -U postgres -d ds_auth

# Connect to monitoring database
docker exec -it db-monitoring psql -U postgres -d ds_monitoring
```

### RabbitMQ Management

```bash
# List queues
docker exec -it rabbitmq rabbitmqctl list_queues

# List exchanges
docker exec -it rabbitmq rabbitmqctl list_exchanges
```

---

## Common Issues and Solutions

### Issue: Invalid or corrupt jarfile `/app/app.jar`

**Cause:** Maven build failed or JAR not properly created.

**Solution:**
```bash
# Clean and rebuild all services
mvn clean package -DskipTests
docker compose up --build
```

### Issue: Port already allocated

**Cause:** Another service using required ports (80, 5672, etc.).

**Solution:**
```bash
# Find process using port 80
netstat -ano | findstr :80

# Kill process or modify port in docker-compose.yml
ports:
  - "8085:80"  # Changed from 80:80
```

### Issue: RabbitMQ connection refused

**Cause:** RabbitMQ not fully started when services connect.

**Solution:**
Services have `depends_on` configured. If issue persists:
```bash
docker compose restart rabbitmq
docker compose restart monitoring_service_1 monitoring_service_2 monitoring_service_3
```

### Issue: Database connection timeout

**Cause:** PostgreSQL health check failing.

**Solution:**
```bash
# Check database health
docker compose ps

# View database logs
docker compose logs db-monitoring

# Restart database
docker compose restart db-monitoring
```

### Issue: Frontend cannot reach backend

**Cause:** Traefik routing misconfiguration or CORS issues.

**Solution:**
1. Check Traefik dashboard: http://localhost:8080
2. Verify all services are healthy: `docker compose ps`
3. Check frontend logs: `docker compose logs frontend`
4. Verify CORS configuration in backend services

### Issue: WebSocket connection fails

**Cause:** Incorrect WebSocket URL or CORS policy.

**Solution:**
Ensure frontend uses correct WebSocket URL:
```javascript
const socket = new SockJS('http://localhost:8087/ws');
```

### Issue: AI Chat not responding

**Cause:** Invalid or missing Gemini API key.

**Solution:**
1. Verify `.env` file exists with valid API key
2. Restart chat service:
```bash
docker compose restart chat_service
```
3. Check chat service logs:
```bash
docker compose logs chat_service
```

---

## Frontend Interface

### Design Principles

- **Modern UI/UX:** Clean, intuitive interface with pastel color palette
- **Responsive Design:** Works on desktop, tablet, and mobile devices
- **Real-time Updates:** Live data without page refresh
- **Interactive Charts:** Zoom, pan, and filter consumption data

### Pages and Features

#### For All Users

**Login Page**
- Email/username and password authentication
- JWT token storage in localStorage
- Remember me functionality
- Error handling and validation

**Registration Page**
- User information form
- Password strength validation
- Automatic role assignment
- First user becomes ADMIN

#### For Regular Users (USER Role)

**Device Dashboard**
- List of assigned devices
- Device details (name, max consumption)
- Quick stats (total devices, total consumption)

**Energy Monitoring**
- Select device from dropdown
- Date picker for historical data
- Interactive Chart.js graphs
- Hourly consumption breakdown
- Daily/weekly/monthly aggregates

**Notifications Panel**
- Real-time WebSocket notifications
- Threshold exceeded alerts
- Device status changes
- System announcements

**AI Support Chat**
- Chat interface with AI assistant
- Message history
- Quick question suggestions
- Typing indicators

#### For Administrators (ADMIN Role)

**User Management Panel**
- Complete user list with search/filter
- Create, read, update, delete users
- View user details and assigned devices
- Role management

**Device Management Panel**
- Complete device list
- CRUD operations on devices
- Assign/unassign devices to users
- Set consumption thresholds

**System Dashboard**
- Overview statistics
- Total users, devices, consumption
- Recent activity feed
- System health indicators

---

## Project Structure

```
sd_project/
├── auth_service/                   # Authentication microservice
│   ├── src/main/java/
│   ├── src/main/resources/
│   ├── Dockerfile
│   └── pom.xml
├── user_service/                   # User management microservice
│   ├── src/main/java/
│   ├── src/main/resources/
│   ├── Dockerfile
│   └── pom.xml
├── device_service/                 # Device management microservice
│   ├── src/main/java/
│   ├── src/main/resources/
│   ├── Dockerfile
│   └── pom.xml
├── monitoring_service/             # Energy monitoring (3 replicas)
│   ├── src/main/java/
│   ├── src/main/resources/
│   ├── Dockerfile
│   └── pom.xml
├── chat_service/                   # AI chatbot microservice
│   ├── src/main/java/
│   ├── src/main/resources/
│   ├── Dockerfile
│   └── pom.xml
├── websocket_microservice/         # Real-time communication service
│   ├── src/main/java/
│   ├── src/main/resources/
│   ├── Dockerfile
│   └── pom.xml
├── load_balancing_service/         # Load balancer for monitoring
│   ├── src/main/java/
│   ├── src/main/resources/
│   ├── Dockerfile
│   └── pom.xml
├── data_simulator/                 # Energy data simulator
│   ├── src/main/java/
│   └── config.properties
├── frontend/                       # React application
│   ├── src/
│   ├── public/
│   ├── nginx.conf
│   ├── Dockerfile
│   ├── package.json
│   └── vite.config.js
├── docker-compose.yml              # Docker orchestration
├── .env                            # Environment variables
├── .gitignore
├── README.md                       # Original documentation
├── README2.md                      # Assignment 2 documentation
└── README3.md                      # This comprehensive guide
```

---

## Key Features Summary

- **Real-time energy monitoring** with hourly consumption aggregation
- **WebSocket-based live notifications** for instant updates
- **AI-powered customer support** using Google Gemini API
- **Microservices architecture** with clear separation of concerns
- **Load balancing** across 3 monitoring service replicas
- **Secure JWT authentication** with role-based access control
- **Event-driven architecture** using RabbitMQ for asynchronous communication
- **Fully containerized deployment** with Docker Compose
- **Persistent data storage** with PostgreSQL databases
- **API Gateway** with Traefik for unified routing
- **Responsive modern web interface** with interactive charts
- **Horizontal scalability** for high-throughput scenarios
- **Service discovery** and health monitoring
- **Message queue management** with RabbitMQ UI

---

## Performance Considerations

### Scalability
- Monitoring Service runs 3 replicas for load distribution
- Can easily scale to more replicas by adding to `docker-compose.yml`
- RabbitMQ queues handle message buffering during traffic spikes

### Database Optimization
- Indexes on frequently queried fields (`device_id`, `timestamp`)
- Hourly aggregation reduces data volume
- Separate databases prevent cross-service bottlenecks

### Caching Strategy
- JWT tokens cached in frontend (24-hour expiration)
- Consider Redis for session management in production
- Database connection pooling configured in Spring Boot

---

## Security Considerations

### Authentication
- Passwords hashed with BCrypt (strength 10)
- JWT tokens with HMAC SHA-256 signing
- Token expiration enforced (24 hours)

### Authorization
- Role-based access control at service level
- Internal endpoints isolated to Docker network
- CORS configured for frontend origin

### Data Protection
- Environment variables for sensitive data
- API keys not committed to version control
- Database credentials isolated per service

### Network Security
- Services communicate within `sd_net` Docker network
- Only frontend and Traefik exposed to host
- RabbitMQ management UI exposed for development (should be restricted in production)

---

## Future Enhancements

### Potential Improvements
- **OAuth2 Integration:** Social login (Google, Facebook)
- **Redis Caching:** Improve response times for frequently accessed data
- **Prometheus & Grafana:** Advanced monitoring and metrics
- **Kubernetes Deployment:** Production-grade orchestration
- **Email Notifications:** Alert users via email for critical events
- **Mobile Application:** Native iOS/Android apps
- **Advanced Analytics:** Machine learning for consumption prediction
- **Multi-tenancy:** Support for multiple organizations
- **API Rate Limiting:** Prevent abuse and ensure fair usage
- **Automated Testing:** Integration and end-to-end tests

---

## Testing

### Manual Testing

**Backend Health Checks:**
```bash
# Auth Service
curl http://localhost:8081/actuator/health

# User Service
curl http://localhost:8082/actuator/health

# Device Service
curl http://localhost:8083/actuator/health

# Chat Service
curl http://localhost:8088/actuator/health
```

**AI Chat Test:**
```bash
curl -X POST http://localhost:8088/chat/ask \
  -H "Content-Type: application/json" \
  -d '{"userId":"test-user","question":"What is energy management?"}'
```

**WebSocket Connection Test:**
- Open browser console on frontend
- Connect to WebSocket endpoint
- Verify connection established
- Test message reception

### RabbitMQ Testing
1. Access management UI: http://localhost:45672
2. Login with `guest` / `guest`
3. Check queues: Should see `ingestion-queue-1`, `ingestion-queue-2`, `ingestion-queue-3`
4. Verify messages being consumed

---

## Contributing

This is an academic project for the Distributed Systems course.

**Development Guidelines:**
- Follow Java code conventions
- Use meaningful commit messages
- Document new features in README
- Test changes before committing
- Keep microservices independent

---

## Author

**Carmen Pintilei**

Technical University of Cluj-Napoca  
Faculty of Automation and Computer Science  
Course: Distributed Systems  
Academic Year: 2025–2026  
Year IV, Semester I

---

## License

This project is developed for educational purposes as part of the Distributed Systems course curriculum.

---

## Acknowledgments

- Course instructors and teaching assistants
- Spring Boot and Spring Framework communities
- Docker and Traefik documentation
- Google Gemini API team
- RabbitMQ community

---

**Last Updated:** January 22, 2026
Carmen Pintilei
Facultatea de Automatică și Calculatoare
Proiect: Sisteme Distribuite — 2025
