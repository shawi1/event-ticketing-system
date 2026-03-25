# Event Ticketing System — CPSC 449 Midterm Project

A RESTful Spring Boot backend for an Event Ticketing System

---

## Team Members

| Name | CWID |
|------|------|
| [Sean Hawi] | [885593285] |


---

## Demo Video

[Watch the Demo on YouTube](https://youtu.be/YOUR_VIDEO_ID)

---

## Project Overview

The system manages:
- **Organizers** — Create and manage events
- **Venues** — Physical locations with capacity limits
- **Events** — Core entity linking organizer + venue + ticket types
- **Ticket Types** — VIP, General Admission, Student tiers per event
- **Attendees** — Registered users who book tickets
- **Bookings** — Junction entity tracking ticket purchases with payment status

### Architecture

```
Controller Layer  →  Service Layer  →  Repository Layer  →  PostgreSQL
     (HTTP)           (Business Logic)      (JPA Queries)
```

All API responses use DTOs — JPA entities are never returned directly from controllers.

---

## Tech Stack

- Java 21
- Spring Boot 3.4.3
- Spring Data JPA / Hibernate
- PostgreSQL
- Lombok
- Maven

---

## Setup Instructions

### 1. Create the PostgreSQL database

```sql
CREATE DATABASE ticketing_db;
```

### 2. Configure credentials

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.username=your_username
spring.datasource.password=your_password
```

### 3. Run the application

```bash
mvn spring-boot:run
```

Hibernate will auto-create all tables on first run (`ddl-auto=update`).

---

## API Endpoints

| Method | URL | Description | Status |
|--------|-----|-------------|--------|
| POST | `/api/organizers` | Create organizer | 201 |
| POST | `/api/venues` | Create venue | 201 |
| POST | `/api/events` | Create event | 201 |
| GET | `/api/events` | List upcoming events | 200 |
| GET | `/api/events/{id}` | Get event with ticket types | 200 |
| POST | `/api/attendees` | Register attendee | 201 |
| POST | `/api/bookings` | Book a ticket | 201 |
| PUT | `/api/bookings/{id}/cancel` | Cancel a booking | 200 |
| GET | `/api/events/{id}/revenue` | Get total confirmed revenue | 200 |
| GET | `/api/attendees/{id}/bookings` | Get attendee's bookings | 200 |

---

## Sample Requests & Responses

### POST /api/organizers

**Request:**
```json
{
  "name": "Live Nation",
  "email": "contact@livenation.com",
  "phone": "555-0100"
}
```

**Response (201):**
```json
{
  "organizerId": 1,
  "name": "Live Nation",
  "email": "contact@livenation.com",
  "phone": "555-0100"
}
```

---

### POST /api/venues

**Request:**
```json
{
  "name": "The Forum",
  "address": "3900 W Manchester Blvd",
  "city": "Inglewood",
  "totalCapacity": 17500
}
```

**Response (201):**
```json
{
  "venueId": 1,
  "name": "The Forum",
  "address": "3900 W Manchester Blvd",
  "city": "Inglewood",
  "totalCapacity": 17500
}
```

---

### POST /api/events

**Request:**
```json
{
  "title": "Summer Music Fest 2026",
  "description": "The biggest outdoor music festival of the summer.",
  "eventDate": "2026-07-15T18:00:00",
  "organizerId": 1,
  "venueId": 1,
  "ticketTypes": [
    { "name": "General Admission", "price": 75.00, "quantityAvailable": 500 },
    { "name": "VIP", "price": 250.00, "quantityAvailable": 100 },
    { "name": "Student", "price": 40.00, "quantityAvailable": 200 }
  ]
}
```

**Response (201):**
```json
{
  "eventId": 1,
  "title": "Summer Music Fest 2026",
  "description": "The biggest outdoor music festival of the summer.",
  "eventDate": "2026-07-15T18:00:00",
  "status": "UPCOMING",
  "organizerName": "Live Nation",
  "venueName": "The Forum",
  "ticketTypes": [
    { "ticketTypeId": 1, "name": "General Admission", "price": 75.00, "quantityAvailable": 500 },
    { "ticketTypeId": 2, "name": "VIP", "price": 250.00, "quantityAvailable": 100 },
    { "ticketTypeId": 3, "name": "Student", "price": 40.00, "quantityAvailable": 200 }
  ]
}
```

---

### GET /api/events

**Response (200):** *(lists all events with status = UPCOMING)*
```json
[
  {
    "eventId": 1,
    "title": "Summer Music Fest 2026",
    "status": "UPCOMING",
    "organizerName": "Live Nation",
    "venueName": "The Forum",
    ...
  }
]
```

---

### POST /api/attendees

**Request:**
```json
{
  "name": "Jane Doe",
  "email": "jane.doe@example.com"
}
```

**Response (201):**
```json
{
  "attendeeId": 1,
  "name": "Jane Doe",
  "email": "jane.doe@example.com"
}
```

---

### POST /api/bookings

**Request:**
```json
{
  "attendeeId": 1,
  "ticketTypeId": 2
}
```

**Response (201):**
```json
{
  "bookingId": 1,
  "bookingReference": "TKT-2026-00001",
  "bookingDate": "2026-03-24T14:30:00",
  "paymentStatus": "CONFIRMED",
  "attendeeName": "Jane Doe",
  "eventTitle": "Summer Music Fest 2026",
  "ticketTypeName": "VIP",
  "price": 250.00
}
```

---

### PUT /api/bookings/1/cancel

**Response (200):**
```json
{
  "bookingId": 1,
  "bookingReference": "TKT-2026-00001",
  "bookingDate": "2026-03-24T14:30:00",
  "paymentStatus": "CANCELLED",
  "attendeeName": "Jane Doe",
  "eventTitle": "Summer Music Fest 2026",
  "ticketTypeName": "VIP",
  "price": 250.00
}
```

---

### GET /api/events/1/revenue

**Response (200):**
```json
{
  "eventId": 1,
  "eventTitle": "Summer Music Fest 2026",
  "totalRevenue": 250.00
}
```

---

### GET /api/attendees/1/bookings

**Response (200):**
```json
{
  "attendeeId": 1,
  "attendeeName": "Jane Doe",
  "attendeeEmail": "jane.doe@example.com",
  "bookings": [
    {
      "bookingId": 1,
      "bookingReference": "TKT-2026-00001",
      "bookingDate": "2026-03-24T14:30:00",
      "paymentStatus": "CONFIRMED",
      "attendeeName": "Jane Doe",
      "eventTitle": "Summer Music Fest 2026",
      "ticketTypeName": "VIP",
      "price": 250.00
    }
  ]
}
```

---

## Business Logic

- **Booking a ticket:** validates sold-out status, duplicate booking, decrements inventory, generates `TKT-{year}-{00000}` reference, wraps in `@Transactional`.
- **Cancelling a booking:** validates not already cancelled, restores inventory, wraps in `@Transactional`.
- **Revenue:** custom `@Query` sums `ticket_type.price` for all `CONFIRMED` bookings on an event.

---

## Error Responses

| Scenario | Status |
|----------|--------|
| Resource not found | 404 Not Found |
| Duplicate email / sold out / business rule violation | 400 Bad Request |
| Unexpected server error | 500 Internal Server Error |

```json
{
  "timestamp": "2026-03-24T14:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Sorry, this ticket type is sold out."
}
```

---

![alt text](image.png)

![alt text](image-1.png)

![alt text](image-2.png)

![alt text](image-3.png)

![alt text](image-4.png)

![alt text](image-5.png)

![alt text](image-6.png)

![alt text](image-7.png)

![alt text](image-8.png)

![alt text](image-9.png)