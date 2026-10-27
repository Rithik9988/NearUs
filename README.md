\# NearUs



NearUs is a privacy-focused social discovery application built using Java, Spring Boot, PostgreSQL, React, and TypeScript.



\## Features

\- JWT-based user registration and login

\- User profiles and profile updates

\- User discovery with pagination

\- User blocking

\- Optional location sharing

\- Nearby discovery within a 1 km radius

\- Approximate distance information for privacy

\- Protection against stale location data



\## Tech Stack

\- \*\*Backend:\*\* Java 21, Spring Boot

\- \*\*Database:\*\* PostgreSQL, Flyway

\- \*\*Frontend:\*\* React, TypeScript, Vite

\- \*\*Authentication:\*\* JWT



\## Project Structure

\- `nearus-api/` — Backend API and database migrations

\- `front end/` — Frontend application



\## Getting Started



\### Backend

1\. Create a PostgreSQL database named `nearus`.

2\. Set the `DB\_PASSWORD` and `JWT\_SECRET` environment variables.

3\. Open a terminal in `nearus-api/` and run:



```powershell

.\\mvnw.cmd spring-boot:run

```



\### Frontend

1\. Create a `.env` file inside `front end/` containing:



```env

VITE\_API\_BASE\_URL=http://localhost:8080

```



2\. Open a terminal in `front end/` and run:



```powershell

npm install

npm run dev

```



\## Testing

Backend tests: `.\\mvnw.cmd test`



Frontend build: `npm run build`



Run each command from its respective project directory.



\## Privacy

\- Location sharing is optional.

\- Nearby discovery is restricted to a 1 km radius.

\- Stale location data is excluded from nearby discovery.

\- Never commit passwords, credentials, or `.env` files.



\## Project Status

This project is under active development as a software engineering portfolio project.

Development workflow: feature branches, commits, and pull requests.
