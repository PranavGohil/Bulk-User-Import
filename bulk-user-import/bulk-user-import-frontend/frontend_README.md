# Bulk User Import – Frontend (React + Vite)

It provides a simple web interface to:
- Select a CSV file with users
- Upload the file to the backend
- Fetch and display the imported users in a table

---

## Tech Stack

- React
- TypeScript (if enabled in your setup)
- Vite (build tool and dev server)
- Fetch API for HTTP calls

---

## Prerequisites

- **Node.js**: 18.x or later (LTS recommended)
- **npm**: 9.x or later

Make sure the backend is running at **http://localhost:8080**.

---

## How to Install

From the frontend project root (folder containing `package.json`):

```bash
npm install
```

This installs all required dependencies.

---

## How to Run (Development)

```bash
npm run dev
```

The Vite dev server will start, usually at:

- **http://localhost:5173**

Open this URL in your browser.

> Make sure the backend is already running on `http://localhost:8080` so that upload and user fetching work correctly.

---

## How to Build (Production)

```bash
npm run build
```

This will create a production build in the `dist/` folder.

You can preview the production build locally with:

```bash
npm run preview
```

---