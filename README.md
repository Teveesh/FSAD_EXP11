# React API Integration (Fetch, Axios, Local JSON) + Java Backend

This project shows three ways to load data in React:
- `fetch` from a Java API
- `axios` from a Java API
- local JSON import

It also includes a tiny Java HTTP server (no external deps) that serves JSON and supports CRUD.

## Structure
- `backend/` Java server + JSON data
- `frontend/` React app (Vite-style structure)

## Backend (Java)

### Run
1. Open a terminal in `backend/`
2. Compile:
   - `javac -d out src/*.java`
3. Run:
   - `java -cp out App`

The API runs on `http://localhost:8080` and exposes:
- `GET /api/users`
- `POST /api/users`
- `GET /api/users/{id}`
- `PUT /api/users/{id}`
- `DELETE /api/users/{id}`
- `GET /api/posts`
- `POST /api/posts`
- `GET /api/posts/{id}`
- `PUT /api/posts/{id}`
- `DELETE /api/posts/{id}`
- `GET /api/status`

Example POST body:
```json
{ "name": "Aarav", "email": "aarav@example.com" }
```

## Frontend (React)

### Run (with Vite)
1. `cd frontend`
2. `npm install`
3. `npm run dev`

The app uses:
- `fetch` in `src/api/fetchApi.js`
- `axios` in `src/api/axiosApi.js`
- local JSON in `src/data/localUsers.json`

Update the API base URL in `src/api/*.js` if needed.
