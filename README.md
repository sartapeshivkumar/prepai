<<<<<<< HEAD
# PrepAI – AI-Powered Interview Preparation Platform

A complete, portfolio-ready full-stack SaaS platform built with **React 18 (Vite + Tailwind CSS + Recharts)**, **Java 17+ / Spring Boot 3 (Spring Security + JWT + JPA/Hibernate)**, and **PostgreSQL**.

PrepAI helps students, fresh graduates, and job seekers prepare for technical interviews, HR/behavioral rounds, coding assessments, resume screening, and spoken communication in one cohesive dashboard.

---

## Key Features

- **Landing Page**: Responsive SaaS showcase with hero, features, how-it-works, testimonials, pricing plans, FAQ accordion, footer, and light/dark mode toggle.
- **Authentication & RBAC**: Registration, login, logout, stateless JWT authentication (`STUDENT` & `ADMIN`), protected routes, and a working forgot/reset password flow.
- **Student Dashboard**: KPI summary cards, weekly score trend chart, recent interview history, recommended topics, and interactive upcoming goals.
- **AI Mock Interview**: Configure role (`Java Developer`, `React Developer`, `Python Developer`, `Full Stack Developer`, `Software Engineer`), experience, difficulty, interview type (`Technical`, `HR`, `Coding`, `Behavioral`), and question count. One-question-at-a-time workflow with AI score out of 10, strengths, weaknesses, ideal answer, improvement tips, and saved history.
- **Resume Analyzer**: Drag-and-drop PDF/TXT upload with pure-Java text extraction (plus text paste fallback), skill detection, missing skill gaps, project/experience feedback, illustrative compatibility score, recommended roles, and **Job Description keyword matching**.
- **AI Question Generator**: Generate and browse questions across 14 core technologies (Core Java, OOP, Collections, Exception Handling, Multithreading, JDBC, SQL, Spring Boot, Hibernate, REST APIs, React.js, JavaScript, HTML & CSS, DSA) with sample answers and explanations.
- **Coding Practice**: Easy/Medium/Hard Java DSA problems across 7 categories with starter code, examples, constraints, hints, custom input, and **MOCK_SANDBOX** evaluation (arbitrary submitted code is **never** executed inside the Spring Boot server).
- **Communication Skills Coach**: Browser Web Speech API speech-to-text recording (with editable typing fallback), STAR component detection, filler-word tracking, speaking pace (WPM), grammar & vocabulary tips, and improved rewrites. Does not claim to detect emotions or personality from voice.
- **Performance Analytics**: Weekly/monthly trend charts, coding completion donut chart, technical skills bar chart, strong/weak topics, and personalized recommendations.
- **Personalized Learning Roadmap**: Generate 7, 14, 21, or 30-day plans tailored to your target role and resume skill gaps. Track topics as `PENDING`, `IN_PROGRESS`, or `COMPLETED`.
- **Admin Panel** (`ADMIN` only): Platform KPIs, charts, user management (role & active status), question bank CRUD, and coding problem CRUD.
- **Profile & Settings**: Update target role, experience, bio, skills, education, daily study goal, social links, and default light/dark theme.

---

## Project Structure

```text
prepai/
├── frontend/                  # React 18 + Vite + Tailwind CSS + Recharts
│   ├── src/
│   │   ├── assets/            # PrepAI SVG brand mark
│   │   ├── components/common/ # BrandLogo, ThemeToggle, UiElements, ProtectedRoute
│   │   ├── context/           # AuthContext, ThemeContext, ToastContext
│   │   ├── hooks/             # useSpeechRecognition
│   │   ├── layouts/           # DashboardLayout
│   │   ├── pages/             # Landing, Auth, Dashboard & all 9 modules
│   │   ├── services/          # Axios client + modular API services
│   │   ├── App.jsx
│   │   └── main.jsx
│   └── package.json
├── backend/                   # Java 17+ Spring Boot 3 REST API
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/prepai/
│       │   ├── config/        # AppProperties, DataSeeder
│       │   ├── controller/    # REST controllers for every module
│       │   ├── dto/           # Immutable Java record request/response DTOs
│       │   ├── entity/        # 12 normalized JPA entities + Role enum
│       │   ├── exception/     # GlobalExceptionHandler & custom exceptions
│       │   ├── repository/    # Spring Data JPA repositories
│       │   ├── security/      # JWT service, filter, SecurityConfig
│       │   ├── service/       # Business logic + AiProviderService
│       │   └── util/          # PdfTextExtractor, SkillExtractor
│       ├── main/resources/
│       │   ├── application.properties
│       │   ├── application-dev.properties
│       │   └── db/schema.sql  # Reference PostgreSQL DDL (12 tables)
│       └── test/java/com/prepai/
│           └── PrepAiApiIntegrationTests.java
├── docker-compose.yml         # Optional PostgreSQL 17 container
└── README.md
```

---

## Demo Accounts (Seeded Automatically)

| Role    | Email                | Password      |
| ------- | -------------------- | ------------- |
| Student | `student@prepai.dev` | `Student@123` |
| Admin   | `admin@prepai.dev`   | `Admin@123`   |

---

## Database Setup (PostgreSQL)

