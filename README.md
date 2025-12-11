Enterprise Todo – README

Detta är ett enkelt ”enterprise-system” byggt i Spring Boot.
Det innehåller inloggning med JWT, roller, Todo-lista, RabbitMQ-events och en extra mikrotjänst (Microservice B).
Allt kan köras med Docker, inklusive PostgreSQL och RabbitMQ.

Systemet består av två delar:

enterprise_projektarbete (huvudsystemet)

microserviceB (lyssnar på RabbitMQ-meddelanden)

------------------------------------------------------------------------------------------------------------------------

Funktioner
Autentisering

Registrera konto

Logga in (ger en JWT-token)

Logga ut (frontend rensar token)

Lösenord sparas med BCrypt

JWT skickas med Authorization: Bearer <token>

------------------------------------------------------------------------------------------------------------------------

Användarhantering

Vanliga användare kan:

Se sin egen profil

Uppdatera e-post

Byta lösenord

Admin kan:

Se alla användare

Ta bort användare

Aktivera användare

Ge och ta bort admin-roll

Se allas todos

------------------------------------------------------------------------------------------------------------------------

Todo-hantering

Skapa nya todos

Lista sina todos

Markera som klar / inte klar

Ta bort todo

Endast ägaren eller admin får ändra/ta bort

------------------------------------------------------------------------------------------------------------------------

Säkerhet

JWT-baserad säkerhet (stateless)

Roller: ROLE_USER och ROLE_ADMIN

@PreAuthorize på känsliga endpoints

XSS-skydd via Content Security Policy

Global hantering av felmeddelanden

------------------------------------------------------------------------------------------------------------------------

Event-system (RabbitMQ)

När en ny användare registreras skapas ett event.
Eventet skickas till kön user.registered.

------------------------------------------------------------------------------------------------------------------------

Microservice B lyssnar på denna kö och gör något enkelt med datan, t.ex. loggar:

User registered: id=..., username=..., email=...


I ett riktigt system skulle detta kunna vara t.ex. ett välkomstmail.

------------------------------------------------------------------------------------------------------------------------

Docker-miljö

Projektet kan köras med Docker Compose.
Startar då fyra tjänster:

PostgreSQL

RabbitMQ (med web UI)

Huvudsystemet

Microservice B

RabbitMQ UI nås på:
http://localhost:15672

(user: guest / guest)

Backend nås på:
http://localhost:8080

------------------------------------------------------------------------------------------------------------------------

Köra projektet
1. Bygg och starta allt:




3. 
   docker-compose up --build

2. Öppna frontend:

Gå till:

http://localhost:8080/index.html

Struktur (kort översikt)
enterprise_projektarbete/
├─ src/main/java/...      → Backend (API + säkerhet + RabbitMQ)
├─ src/main/resources/    → Application.properties
├─ Dockerfile
└─ docker-compose.yml

microserviceB/
├─ src/main/...           → Lyssnar på user.registered-event
└─ Dockerfile