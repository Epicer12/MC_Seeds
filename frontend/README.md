# Frontend

React + Vite UI for the MC Seed Platform API.

## Setup

```bash
npm install
cp .env.example .env
```

## Development

```bash
npm run dev
```

Open http://localhost:5173. By default Vite proxies `/api` to GlassFish at `http://localhost:8080/mc-seed-platform`.

For WSO2 gateway development, copy `.env.wso2.example` to `.env.local`.

## Build

```bash
npm run build
```

Output is written to `dist/`. The Maven WAR build copies this into the WAR during `mvn package`.

Production builds use base path `/mc-seed-platform/`. The dev server uses `/`.

## Assets

Static assets live under `public/assets/`. See `public/assets/README.md` for layout.
