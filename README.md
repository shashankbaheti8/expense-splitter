# Expense Splitter

A web app for sharing costs in a group: record who paid, split each expense fairly, see who owes whom, and settle up.

## Features

- Register, log in and edit your profile
- Create groups, add or remove members, and archive groups
- Add, view, edit and delete expenses
- Split an expense equally, by exact amounts, by percentages or by shares, without losing a paisa to rounding
- See each member's balance and your total across all groups
- Get suggested payments that settle a group with fewer transfers
- Record full or partial payments between members
- Search expenses by description and filter them by date and member, ten per page

## Tech stack

| Area | Tools |
|---|---|
| Backend | Java 21, Spring Boot, Spring Data JPA, Hibernate, Bean Validation, Lombok |
| Security | Spring Security, JWT, BCrypt |
| Database | PostgreSQL 17, Flyway |
| Frontend | React, Vite |
| Testing | JUnit 5, Mockito, Testcontainers |
| Tools | Maven, Docker, Docker Compose |

## Run everything with Docker

You need only [Docker Desktop](https://www.docker.com/products/docker-desktop/), or Docker Engine with Compose.

```bash
git clone https://github.com/shashankbaheti8/expense-splitter.git
cd expense-splitter
docker compose up --build
```

The first run takes a few minutes because it downloads the images and libraries. Then open <http://localhost:3000> and create an account. To try out a group, register a second user as well.

| Part | Address |
|---|---|
| App | <http://localhost:3000> |
| API | <http://localhost:8080/api> |
| Database | `localhost:5433` |

Press `Ctrl+C` to stop. Your data is kept for the next run. To delete the containers **and all the data**:

```bash
docker compose down -v
```

If a port is already in use, stop the program using it or change the first number of that port in `compose.yaml`.

## Run it for development

You need Java 21, Node.js 22 and Docker.

1. Start only the database:

   ```bash
   docker compose up -d postgres
   ```

2. Run `ExpenseSplitterApplication` from your IDE, or use the Maven wrapper:

   ```bash
   # Windows
   .\mvnw.cmd spring-boot:run

   # macOS and Linux
   sh mvnw spring-boot:run
   ```

3. In another terminal, start the frontend:

   ```bash
   cd frontend
   npm install
   npm run dev
   ```

4. Open <http://localhost:5173>.

Stop the Docker backend first if it is running, because both use port 8080.

## Run the tests

Docker must be running, because the database tests start their own temporary PostgreSQL container. They never touch your data.

```bash
# Windows
.\mvnw.cmd test

# macOS and Linux
sh mvnw test
```

## Settings

The defaults are for local use only. Set your own values if you host the app anywhere.

| Variable | Purpose |
|---|---|
| `JWT_SECRET` | Key that signs login tokens, at least 32 characters |
| `DB_PASSWORD` | Database password used by the backend. When using Docker Compose, change it in `compose.yaml` for both the database and the backend |

## API

Every endpoint except register, login and health needs the header `Authorization: Bearer <token>`.

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/auth/register` | Create an account |
| POST | `/api/auth/login` | Get a token, valid for one hour |
| GET | `/api/health` | Check that the API is running |
| GET, PUT | `/api/users/me` | View or edit your profile |
| GET | `/api/users/me/balance` | Your balance in each active group and in total |
| GET, POST | `/api/groups` | List your active groups or create one |
| GET, PUT | `/api/groups/{groupId}` | View or rename a group |
| POST | `/api/groups/{groupId}/archive` | Archive a group |
| POST | `/api/groups/{groupId}/members` | Add a member by email |
| DELETE | `/api/groups/{groupId}/members/{userId}` | Remove a member or leave |
| GET, POST | `/api/groups/{groupId}/expenses` | Search expenses or add one |
| GET, PUT, DELETE | `/api/groups/{groupId}/expenses/{expenseId}` | View, edit or delete an expense |
| GET | `/api/groups/{groupId}/balances` | Balance of every member |
| GET | `/api/groups/{groupId}/balances/suggested-payments` | Payments that would settle the group |
| GET, POST | `/api/groups/{groupId}/settlements` | List or record payments |
| DELETE | `/api/groups/{groupId}/settlements/{settlementId}` | Delete a payment |

Expense search accepts `search`, `from`, `to`, `memberId` and `page` (starting at 0), for example:

```text
/api/groups/1/expenses?search=dinner&from=2026-12-01&to=2026-12-31&memberId=2&page=0
```

## How it works

```text
React → Controller → Service → Repository → PostgreSQL
```

- **Money:** amounts use `BigDecimal` and `NUMERIC(12,2)`. Splits are calculated in whole paise, and any paise left over are given out one by one, so the shares always add up to the total.
- **Split types:** each one is its own class behind a common interface (the Strategy pattern).
- **Balances:** they are calculated from expenses and payments, never stored, so they can't go out of date.
- **Suggested payments:** the person who owes most pays the person owed most, until everyone is settled. A group of *n* people needs at most *n − 1* payments.
- **Repeated payments:** every payment carries a unique request ID, so sending the same one twice saves it only once.
- **Editing at the same time:** each expense has a version number. If someone else saved a change first, your edit is refused instead of overwriting theirs.
- **Database changes:** Flyway runs the numbered SQL files in `src/main/resources/db/migration`.
