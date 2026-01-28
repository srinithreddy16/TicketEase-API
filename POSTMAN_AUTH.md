# Testing Spring Security Auth with Postman

This guide explains how to test HTTP Basic authentication for the TicketEase API using Postman, including example requests for USER and ADMIN and the response codes you'll see for forbidden access.

---

## 1. How to Send Basic Auth Credentials in Postman

### Option A: Authorization tab (recommended)

1. Create or open a request.
2. Go to the **Authorization** tab.
3. Set **Type** to **Basic Auth**.
4. Enter **Username** and **Password**.
5. Postman adds the `Authorization: Basic <base64(username:password)>` header automatically.

### Option B: Headers tab

1. Add a header: **Key** `Authorization`, **Value** `Basic <credentials>`.
2. `<credentials>` = Base64-encode `username:password` (e.g. `admin:admin123` → `YWRtaW46YWRtaW4xMjM=`).
3. Postman can encode for you if you use **Basic Auth** in the Authorization tab instead.

### Option C: Pre-request script

You can use `btoa()` in a Pre-request Script to build the header, but using the **Authorization > Basic Auth** tab is usually simplest.

**Base URL:** `http://localhost:8081` (or your configured port)

---

## 2. Example Users

| Role  | Username | Password   | Notes                                      |
|-------|----------|------------|--------------------------------------------|
| ADMIN | `admin`  | `admin123` | Created on startup if not present          |
| USER  | (any)    | (any)      | Register via `POST /api/auth/register`     |

### Create a USER for testing

**Request:** `POST http://localhost:8081/api/auth/register`  
**Headers:** `Content-Type: application/json`  
**Body (raw JSON):**
```json
{
  "username": "jane",
  "password": "user123",
  "role": "USER"
}
```

**Response:** `201 Created` with `{"id":..., "username":"jane", "role":"USER"}`.

Use `jane` / `user123` as the Basic Auth credentials when testing as USER.

---

## 3. Example Requests for USER and ADMIN

### Endpoints that both USER and ADMIN can call (authenticated)

- `GET /api/tickets` — list tickets  
- `GET /api/tickets/{id}` — get one ticket  
- `POST /api/tickets` — create ticket  
- `PUT /api/tickets/{id}` — update ticket  
- `DELETE /api/tickets/{id}` — delete ticket  

**Example: Create ticket (USER or ADMIN)**

- **Method:** `POST`  
- **URL:** `http://localhost:8081/api/tickets`  
- **Authorization:** Basic Auth — `admin` / `admin123` (ADMIN) or `jane` / `user123` (USER)  
- **Headers:** `Content-Type: application/json`  
- **Body:**
  ```json
  {
    "title": "Test ticket",
    "description": "Created via Postman",
    "priority": "HIGH"
  }
  ```
- **Expected:** `201 Created` with a ticket JSON body.

### Endpoint only ADMIN can call

- `PUT /api/tickets/{id}/assign` — assign ticket to a user  

**Example: Assign ticket (ADMIN only)**

- **Method:** `PUT`  
- **URL:** `http://localhost:8081/api/tickets/1/assign`  
- **Authorization:** Basic Auth — `admin` / `admin123`  
- **Headers:** `Content-Type: application/json`  
- **Body:**
  ```json
  {
    "userId": 2
  }
  ```
- **Expected:** `200 OK` with updated ticket.

**Same request as USER (`jane` / `user123`):**  
- **Expected:** `403 Forbidden` (authenticated but not authorized).

### No auth

- **Request:** e.g. `GET http://localhost:8081/api/tickets` with **no** Authorization.  
- **Expected:** `401 Unauthorized`.

---

## 4. Response Codes for Forbidden / Unauthorized Access

| Scenario | HTTP status | Meaning |
|----------|-------------|--------|
| No `Authorization` header or invalid Basic credentials | **401 Unauthorized** | Not authenticated. Spring Security rejects before checking roles. |
| Valid USER credentials, but calling `PUT /api/tickets/{id}/assign` | **403 Forbidden** | Authenticated, but USER does not have `ROLE_ADMIN`. Access denied. |
| Valid ADMIN credentials, calling assign or any ticket endpoint | **200** / **201** / **204** (as per API) | Allowed. |

### Summary

- **401 Unauthorized:** Missing or wrong username/password.  
- **403 Forbidden:** Correct username/password, but the user’s role is not allowed for that endpoint (e.g. USER calling assign).

---

## 5. Quick Checklist

1. **401 on ticket endpoints** → Add Basic Auth (Username + Password) in the Authorization tab.  
2. **403 on assign** → Use an ADMIN user (e.g. `admin` / `admin123`).  
3. **201 on create** → Use any authenticated user (USER or ADMIN).  
4. **Public endpoints** (`/api/health`, `/api/hello`, `/api/auth/**`) → No auth required; no 401.

---

## 6. Optional: Postman Environment

Define variables:

- `baseUrl`: `http://localhost:8081`  
- `adminUser` / `adminPass`: `admin` / `admin123`  
- `plainUser` / `plainPass`: `jane` / `user123`  

Use **Authorization > Basic Auth** with `{{adminUser}}` / `{{adminPass}}` or `{{plainUser}}` / `{{plainPass}}`, and set the request URL to `{{baseUrl}}/api/tickets`, etc. Switching users is then just a matter of changing the env or the auth variables.
