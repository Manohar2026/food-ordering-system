# Frontend

The React/Vite client for the Restaurant Ordering System. The full project overview, backend setup, API list, and local run instructions are in the [repository README](../README.md).

## Run locally

Start the Spring Boot backend first from the repository root:

~~~bash
mvn spring-boot:run
~~~

Then, from this directory:

~~~bash
npm ci
npm run dev
~~~

Open the URL printed by Vite (normally http://localhost:5173).

- / — customer kiosk
- /restaurant — restaurant staff app

The shared API client calls relative /api paths. The Vite development server proxies /api to http://localhost:8080 as configured in vite.config.js.

## Available scripts

~~~bash
npm run dev
npm run lint
npm run build
npm run preview
~~~
