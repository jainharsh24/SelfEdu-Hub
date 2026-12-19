# SelfEdu – AI Powered Self Learning Planner

SelfEdu is a Spring Boot web application that helps learners turn unstructured self-study into a **clear weekly roadmap with measurable progress**.

Browse **47 curated Global Roadmaps** (3rd & 4th Year Computer Engineering syllabi) or generate personalized AI roadmaps, study week by week with YouTube links and AI explanations, attempt topic-wise MCQ tests, and track performance in one platform.

---

## Features

- **Global Roadmaps Library (`/global`)**
  - Browse **47 pre-seeded official SelfEdu roadmaps**:
    - **14 Third-Year subjects** (92 weeks, 349 individual topics, max 4 topics/week)
    - **33 Fourth-Year B.E. Computer Engineering courses** — Sem VII (17 courses) & Sem VIII (16 courses) split into **2,111 individual topics** across **604 focused weeks** (max 4 topics/week)
  - Search by subject, course code, topic, stream, or year
  - Filter by **Stream**, **Year** (`3rd Year`, `4th Year`), and **No. of Weeks** (`1–6`, `7–10`, `11–14`, `15+`)
  - Full read-only **Preview** of any Global roadmap before adding it
  - **Add to My Learning** creates an isolated personal copy (separate progress, links, explanations, and tests)
  - Global catalog is managed by SelfEdu (`GlobalRoadmapSeeder`); user-to-Global sharing is currently disabled
- **Public Guest Browsing**
  - Unauthenticated visitors can explore Home, Global, Roadmap Previews, Analytics, Tests, Generate Roadmap, and Profile previews
  - Protected actions (generating AI roadmaps, adding Global roadmaps, tracking progress, taking tests) redirect cleanly to `/login` without wasting API calls
- **AI Roadmap Generation (`/generate-roadmap`)**
  - Generate personalized roadmaps by **field, level, duration, and optional syllabus topics** using Groq
  - Preview generated plans and click **Start Learning** to save into **My Learning**
- **Weekly Learning & Progress (`/my-learning`, `/roadmaps/{id}`)**
  - Clean green tick marks for completed topics and completed weeks
  - Per-topic curated **YouTube learning links** (each split topic gets its own focused video query)
  - AI-assisted **weekly explanations** with higher token limits and automatic retry on empty responses
  - Context-aware **Roadmap Suggestions** sidebar
  - Export any roadmap to **PDF**
- **Tests & Analytics**
  - Topic-wise **MCQ test generation** and review
  - **Test logs** page (`/dashboard-2`) with attempts, scores, and status
  - **Analytics dashboard** (`/dashboard-main`) featuring the **Weeks completed per roadmap** bar chart and full hover tooltips across all bars
- **Day & Night Theme**
  - Full-viewport responsive layout with a low-glare soft **Day theme** (default) and dark blue **Night theme** toggle persisted in `localStorage`
- **Account & Security**
  - Spring Security authentication with BCrypt passwords, registration/login, and profile/settings management (`/profile`)

---

## Screenshots

### Home Page
![Home](ss/HomePage.png)

### Generate Roadmap
![Generate Roadmap](ss/RoadmapGeneration.png)

### My Learning Page
![My Learning](ss/MyLearning.png)

### Weekly Learning Plan
![Weekly Plan](ss/DetailView.png)

### Analysis Dashboard
![Analysis Dashboard](ss/AnalysisDashboard.png)

### Test Logs
![Test Logs](ss/TestLog.png)

---

## Tech Stack

- **Backend:** Java 25, Spring Boot 4.0.4, Spring Web, Spring Data JPA, Spring Security, WebFlux (`WebClient`)
- **Frontend:** Thymeleaf, HTML5, CSS3 (Day/Night themes), Vanilla JS, Chart.js
- **Database:** PostgreSQL (`roadmapdb`)
- **AI & External APIs:** Groq API (`openai/gpt-oss-20b`), YouTube Data API v3
- **PDF Export:** OpenPDF

---

## How It Works

1. Open `http://localhost:8080` to browse the **Home** page or jump straight into **Global** (`/global`).
2. Search and filter **Global Roadmaps** by stream, year (`3rd Year` / `4th Year`), or duration, preview the weekly syllabus, and click **Add to My Learning**.
3. Or open **Generate Roadmap** (`/generate-roadmap`), enter your field, level, duration, and optional syllabus topics, then click **Start Learning**.
4. Open your saved roadmap in **My Learning** (`/my-learning`).
5. Fetch per-topic **YouTube links**, generate **weekly explanations**, and mark topics complete as you study (green ticks appear for completed topics and weeks).
6. Attempt weekly **MCQ tests**, review past attempts on **Tests** (`/dashboard-2`), and track progress on **Analytics** (`/dashboard-main`).

---

## Navigation Routes

| Route | Description | Access |
| --- | --- | --- |
| `/` | Home landing page | Public |
| `/global` | Global Roadmaps library (search & filters) | Public |
| `/global/{id}` | Read-only Global roadmap syllabus preview | Public |
| `/dashboard` | Redirects to `/global` | Public |
| `/my-learning` | Saved personal roadmaps library | Public (guest prompt) / Auth |
| `/generate-roadmap` | AI roadmap builder | Public view / Auth to generate |
| `/roadmaps/{id}` | Personal roadmap detail, links, explanations, export | Auth |
| `/dashboard-2` | Test logs and scores | Public view / Auth |
| `/dashboard-main` | Analytics dashboard | Public view / Auth |
| `/profile` | Profile and settings | Public view / Auth |

---

## Installation Guide

### Prerequisites

- **Java 25**
- **PostgreSQL** (with a database named `roadmapdb`)
- **Groq API Key**
- **YouTube Data API v3 Key**

### Step 1 — Clone the Repository

```bash
git clone https://github.com/jainharsh24/SelfEdu-Hub.git
cd SelfEdu-Hub
```

### Step 2 — Create the PostgreSQL Database

```sql
CREATE DATABASE roadmapdb;
```

### Step 3 — Configure Environment Variables (`.env`)

Create a `.env` file in the project root (automatically loaded at startup via `DotenvEnvironmentPostProcessor` in `META-INF/spring.factories` — do **not** commit `.env`):

```env
DB_PASSWORD=your_postgres_password
GROQ_API_KEY=your_groq_api_key
YOUTUBE_API_KEY=your_youtube_api_key
```

If your PostgreSQL username, host, or database name differs from the defaults (`postgres`, `localhost:5432`, `roadmapdb`), update them in `src/main/resources/application.properties`.

### Step 4 — Run the Application

On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

On macOS / Linux:

```bash
./mvnw spring-boot:run
```

On first startup, `GlobalRoadmapSeeder` automatically and idempotently seeds all **47 Global roadmaps** (14 3rd-year + 33 4th-year courses) into PostgreSQL without creating duplicates on subsequent restarts.

### Step 5 — Open in Browser

```
http://localhost:8080
```
