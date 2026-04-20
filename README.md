# LostPet

A platform for reporting and finding lost pets. Users can create "lost" and "found" reports with photos, location, and date. The system uses computer vision to automatically detect pets in photos, extract embeddings, and suggest visually similar matches on the map.

## Architecture

```
┌─────────────┐     HTTP      ┌─────────────┐     S3 API    ┌─────────────┐
│   Frontend  │ ───────────► │   Backend   │ ─────────────► │    MinIO    │
│  React/SPA  │              │ Spring Boot │               │   Storage   │
└─────────────┘              └──────┬──────┘               └─────────────┘
                                    │ Kafka: image-created
                          ┌─────────┼──────────────────────┐
                          ▼         ▼                       ▼
                   ┌────────────┐ ┌──────────┐      ┌────────────┐
                   │ Thumbnailer│ │ Detector │      │ Extractor  │
                   │Spring Boot │ │  Python  │      │   Python   │
                   │ → MinIO    │ │ RCNN+TF  │      │ ResNet50   │
                   └────────────┘ └────┬─────┘      └─────┬──────┘
                                       │ pet-detected       │ pet-extracted
                                       └────────────────────┘
                                                  │
                                            ┌─────▼──────┐
                                            │  Backend   │
                                            │ KafkaConsumer│
                                            │ → pgvector │
                                            └────────────┘

Infrastructure: PostgreSQL (PostGIS + pgvector) · Kafka (KRaft) · MinIO
```

### Services

| Service | Stack | Role |
|---------|-------|------|
| `lostpet-backend` | Spring Boot 3.4, Java 21 | REST API, auth, geospatial queries, vector similarity search |
| `lostpet-frontend` | React 18, Leaflet | SPA with map, camera, reports |
| `lostpet-thumbnailer` | Spring Boot 3.4, Java 21 | Kafka consumer → resize images → MinIO |
| `lostpet-detector` | Python, TensorFlow, Faster R-CNN | Detect dogs/cats in photos (COCO classes) |
| `lostpet-extractor` | Python, Keras, ResNet50 | Extract 2048-dim embeddings for similarity search |

### Key features

- **Geospatial search** — PostGIS `ST_DWithin` to find reports near a location
- **Visual similarity** — pgvector cosine distance on ResNet50 embeddings
- **Event-driven pipeline** — Kafka topics: `image-created` → `pet-detected` → `pet-extracted`
- **S3-compatible storage** — MinIO (local) / AWS S3 (prod), same SDK

## Quick start

### Prerequisites

- Docker + Docker Compose

### 1. Download ML models

The Faster R-CNN and ResNet50 models are not stored in git (~116 MB each).

```bash
cd lostpet-detector && bash get_model.sh && cd ..
cd lostpet-extractor && bash get_model.sh && cd ..
```

### 2. Configure environment

```bash
cp .env.example .env
# Edit .env if you want to change passwords (optional for local dev)
```

### 3. Start core services

```bash
docker compose up --build
```

This starts: PostgreSQL · MinIO · Kafka · Backend · Thumbnailer · Frontend

| Service | URL |
|---------|-----|
| Frontend | http://localhost:3000 |
| Backend API | http://localhost:8080 |
| MinIO console | http://localhost:9001 (minioadmin / minioadmin) |

### 4. Start ML pipeline (optional)

ML services (detector + extractor) are heavy (~3 GB images with TensorFlow).
Start them separately when needed:

```bash
docker compose --profile ml up detector extractor
```

### 5. Create an account

Open http://localhost:3000, click **Sign Up**. The first admin account is
pre-seeded via `ADMIN_USERNAME` / `ADMIN_EMAIL` / `ADMIN_PASSWORD` from `.env`.

## Development

### Run backend locally (without Docker)

```bash
cd lostpet-backend
# Start only infrastructure
docker compose up postgres minio kafka   # from root
./gradlew bootRun
```

### Run frontend locally

```bash
cd lostpet-frontend
npm install
npm start   # http://localhost:3000
```

### Kafka topics

| Topic | Producer | Consumers |
|-------|----------|-----------|
| `image-created` | backend | thumbnailer, detector |
| `pet-detected` | detector | extractor |
| `pet-extracted` | extractor | backend |
| `no-pet-detected` | detector | backend |

## Project structure

```
lostpet/
├── docker-compose.yml          # Brings up the full stack
├── .env.example                # Environment variable template
├── lostpet-backend/            # Spring Boot API
├── lostpet-frontend/           # React SPA
├── lostpet-thumbnailer/        # Image resizing service
├── lostpet-detector/           # Pet detection (Faster R-CNN)
├── lostpet-extractor/          # Embedding extraction (ResNet50)
└── lostpet-kafka-launcher/     # Reference Kafka configs (not used in compose)
```
