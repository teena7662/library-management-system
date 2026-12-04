# Library Management System

**Live demo:** https://library-management-system-jxpv.onrender.com/swagger-ui.html (the free server sleeps when idle, so the first load can take about a minute)

A RESTful backend for managing a library: books, members, issuing and returning, overdue tracking and automatic fines.
Built with **Java 17, Spring Boot 3, Spring Data JPA (Hibernate), MySQL** and documented with **Swagger / OpenAPI**.

## Screenshots

### Swagger UI
![Swagger UI](screenshots/swagger.png)

### Dashboard API
![Dashboard](screenshots/dashboard.png)

### Database (H2 console)
![Database](screenshots/database.png)

## Features
- CRUD for books and members, with search (title/author), genre filter and pagination
- Issue and return books; available copies update automatically
- Business rules: 14-day loan period, ₹5/day fine after the due date, max 3 books per member, no duplicate issue of the same book
- Overdue list, per-member loan history and a dashboard summary endpoint
- Bean validation with clean JSON error responses (400 / 404 / 409) through a global exception handler
- Demo data loaded on first start; unit tests for the loan rules (JUnit 5 + Mockito)

## Tech stack
Java 17 · Spring Boot 3.3 · Spring Web · Spring Data JPA · Bean Validation · MySQL 8 (H2 profile for zero setup) · springdoc-openapi · Lombok · Maven · Docker

## Architecture
```
controller  ->  service  ->  repository  ->  MySQL
   (REST)      (business     (Spring Data
               rules)         JPA)
entity: Book, Member, Loan        dto: request/response records
exception: global error handling  config: DataSeeder
```

## Database schema
| Table   | Key columns |
|---------|-------------|
| books   | id, title, author, isbn (unique), genre, total_copies, available_copies |
| members | id, name, email (unique), phone, joined_on |
| loans   | id, book_id (FK), member_id (FK), issue_date, due_date, return_date, fine_amount, status |

Tables are created automatically by Hibernate on first run.

## Run it

**With MySQL (Docker):**
```bash
docker compose up -d
mvn spring-boot:run
```

**With your own MySQL:** set `DB_URL`, `DB_USER`, `DB_PASSWORD` (defaults: `localhost:3306/library_db`, `root` / `root`), then run `mvn spring-boot:run`.

**No database needed (in-memory H2):**
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

Then open **http://localhost:8080/swagger-ui.html** to try every endpoint.

## API
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/books?q=&genre=&page=0&size=10` | Search and list books |
| GET / POST | `/api/books`, `/api/books/{id}` | Get / add a book |
| PUT / DELETE | `/api/books/{id}` | Update / delete a book |
| GET / POST | `/api/members` | List / add members |
| GET / PUT / DELETE | `/api/members/{id}` | Get / update / remove a member |
| GET | `/api/members/{id}/loans` | Loan history of a member |
| POST | `/api/loans/issue` | Issue a book `{ "bookId": 1, "memberId": 2 }` |
| POST | `/api/loans/{id}/return` | Return a book and calculate the fine |
| GET | `/api/loans?status=ISSUED` | List loans (ISSUED / RETURNED) |
| GET | `/api/loans/overdue` | Overdue loans with running fine |
| GET | `/api/dashboard` | Totals, active/overdue loans, fines collected |

## Tests
```bash
mvn test
```

## Possible improvements
JWT authentication with librarian/member roles, email reminders for due dates, a reservation queue for unavailable books, a React front end.