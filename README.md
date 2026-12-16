# ⚙️ PurificApp API — REST Backend in Kotlin + Ktor

REST API that powers the [PurificApp Android app](https://github.com/Fernando-447/PurificApp): a water delivery platform with three user roles (**customer**, **provider** and **delivery driver**). It handles accounts, product catalogs, delivery addresses, the full order lifecycle and sales statistics, backed by MySQL.

![Kotlin](https://img.shields.io/badge/Kotlin-JVM-7F52FF?logo=kotlin&logoColor=white)
![Ktor](https://img.shields.io/badge/Ktor-Server-087CFA?logo=ktor&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8-4479A1?logo=mysql&logoColor=white)

---

## ✨ Highlights

- **41 REST endpoints** grouped by domain: auth, products, orders, addresses, water companies, drivers and statistics
- **Full order lifecycle:** *Pending → In progress → Delivered / Cancelled*, with driver assignment
- **Order audit trail:** every status change is recorded in a `pedido_historial` table (previous state, new state, notes)
- **Transactional writes:** each request runs in a transaction with automatic **commit / rollback** — an order, its items and its history entry are saved together or not at all
- **Connection pooling** with HikariCP and **prepared statements** in every query (SQL-injection safe)
- **Sales analytics with SQL aggregations:** total sales, orders by status, unique customers, best-selling products and driver performance
- **Consistent JSON responses** (`ApiResponse<T>`) and centralized error handling (StatusPages)
- CORS, request logging and default headers configured as Ktor plugins

## 🛠️ Tech stack

| Area | Technology |
|---|---|
| Language | Kotlin (JVM) |
| Framework | Ktor Server (Netty) |
| Database | MySQL 8 via JDBC + HikariCP connection pool |
| Serialization | kotlinx.serialization (JSON) |
| Plugins | ContentNegotiation, CORS, CallLogging, DefaultHeaders, StatusPages |
| Build | Gradle (Kotlin DSL) |

## 📂 Project structure

```
src/main/kotlin/
├── Application.kt        # Server setup and Ktor plugins
├── config/               # DatabaseFactory: HikariCP pool + transactional dbQuery helper
├── models/               # Data classes and request/response models
├── routes/               # HTTP endpoints, one file per domain
└── services/             # Business logic and SQL queries
```

Layered design: **routes** only handle HTTP (parse request, return response) and delegate to **services**, which contain the business rules and database access.

## 🔌 Endpoints

All routes are under `/api`.

| Domain | Main endpoints |
|---|---|
| Auth & users | `POST /auth/login` · `POST /auth/register` · `GET/PUT /auth/usuario/{id}` · `PATCH /auth/usuario/{id}/password` |
| Products | `GET /productos/purificadora/{id}` · `POST /productos` · `PUT/DELETE /productos/{id}` · `PATCH /productos/{id}/estado` |
| Orders | `POST /pedidos` · `GET /pedidos/cliente/{id}` · `GET /pedidos/purificadora/{id}/pendientes` · `GET /pedidos/repartidor/{id}` · `PATCH /pedidos/{id}/asignar-repartidor` · `PATCH /pedidos/{id}/entregar` · `PATCH /pedidos/{id}/cancelar` |
| Addresses | `GET /direcciones/usuario/{id}` · `POST /direcciones` · `PUT/DELETE /direcciones/{id}` · `PATCH /direcciones/{id}/principal` |
| Water companies | `GET /purificadoras` · `GET /purificadoras/{id}` · `GET /purificadoras/proveedor/{id}` |
| Drivers | `GET /repartidores/purificadora/{id}` · `GET /repartidores/purificadora/{id}/disponibles` · `PUT/DELETE /repartidores/{id}` |
| Statistics | `GET /estadisticas/purificadora/{id}` · `GET /estadisticas/repartidores/{purificadoraId}` |

## 🚀 Getting started

**Requirements:** JDK 11+, MySQL 8.

1. Clone the repository:
   ```bash
   git clone https://github.com/Fernando-447/PurificApp-API.git
   cd PurificApp-API
   ```
2. Create the database by importing the schema:
   ```bash
   mysql -u root -p < database/schema.sql
   ```
3. Configure the connection with environment variables (defaults shown):
   ```bash
   DB_URL=jdbc:mysql://localhost:3306/purificapp_db?useSSL=false&serverTimezone=UTC
   DB_USER=root
   DB_PASSWORD=your_password
   ```
4. Run the server:
   ```bash
   ./gradlew run
   ```
   The API starts at `http://localhost:8080/api`.
5. *(Optional)* Expose it to a physical device with `ngrok http 8080`.

## 🗺️ Roadmap

- Hash passwords with bcrypt
- Token-based authentication (JWT) and per-role authorization on protected routes
- Restrict CORS to known origins for production
- Automated endpoint tests

## 👨‍💻 Author

**Fernando Vega Negrete** — sole developer (API design, database and business logic).
Developed for the Mobile App Development course at Universidad Tecnológica del Norte de Guanajuato (UTNG).

[GitHub](https://github.com/Fernando-447) · [LinkedIn](https://www.linkedin.com/in/fernando-vega-negrete)

## 📄 License

© 2025 Fernando Vega Negrete. All rights reserved. The source code is published for portfolio purposes only; see [LICENSE](LICENSE).
