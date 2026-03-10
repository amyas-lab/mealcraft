# MealCraft 🍱🧁

MealCraft is a cute, mobile-first culinary application designed to make eating experiences easier through group ordering, recipe discovery, and AI-powered meal assistance.

## 🌟 Core Features

- **Group Ordering 👥**: Join or create groups based on preferences (cuisine, budget, location) to coordinate shared orders. Real-time chat powered by WebSockets.
- **Recipe Discovery 📖**: Search and browse recipes tailored to your skills and budget. Features a Jsoup-based web scraper to pull data from any source URL.
- **AI Meal Assistant 🤖**: High-level integration with **OpenAI (GPT-4o)**, **Anthropic (Claude)**, and **Google Gemini**. The assistant is aware of your **allergies and budget** through context-aware prompt engineering.
- **Stateless Auth 🔐**: Secure JWT-based authentication for a seamless cross-device experience.

## 🎨 Tech Stack

### Backend
- **Java 21** & **Spring Boot 3.4.3**
- **PostgreSQL** & **Hibernate JPA**
- **Spring Security** & **JWT (jjwt)**
- **WebSockets (STOMP + SockJS)**
- **Jsoup** (for web scraping)
- **Spring WebFlux WebClient** (for AI API calls)

### Frontend
- **React 18** & **Vite**
- **Vanilla CSS** (Cute Yellow & Blue Design System)
- **Axios** (API communication)
- **StompJS** (Real-time messaging)

---

## 🚀 Getting Started

### Prerequisites
- Java 21 (JDK)
- Node.js (v18+)
- PostgreSQL database

### 1. Setup Environment
Create an `application.properties` or set environment variables for:
```env
DB_URL=jdbc:postgresql://localhost:5432/mealcraft
DB_USERNAME=your_username
DB_PASSWORD=your_password
JWT_SECRET=your_long_secure_random_string
OPENAI_API_KEY=your_key
ANTHROPIC_API_KEY=your_key
GEMINI_API_KEY=your_key
```

### 2. Run the Backend
```bash
./mvnw spring-boot:run
```
The API will be available at `http://localhost:8080`.

### 3. Run the Frontend
```bash
cd frontend
npm install
npm run dev
```
The app will be available at `http://localhost:5173`.

---

## 🤖 AI Prompt Engineering

The assistant uses **dynamic context injection**. Before every message, your latest profile (budget, allergies, preferences) is injected into the prompt, ensuring the AI never suggests something you're allergic to or that is out of your budget.

---

## 🍱 Design Philosophy

- **Primary**: Cheerful Yellow (`#FFD700`)
- **Secondary**: Soft Blue (`#4A90E2`)
- **Feel**: Round, friendly, and "bento-style" layouts.

Enjoy your meal! 🍛✨
