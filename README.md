# TicketBlitz – IPL Ticket Booking System

A scalable ticket booking platform built with **Spring Boot, React, Redis, Kafka, and Docker**.

This project simulates how real ticketing platforms (like BookMyShow or Ticketmaster) handle **seat recommendations, seat holds, payment processing, and booking confirmations under high concurrency**.

---

# Features

* Seat recommendation engine
* Redis-based **atomic seat hold** with TTL
* Kafka-based **asynchronous booking pipeline**
* JWT authentication
* Real-time seat availability
* Dockerized infrastructure
* Booking confirmation and receipt generation
* Payment simulation

---

# Tech Stack

## Backend

* Java
* Spring Boot
* Spring Security (JWT)
* Spring Data JPA
* Redis
* Apache Kafka
* MySQL
* Maven

## Frontend

* React
* TypeScript
* TailwindCSS
* Axios

## Infrastructure

* Docker
* Docker Compose
* MySQL
* Redis
* Kafka
* Zookeeper

---

# System Flow

Seat Recommendation
→ Redis Seat Hold
→ Payment Processing
→ Booking Confirmation
→ Kafka Event
→ Database Booking

This architecture prevents **double booking under concurrent requests**.

---

# Architecture Overview

Frontend (React)
↓
Spring Boot API
↓
Redis (Seat Hold Layer)
↓
Kafka Event Queue
↓
Booking Consumer Service
↓
MySQL Database

---

# Project Structure

```
ticketblitz
│
├── backend
│   ├── controller
│   ├── service
│   ├── repository
│   ├── kafka
│   ├── security
│   └── dto
│
├── frontend
│   ├── pages
│   ├── api
│   ├── components
│   └── types
│
├── docker-compose.yml
├── .env.example
└── README.md
```

---

# Environment Setup

Create an environment file:

```
cp .env.example .env
```

Update variables if needed.

Example variables:

```
DB_URL=jdbc:mysql://mysql:3306/ticketblitz_db
DB_USERNAME=root
DB_PASSWORD=root

REDIS_HOST=redis
REDIS_PORT=6379

KAFKA_SERVERS=kafka:29092
```

---

# Running the Project

Start everything using Docker.

```
docker compose up --build
```

This starts:

* MySQL
* Redis
* Kafka
* Zookeeper
* Spring Boot backend

Backend will run at:

```
http://localhost:8080
```

---

# Frontend Setup

Run the frontend locally.

```
cd frontend
npm install
npm run dev
```

Frontend will run at:

```
http://localhost:5173
```

---

# Future Improvements

* WebSocket live seat updates
* Real payment gateway integration
* Distributed locking for seat allocation
* Kubernetes deployment
* Rate limiting for ticket drops

---

# Author

Utkarsh Jha
