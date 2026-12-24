# Smart-Biz Backend

REST API for a small business ERP: customers, products, inventory, suppliers, purchases, sales, invoices, payments, expenses, employees and reports, with role-based access and an AI assistant.

## Live demo

**App:** https://smart-biz-frontend-sandy.vercel.app

**Frontend repository:** https://github.com/Vimalakshi26/Smart-Biz-frontend

**API base URL:** https://smart-biz-backend-a2cg.onrender.com

| Username | Password | Role |
|---|---|---|
| vimala | 12345678 | Manager |
| ajay | 12345678 | Staff |

The free server sleeps when idle, so the first login can take a few minutes. This demo uses sample data only.

## Tech stack
Java 17, Spring Boot 4.1, Spring Data JPA, MySQL 8, Spring Security (JWT), Spring AI 2.0 with Google Gemini, OpenPDF, Swagger UI, Maven

## Features
- Stock updates automatically when purchases are received and sales are made or cancelled
- Invoices with PDF download, part payments and receivables ageing
- Sales, purchase, expense and profit and loss reports
- JWT login with Admin, Manager and Staff roles
- AI assistant that uses **tool calling** for live data and **RAG** for policy documents

## Setup
1. Install Java 17 and MySQL. The database `smart_biz` is created automatically.
2. Create a `.env` file next to `pom.xml`:

```properties
DB_PASSWORD=your-mysql-password
JWT_SECRET=a-random-string-of-at-least-32-characters
ADMIN_PASSWORD=password-for-the-first-admin
GEMINI_API_KEY=your-google-ai-studio-key
```

3. Run:

```bash
./mvnw spring-boot:run
```

On Windows use `.\mvnw.cmd spring-boot:run`. The API runs on `http://localhost:8080`, with Swagger UI at `/swagger-ui.html`.

On first start, a user named `admin` is created with `ADMIN_PASSWORD`. Get a token with `POST /api/auth/login`.

## Roles
| Area | Staff | Manager | Admin |
|---|---|---|---|
| Customers, sales, invoices, payments | Create and view | Full | Full |
| Products, categories, stock | View | Full | Full |
| Purchases, suppliers, expenses, employees, reports | No | Full | Full |
| User accounts | No | No | Full |

## AI assistant
`POST /api/chat` with `{ "message": "Which products are low in stock?" }`

- Tool calling reads live data. Profit, sales and receivables tools are registered only for Manager and Admin.
- RAG: the documents in `src/main/resources/docs` are embedded into an in-memory vector store at startup.

Questions and the data needed to answer them are sent to Google's API, so use sample data when testing.

## Limitations
- The assistant does not remember earlier messages.
- Users cannot yet be disabled or change their password from the app.