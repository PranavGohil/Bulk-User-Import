# Bulk User Import – Full Stack Application

- **Backend** (`bulk-user-import`)  
  Kotlin + Spring Boot application that:
  - Accepts CSV uploads via HTTP
  - Publishes a `FileUploadedEvent` to an in-memory pub/sub
  - Processes the CSV asynchronously and stores users in memory
  - Exposes an endpoint to retrieve imported users

- **Frontend** (`bulk-user-import-frontend`)  
  React + Vite application that:
  - Lets a user select a CSV file
  - Uploads it to the backend
  - Displays the imported users in a table

---

## Prerequisites

Make sure the following tools are installed:

- **Java**: 17 or later  
- **Node.js**: 18.x or later
- **npm**: 9.x or later  

---