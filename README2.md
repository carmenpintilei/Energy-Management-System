# ⚡ Sistem de Monitorizare a Consumului Energetic — Arhitectură cu Microservicii
**Proiect realizat în cadrul cursului „Sisteme Distribuite”, Anul IV, Semestrul I**

Acest proiect reprezintă o aplicație distribuită pentru monitorizarea consumului energetic.  
Sistemul permite utilizatorilor să vizualizeze consumul orar al dispozitivelor personale, iar administratorilor să gestioneze utilizatorii și dispozitivele din platformă.

---

# 🏗️ Arhitectura Sistemului

Platforma urmează un model cu microservicii complet containerizate.  
Componentele comunică între ele prin HTTP și RabbitMQ.

## 🔹 Componente principale

| Componentă | Tip | Tehnologie | Port | Rol |
|-----------|------|------------|-------|------|
| Frontend | UI | React + Vite + Nginx | 5173 / 80 | Interfață pentru user și admin |
| Reverse Proxy | Gateway | Traefik | 80, 8090 | Rutare cereri către microservicii |
| Auth Service | Backend | Spring Boot | 8081 | Login, JWT, roluri |
| User Service | Backend | Spring Boot | 8082 | CRUD utilizatori |
| Device Service | Backend | Spring Boot | 8083 | CRUD dispozitive & asignare |
| Monitoring Service | Backend | Spring Boot | 8084 | Procesare date consum |
| Data Simulator | Standalone | Java | Local | Trimite date în RabbitMQ periodic |
| RabbitMQ Broker | Mesagerie | RabbitMQ | 5672 / 15672 | Transfer evenimente |
| Baze de date | Persistență | PostgreSQL | 5433–5436 | DB separate pentru fiecare serviciu |

---

# 🗂️ Diagrama de Deployment

Diagrama arhitecturii se află în fișierul:  
**`docs/deployment-diagram.png`**

---

# ⚙️ Stack Tehnologic

## 🖥️ Frontend
- React 18, Vite
- Axios
- Chart.js pentru grafice
- Nginx pentru deploy

## 🧠 Backend
- Java 17 / 21
- Spring Boot 3.x
- Spring Security + JWT
- JPA / Hibernate
- PostgreSQL
- Maven

## 📨 Mesagerie
- RabbitMQ (publish / consume)
- Data Simulator → RabbitMQ → Monitoring Service

## 🐳 DevOps
- Docker & Docker Compose
- Traefik (reverse proxy)
- Volume Docker persistente
- Rețea Docker: `sd_net`

---

# 🚀 Instalare și Rulare

2️⃣ Start aplicație
bash
Copy code
docker compose up --build
Această comandă:

construiește microserviciile

pornește RabbitMQ

pornește bazele de date

pornește frontendul React

configurează automat rutele Traefik

🌍 Acces Aplicație
Componentă	URL
Frontend	http://localhost:5173
Traefik Dashboard	http://localhost:8090
RabbitMQ UI	http://localhost:15672
Auth API	http://localhost/auth/api/auth
User API	http://localhost/user/api/users
Device API	http://localhost/device/api/devices
Monitoring API	http://localhost/monitor/api/monitoring

🔑 Autentificare și Roluri
Primul utilizator creat devine ADMIN

Utilizatorii ulteriori sunt USER

Permisiuni
Rol	Permisiuni
ADMIN	CRUD useri, CRUD device-uri, asignare la useri
USER	Vizualizarea device-urilor proprii + grafice consum

📦 API-uri Microservicii
🔹 Auth Service (/auth/api/auth)
POST /register

POST /login

GET /validate

GET /is-admin

🔹 User Service (/user/api/users)
GET /getAllUsers

PUT /updateUser/{id}

DELETE /deleteUser/{id}

🔹 Device Service (/device/api/devices)
GET /getAllDevices

POST /createDevice

PUT /updateDevice/{id}

PUT /{id}/assign/{userId}

PUT /{id}/unassign/{userId}

🔹 Monitoring Service (/monitor/api/monitoring)
GET /{deviceId}?date=YYYY-MM-DD
Returnează consumul orar pentru o zi selectată.

📡 Fluxul de Date în Monitoring
Data Simulator trimite la fiecare X secunde:

json
Copy code
{ "sensorId": "...", "timestamp": "...", "measurement": 7.22 }
RabbitMQ transmite mesajul.

Monitoring Service:

citește mesajele

agregă valorile în consum orar

scrie în baza hourly_consumption

Frontend → Monitoring API → afișează graficul cu Chart.js

🧱 Structura Bazelor de Date
DB	Tabel	Coloane
ds_auth	users	id, username, password, role
ds_user	users	id, username, age, address
ds_device	devices	id, name, maxConsumption
ds_monitoring	hourly_consumption	id, deviceId, timestamp, energyConsumption

🛠️ Comenzi Utile
Command	Rol
docker compose up --build	pornește tot proiectul
docker compose down	oprește containerele
docker compose down -v	oprește + șterge volume
docker ps	listă containere
docker logs <service>	logurile unui container

🧩 Probleme posibile
❌ Invalid or corrupt jarfile
Re-build:

bash
Copy code
mvn clean package -DskipTests
docker compose up --build
❌ Port 80 already allocated
Modifică portul Traefik:

yaml
Copy code
- "8085:80"
🎨 Interfață Frontend
Include:

Login

Register

Pagina dispozitivelor (USER)

Pagina admin: utilizatori + dispozitive

Grafice consum orar pentru fiecare device

Design responsive pastel

👩‍💻 Autor
Carmen Pintilei
Facultatea de Automatică și Calculatoare
Proiect: Sisteme Distribuite — 2025