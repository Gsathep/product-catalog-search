# Product Catalog Search

A product catalog search application built using Java Spring Boot, React, and MongoDB.

## AI Tool Usage

ChatGPT was used to clarify the assignment requirements and assist with reviewing the project implementation.

The implementation was verified by running the backend test suite (17 tests passed), the frontend test suite (3 tests passed), and manually checking product search, category filtering, and pagination.

## Prerequisites

- Java 17
- Node.js and npm
- Docker

## Run the Application

### 1. Start MongoDB

From the project root directory, run:

```bash
docker compose up -d
```

### 2. Start the Spring Boot Backend

Open a terminal and run:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

The backend starts on port `8080`.

### 3. Start the React Frontend

Open another terminal and run:

```bash
cd frontend
npm install
npm run dev
```

The frontend starts using the Vite development server. Open the URL displayed in the terminal.

## Tests

### Backend Tests

From the `backend` directory, run:

```powershell
.\mvnw.cmd test
```

### Frontend Tests

From the `frontend` directory, run:

```bash
npm test
```