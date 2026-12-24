# NearUs

NearUs is a location-based social discovery app. You share your location only when you choose to, see other users within 1 km, and get an approximate distance band instead of anyone's exact coordinates. You can hide yourself from discovery, block people, and switch location sharing off at any time.

Built as a portfolio project: a Spring Boot API and a React + TypeScript front end.

## Stack

**Backend (`nearus-api/`)**
- Java 21, Spring Boot 4.1.2, Maven wrapper
- Spring Web MVC, Spring Security, Spring Data JPA
- PostgreSQL, with schema managed by Flyway migrations
- JWT auth (jjwt 0.12.6), BCrypt password hashing
- H2 for tests, Actuator

**Front end (`front end/`)**
- React 19, TypeScript, Vite
- Leaflet with react-leaflet for the map

## What works

Backend:
- Register and log in. Passwords are stored as BCrypt hashes and login returns a JWT valid for 15 minutes.
- Read and update your own profile: nickname, bio, and a `discoverable` flag.
- Paginated discovery of discoverable users, with blocked pairs excluded in both directions.
- Nearby discovery: users within 1 km, ordered by real distance, limited to locations updated in the last 2 minutes, with the Haversine distance computed in SQL.
- Privacy by default in the response: other users get a distance band (within 300 m, 300 to 600 m, 600 m to 1 km, over 1 km) and coordinates rounded to a roughly 300 m grid, never exact coordinates.
- Location sharing on and off. Turning it off clears the stored coordinates.
- Block and unblock users.

Front end:
- Login and registration screens, token kept in `sessionStorage`.
- Home screen with a Leaflet map and a nearby users list showing nickname, bio and distance band.
- Profile screen for viewing and editing nickname and bio.
- An account deletion dialog that is present but disabled.

Not built yet:
- No account deletion endpoint.
- Chat is a local demo panel: messages live in React state and are never sent anywhere.
- No UI yet for the discoverable toggle, location sharing, or blocking. The API supports all three.
- No deployment.

## Project structure

```
nearus-api/                         Spring Boot API
  src/main/java/com/nearus/nearus_api/
    auth/                           security config, JWT filter, User and UserBlock entities, repositories
    controller/                     RegistrationController, UserController, UserBlockController, HealthController
    service/
    dto/
  src/main/resources/
    application.properties
    db/migration/                   V1 to V5 Flyway migrations
front end/                          React + TypeScript app
  src/                              App.tsx, MapView.tsx, api.ts, auth.ts, discovery.ts, profile.ts
```

## Run it locally

You need Java 21, Node 18 or newer, and PostgreSQL.

### Backend

1. Create the database. The defaults expect PostgreSQL on `localhost:5432` with the `postgres` user:

   ```sql
   CREATE DATABASE nearus;
   ```

2. Set two environment variables:

   ```
   DB_PASSWORD=<your postgres password>
   JWT_SECRET=<base64 encoded random key, at least 32 bytes>
   ```

   Generate a key with `openssl rand -base64 32`. `JWT_SECRET` is base64 decoded before use, so a plain passphrase will fail at startup.

3. Start it:

   ```bash
   cd nearus-api
   ./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
   ```

Flyway creates the tables on first start. The API listens on `http://localhost:8080`.

### Front end

1. Create `.env` inside `front end/`:

   ```
   VITE_API_BASE_URL=http://localhost:8080
   ```

2. Install and run:

   ```bash
   cd "front end"
   npm install
   npm run dev
   ```

The dev server runs on `http://localhost:5173`, which is the origin the backend CORS config allows.

## API

Everything lives under `/api/v1`. All routes except register and login need `Authorization: Bearer <token>`.

| Method | Path | Purpose |
| --- | --- | --- |
| POST | `/auth/register` | Create an account |
| POST | `/auth/login` | Log in, returns a JWT |
| GET | `/users/me` | Your own profile |
| PATCH | `/users/me` | Update nickname, bio and/or discoverable |
| GET | `/users/discover?page=0&size=20` | Discoverable users, paginated |
| GET | `/users/discover/nearby?page=0&size=20` | Users within 1 km, with distance band and approximate coordinates |
| PUT | `/users/me/location` | Turn location sharing on or off and set coordinates |
| POST | `/users/{userId}/block` | Block a user |
| DELETE | `/users/{userId}/block` | Unblock a user |
| GET | `/hello` | Health check |

## Tests

```bash
cd nearus-api
./mvnw test
```

Covers JWT handling, registration and login, profile updates, discovery, and blocking.

## Notes on the privacy model

- Location sharing is opt-in per user and off by default.
- Nearby discovery only includes users whose location was updated in the last 120 seconds.
- Distances are calculated on the server. Clients never receive another user's exact coordinates.
- The coordinate grid (0.003 degrees, roughly 300 m) is an approximation for display. It is not a formal privacy guarantee, and the code says so.

## Configuration

`DB_PASSWORD` and `JWT_SECRET` come from the environment, and `.env` files are gitignored. Do not commit credentials.