PrepAI connects to **PostgreSQL** by default via environment variables:

```env
DB_URL=jdbc:postgresql://localhost:5432/prepai
DB_USERNAME=postgres
DB_PASSWORD=postgres
```

### Option A — Local PostgreSQL
1. Create a database named `prepai`:
   ```sql
   CREATE DATABASE prepai;
   ```
2. Export `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` (see `backend/.env.example`).
3. Hibernate (`ddl-auto=update`) automatically creates/updates all 12 normalized tables (`users`, `user_profiles`, `resumes`, `job_roles`, `interview_sessions`, `interview_questions`, `candidate_answers`, `ai_feedback`, `coding_problems`, `coding_submissions`, `learning_roadmaps`, `learning_progress`). Reference DDL is also in `backend/src/main/resources/db/schema.sql`.

### Option B — Docker Compose
```bash
docker compose up -d postgres
```

### Option C — Zero-Setup Dev Profile (H2 in PostgreSQL Compatibility Mode)
If PostgreSQL isn't running locally yet, start the backend with the `dev` profile:
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

---

## Running the Application

### 1. Start the Backend (`http://localhost:8081`)
```bash
cd backend
# Default (PostgreSQL)
mvn spring-boot:run

# Or zero-setup dev profile (H2 PostgreSQL mode)
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

On Windows, if `mvn` is not on your global `PATH`, invoke your installed Maven wrapper or IntelliJ/VS Code Maven runner.

### 2. Start the Frontend (`http://localhost:5173`)
```bash
cd frontend
npm install
npm run dev
```

Vite proxies `/api/*` requests directly to `http://localhost:8081`.

---

## Environment Variables (AI & Security)

Copy `backend/.env.example` and configure environment variables on the backend server only — **never** expose secrets in frontend code:

| Variable | Description | Default |
| --- | --- | --- |
| `DB_URL` | PostgreSQL JDBC URL | `jdbc:postgresql://localhost:5432/prepai` |
| `DB_USERNAME` | Database username | `postgres` |
| `DB_PASSWORD` | Database password | `postgres` |
| `JWT_SECRET` | 256-bit HMAC signing secret | dev fallback (override in prod!) |
| `JWT_EXPIRATION_MS` | Token lifetime in ms | `86400000` (24h) |
| `AI_PROVIDER` | `mock` or `openai` (compatible REST API) | `mock` |
| `AI_API_KEY` | LLM API key (when empty, uses Mock AI) | *(empty)* |
| `AI_MODEL` | Model name | `gpt-4o-mini` |
| `AI_API_URL` | OpenAI-compatible chat completions URL | `https://api.openai.com/v1/chat/completions` |
| `CORS_ALLOWED_ORIGINS` | Allowed frontend origins | `http://localhost:5173,http://localhost:3000` |

---

## Running Tests

### Backend Integration Tests
```bash
cd backend
mvn test
```

### Frontend Production Build
```bash
cd frontend
npm run build
```

---

## Key REST API Endpoints

| Area | Method & Endpoint | Auth |
| --- | --- | --- |
| Health | `GET /api/health` | Public |
| Job Roles | `GET /api/job-roles` | Public |
| Auth | `POST /api/auth/register`, `POST /api/auth/login`, `POST /api/auth/forgot-password`, `POST /api/auth/reset-password` | Public |
| Profile | `GET /api/profile`, `PUT /api/profile` | JWT |
| Mock Interviews | `GET /api/interviews`, `POST /api/interviews`, `GET /api/interviews/{id}`, `POST /api/interviews/{id}/questions/{qId}/answer`, `DELETE /api/interviews/{id}` | JWT |
| Questions | `GET /api/questions/technologies`, `GET /api/questions`, `POST /api/questions/generate` | JWT |
| Resumes | `POST /api/resumes/analyze`, `POST /api/resumes/{id}/compare-jd`, `GET /api/resumes`, `DELETE /api/resumes/{id}` | JWT |
| Coding | `GET /api/coding/problems`, `GET /api/coding/problems/{id}`, `POST /api/coding/problems/{id}/run`, `POST /api/coding/problems/{id}/submit`, `GET /api/coding/submissions` | JWT |
| Communication | `GET /api/communication/prompts`, `POST /api/communication/evaluate` | JWT |
| Analytics | `GET /api/analytics` | JWT |
| Roadmap | `GET /api/roadmaps`, `POST /api/roadmaps/generate`, `PATCH /api/roadmaps/topics/{id}`, `DELETE /api/roadmaps/{id}` | JWT |
| Admin | `GET /api/admin/stats`, `GET /api/admin/users`, `PATCH /api/admin/users/{id}`, `POST/DELETE /api/admin/questions`, `POST/DELETE /api/admin/coding-problems` | `ADMIN` |

---

## Phase 2 Roadmap (Planned Enhancements)

- Apache Kafka event pipeline for asynchronous interview evaluation and resume processing.
- Containerized code execution integration (e.g., Judge0) replacing `MOCK_SANDBOX`.
- Email delivery (SMTP/SES) for password resets and weekly progress digests.
- Multi-language coding practice (Python, JavaScript, C++).
=======
# prepai
>>>>>>> 066402fd0c8ec13ddd0552a81fb06e211be50340
