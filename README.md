# 📊 Loan Conversion Drop Analyzer

This project is a **Minimum Viable Product (MVP)** designed for financial institutions (like Sofinco) that need real-time visibility into the health of their digital credit onboarding process.

The goal is to detect exactly at which step (KYC, Scoring, Signature) users abandon the application, allowing the product team to make data-driven decisions to optimize conversion.

---

## 🛠 Tech Stack

This monorepo uses the latest in modern development to ensure scalability and maintainability:

### Backend (`/backend` folder)
- **Java 21**: Utilizing Records and concurrency improvements.
- **Spring Boot 3.5.x**: The industry standard for financial systems.
- **JPA + H2**: Fast in-memory storage for demonstration without external dependencies.
- **SpringDoc OpenAPI (Swagger)**: Interactive API documentation at `http://localhost:8081/swagger-ui.html`.
- **Spring Actuator**: Observability and system health (SRE compliance).

### Frontend (`/frontend` folder)
- **Angular 20**: Using **Signals** for reactive and efficient state management.
- **TailwindCSS**: Modern UI with a premium Light Mode design (previously Dark Mode).
- **Chart.js**: Dynamic visualization of the sales funnel.
- **HttpClient + Proxy**: Decoupled and secure communication with the backend.

### Infrastructure
- **Docker & Docker Compose**: Single-command deployment for any environment.

---

## 🏗 Hexagonal Architecture (Ports & Adapters) and DDD

The backend does not use a traditional N-Tier architecture, but a strict **Hexagonal Architecture**. This ensures that the core business logic is completely isolated from frameworks, databases, or web interfaces.

The package structure (`com.financiera.mvp`) reflects this philosophy:

1.  **`domain.model`**: Immutable entities (`OnboardingEvent`) representing pure business logic. Zero dependencies on JPA or Web.
2.  **`application.port.in`**: Use cases (*Inbound Ports*) that define what the system can do (e.g., `RegisterEventUseCase`).
3.  **`application.port.out`**: Interfaces (*Outbound Ports*) that the business logic requires to function (e.g., `SaveEventPort`, `LoadFunnelDataPort`).
4.  **`application.service`**: The core of the logic. Implements use cases by consuming outbound ports. **No knowledge of Spring Boot or JPA**.
5.  **`infrastructure.adapter.in.web`**: REST controllers that expose the API to the frontend and delegate to Inbound Ports.
6.  **`infrastructure.adapter.out.persistence`**: Spring Data repositories and JPA entities. This is where the pure Domain is mapped to the database model.

---

## 🚀 How to Run

### Option A: Docker (Recommended)
```bash
docker-compose up --build
```
- Frontend: `http://localhost:8080`
- Backend: `http://localhost:8081`

### Option B: Manual Execution
1. **Backend**: `cd backend && ./mvnw spring-boot:run`
2. **Frontend**: `cd frontend && npm install && npm start`

