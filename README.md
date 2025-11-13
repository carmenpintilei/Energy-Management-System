⚡ Sistem de Management al Energiei — Proiect cu Microservicii
📘 Descriere generală

Acest proiect reprezintă o aplicație distribuită construită pe arhitectură microservicii, destinată gestionării dispozitivelor de consum energetic.
Sistemul permite utilizatorilor să își gestioneze propriile dispozitive, iar administratorilor să gestioneze utilizatorii și dispozitivele din sistem.

Proiect realizat în cadrul cursului „Sisteme Distribuite” — Anul IV, Semestrul I.

🏗️ Arhitectura sistemului

Aplicația este organizată pe 4 componente majore:

Componentă	Tip	Tehnologie	Port	Descriere
Frontend	UI	React (Vite) + Nginx	5173 / 80	Interfață web pentru utilizatori și administratori
Reverse Proxy	Gateway	Traefik	80, 8090	Rutare cereri către microservicii
Auth Service	Microserviciu backend	Spring Boot	8081	Autentificare, JWT, gestionare roluri
User Service	Microserviciu backend	Spring Boot	8082	Administrare utilizatori
Device Service	Microserviciu backend	Spring Boot	8083	Administrare dispozitive
Baze de date	Persistență	PostgreSQL	5433–5435	Câte o bază de date pentru fiecare serviciu
⚙️ Stack Tehnologic
🖥️ Frontend

React 18 + Vite

Axios pentru cereri HTTP

Nginx (pentru livrarea build-ului)

Design modern în tonuri de roz pastel

⚙️ Backend

Java 17

Spring Boot 3.x

Spring Security + JWT

JPA / Hibernate

PostgreSQL 16

Maven

🐳 DevOps

Docker & Docker Compose

Traefik (reverse proxy + load balancer)

Multi-stage builds

Rețea Docker unificată sd_net

🚀 Instalare și rulare
1️⃣ Clonare proiect
git clone <repository-url>
cd sd_project

2️⃣ Pornirea aplicației
docker compose up --build


Această comandă:

construiește și pornește cele 3 microservicii Spring Boot

pornește 3 baze de date PostgreSQL

pornește frontendul React (servit cu Nginx)

configurează automat rutarea Traefik

3️⃣ Verificarea containerelor
docker ps


Containere active:

frontend
reverse-proxy
auth_service
user_service
device_service
db-auth
db-user
db-device

🌍 Acces aplicație
Componentă	URL
Frontend	http://localhost:5173

Traefik Dashboard	http://localhost:8090

Auth Service	http://localhost/auth/api/auth

User Service	http://localhost/user/api/users

Device Service	http://localhost/device/api/devices
🔑 Autentificare și Roluri

Primul utilizator înregistrat devine automat ADMIN.

Utilizatorii ulteriori sunt de tip USER.

Funcționalități
Rol	Permisiuni
ADMIN	CRUD utilizatori, CRUD dispozitive, asignare dispozitive
USER	Vizualizează doar propriile dispozitive
📦 API-uri disponibile
🔹 Auth Service (/auth/api/auth)

POST /register → înregistrare utilizator nou

POST /login → autentificare și generare token JWT

GET /validate?token= → validare token

GET /is-admin?token= → verificare rol utilizator

🔹 User Service (/user/api/users)

GET /getAllUsers → listă utilizatori (ADMIN only)

PUT /updateUser/{id} → actualizare utilizator

DELETE /deleteUser/{id} → ștergere utilizator

🔹 Device Service (/device/api/devices)

GET /getAllDevices → listă dispozitive (ADMIN only)

POST /createDevice → adăugare dispozitiv nou

PUT /updateDevice/{id} → modificare dispozitiv

DELETE /deleteDevice/{id} → ștergere dispozitiv

🔄 Reverse Proxy — Traefik

Traefik este responsabil pentru rutarea cererilor HTTP între frontend și microservicii.

Rute definite:
Prefix URL	Microserviciu	Port intern
/auth/*	Auth Service	8081
/user/*	User Service	8082
/device/*	Device Service	8083

Middleware-ul StripPrefix elimină prefixul înainte de trimiterea cererii către backend, ex:

http://localhost/auth/api/auth/login
→ AuthService (primește) /api/auth/login


Dashboard-ul Traefik este disponibil la:
🔗 http://localhost:8090

💾 Structura bazelor de date
Bază de date	Tabel principal	Coloane principale
ds_auth	users	id, username, password, role
ds_user	users	id, username, age, address, role
ds_device	devices	id, description, max_consumption, user_id
🧱 Comunicare între microservicii (internal calls)

În proiect, microserviciile comunică direct între ele prin endpoint-uri interne (ex: /internal/...), fără autentificare JWT.

Exemplu:

UserService trimite un request către AuthService pentru a șterge un utilizator:

restTemplate.exchange(
"http://reverse-proxy/auth/api/auth/internal/" + id,
HttpMethod.DELETE,
null,
Void.class
);


Aceste endpoint-uri sunt protejate și accesibile doar în rețeaua internă Docker, nu din exterior.

🛠️ Comenzi utile
Comandă	Descriere
docker compose up --build	Pornește tot proiectul
docker compose down	Oprește containerele
docker compose down -v	Oprește + șterge volume (resetează bazele de date)
docker compose logs <service>	Afișează logurile unui container
🧩 Probleme posibile
❌ Invalid or corrupt jarfile /app/app.jar

➡️ Apare dacă jar-ul nu a fost construit corect.
Rezolvare:

mvn clean package -DskipTests
docker compose up --build

❌ Port 80 already allocated

➡️ Alt proces (ex: IIS, Apache, Skype) folosește portul 80.
Rezolvare: modifică portul Traefik (ex: 8085:80).

🎨 Interfața aplicației

Interfață prietenoasă, modernă, în tonuri roz pastel

Butoane rotunjite și layout responsive

Pagini:

Login

Register

Device management (USER)

Admin panel (ADMIN): gestionare utilizatori și dispozitive

👩‍💻 Autor

Carmen Pintilei
📘 Facultatea de Automatică și Calculatoare
Curs: Sisteme Distribuite — Anul IV, Semestrul I