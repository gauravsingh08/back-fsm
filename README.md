# FSM – Family Subscription Manager (Backend)

Secure group-based credential sharing backend. Users create groups, store subscription credentials, and control access via **Access Sets**. Supports manual OTP workflow, encrypted credentials, role-based actions, and audit logging.

**Stack:** Java 17, Spring Boot 4, Spring Security, JWT, MongoDB, AES-256-GCM for credentials.

---

## Product overview

- **Groups:** e.g. Family; each group is an isolated boundary.
- **Credentials:** Stored encrypted; visibility is either GROUP_VISIBLE (all members) or RESTRICTED (via Access Sets only).
- **Access Sets:** Named collections of credentials (e.g. FAMILY, DEVELOPER); members are assigned one or more access sets.
- **OTP:** Always manual – app never reads, stores, or auto-forwards OTP; only request/sent status is tracked.

---

## Core concepts

### Mental model

```
Account
 └── Group
      ├── Credentials
      └── Access Sets (optional)
```

- Credentials are first-class; Access Sets are logical buckets of credentials.
- Members see credentials based on **visibility rules** (see below).
- OTP is coordinated manually; never intercepted.

### Multiple admins per group

- A group can have **more than one ADMIN** (e.g. You + Sister).
- Admins are **peers**; no super-admin or hierarchy.
- Each admin **owns** the credentials they create; they cannot edit/delete or assign to access sets credentials owned by other admins.

### User roles (control actions, not visibility)

| Role   | Capabilities |
|--------|----------------|
| **ADMIN** | Create/delete group, add/remove members, create credentials (owned by self), create/assign access sets (only own credentials), receive & send OTPs. |
| **MEMBER** | View accessible credentials, request OTP. Cannot manage group or access sets. |

### Credential ownership (critical)

Every credential has:

- **createdBy** – user who added the credential (owner). Only the owner can update, delete, or assign it to an access set.
- **otpOwnerUserId** – defaults to `createdBy`; OTP requests are sent to this user.

Admins can fully manage **only** credentials they own. Cross-admin credential modifications are rejected.

### Credential visibility (critical)

- **GROUP_VISIBLE:** Visible to all group members; no access set required.
- **RESTRICTED:** Visible only via assigned Access Sets.

**Rule (backend logic) – admins do NOT get global visibility:**

```text
User can see a credential IF:
  credential.visibility == GROUP_VISIBLE
  OR
  user owns the credential (createdBy == userId)
  OR
  user has at least one Access Set that includes this credential
```

No other condition.

### OTP flow

```text
Member → Request OTP
Backend → Notify Owner (record only; no OTP value stored)
Owner → Receives OTP externally
Owner → Manually sends OTP in app (mark as sent)
Member → Uses OTP externally
```

Only request status (PENDING / SENT / EXPIRED) is stored; OTP value is **never** stored.

---

## Data models (MongoDB)

| Collection     | Main fields |
|----------------|-------------|
| **users**     | `_id`, `email`, `phone`, `passwordHash` |
| **groups**    | `_id`, `name`, `adminId` |
| **group_members** | `userId`, `groupId`, `role` (ADMIN \| MEMBER), `accessSetIds` |
| **credentials** | `groupId`, `name`, `usernameEncrypted`, `passwordEncrypted`, `visibility`, `createdBy`, `otpOwnerUserId` |
| **access_sets** | `groupId`, `name`, `credentialIds` |
| **otp_requests** | `credentialId`, `requestedBy`, `ownerId`, `status`, `createdAt` |
| **audit_logs** | `eventType`, `userId`, `groupId`, `credentialId`, `timestamp` |

---

## Project structure

```text
src/main/java/com/familysubscriptionmanager/fsm/
├── config/          # EncryptionConfig (AES key bean)
├── controller/      # Auth, Group, Credential, AccessSet, OTP, AuditLog
├── dto/             # Request/response DTOs per area
├── exception/       # ResourceNotFoundException, ForbiddenException, BadRequestException, GlobalExceptionHandler
├── model/           # User, Group, GroupMember, Credential, AccessSet, OTPRequest, AuditLog + enums
├── repository/      # MongoDB repositories
├── security/        # JWT filter, token provider, UserDetails, SecurityConfig
├── service/         # Auth, Group, Credential, AccessSet, OTPRequest, AuditLog
└── util/            # CredentialEncryption (AES-256-GCM)
```

---

## REST API

All `/api/**` endpoints (except auth) require header: `Authorization: Bearer <token>`.

### Auth (public)

| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/auth/signup` | Register (email, phone, password) |
| POST | `/api/auth/login` | Login (email, password) → returns JWT |

### Groups

| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/groups` | Create group (caller becomes admin) |
| GET | `/api/groups` | List groups for current user |
| GET | `/api/groups/{groupId}` | Get group |
| DELETE | `/api/groups/{groupId}` | Delete group (admin) |
| GET | `/api/groups/{groupId}/members` | List members (admin) |
| POST | `/api/groups/{groupId}/members` | Add member (admin) |
| DELETE | `/api/groups/{groupId}/members/{memberUserId}` | Remove member (admin) |
| PUT | `/api/groups/{groupId}/members/{memberUserId}/access-sets` | Set member’s access set IDs (admin) |

### Credentials

| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/groups/{groupId}/credentials` | Create credential (admin) |
| GET | `/api/groups/{groupId}/credentials` | List visible credentials (by visibility rules) |
| GET | `/api/groups/{groupId}/credentials/{credentialId}` | Get one (decrypted if allowed) |
| PUT | `/api/groups/{groupId}/credentials/{credentialId}` | Update (admin) |
| DELETE | `/api/groups/{groupId}/credentials/{credentialId}` | Delete (admin) |

### Access sets

| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/groups/{groupId}/access-sets` | Create (admin) |
| GET | `/api/groups/{groupId}/access-sets` | List (admin) |
| GET | `/api/groups/{groupId}/access-sets/{accessSetId}` | Get (admin) |
| PUT | `/api/groups/{groupId}/access-sets/{accessSetId}/credentials` | Assign credentials (admin) |
| DELETE | `/api/groups/{groupId}/access-sets/{accessSetId}` | Delete (admin) |

### OTP requests

| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/groups/{groupId}/credentials/{credentialId}/request-otp` | Request OTP (member) |
| POST | `/api/otp-requests/{otpRequestId}/mark-sent` | Mark OTP sent (owner) |
| POST | `/api/otp-requests/{otpRequestId}/mark-expired` | Mark expired (owner) |
| GET | `/api/otp-requests/pending` | Pending requests for current user (as owner) |
| GET | `/api/otp-requests?limit=50` | All OTP requests for owner |
| GET | `/api/my-otp-requests?limit=50` | Requests made by current user |

### Audit logs

| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/groups/{groupId}/audit-logs?limit=100` | Group audit logs (admin) |

---

## Configuration

| Property / Env | Description | Default |
|----------------|-------------|---------|
| `spring.data.mongodb.uri` / `SPRING_DATA_MONGODB_URI` | MongoDB connection | `mongodb://localhost:27017/fsm` |
| `fsm.jwt.secret` / `FSM_JWT_SECRET` | JWT signing key (min 32 chars) | Dev default in `application.properties` |
| `fsm.jwt.expiration-ms` / `FSM_JWT_EXPIRATION_MS` | JWT expiry (ms) | `86400000` |
| `fsm.encryption.key` / `FSM_ENCRYPTION_KEY` | AES key, base64 32 bytes | Dev default in `application.properties` |

**Production:** Set `FSM_JWT_SECRET` and `FSM_ENCRYPTION_KEY` via environment; do not rely on defaults. Generate encryption key with `CredentialEncryption.generateKey()` (or equivalent) and store securely.

---

## Security

- Credentials encrypted at rest (AES-256-GCM); key from environment.
- Passwords hashed with BCrypt.
- JWT required for all `/api/**` except `/api/auth/login` and `/api/auth/signup`.
- Group + role validated on every request.
- Never log credentials or OTP.

---

## Run locally

1. **MongoDB** running (e.g. `mongodb://localhost:27017`).
2. Optional: set `FSM_JWT_SECRET`, `FSM_ENCRYPTION_KEY`, `SPRING_DATA_MONGODB_URI`.
3. Run:

```bash
./mvnw spring-boot:run
```

Package (skip tests):

```bash
./mvnw package -DskipTests
```

Run tests:

```bash
./mvnw test
```

---

## MVP scope (no extra features)

- Auth + JWT  
- Group management  
- Credential vault  
- Access sets  
- Manual OTP workflow  
- Audit logs  

Out of scope: OTP automation, browser plugins, mobile app.

---

## AWS Deployment

### Prerequisites

- **MongoDB**: Use [Amazon DocumentDB](https://aws.amazon.com/documentdb/) or [MongoDB Atlas](https://www.mongodb.com/atlas) with a VPC connection.
- **Secrets**: Store `FSM_JWT_SECRET` and `FSM_ENCRYPTION_KEY` in AWS Secrets Manager or Parameter Store.

### Environment variables (required in production)

| Variable | Description |
|----------|-------------|
| `SPRING_DATA_MONGODB_URI` | MongoDB connection string |
| `FSM_JWT_SECRET` | JWT signing key (min 32 chars) |
| `FSM_ENCRYPTION_KEY` | Base64-encoded 32-byte AES key (use `CredentialEncryption.generateKey()`) |
| `PORT` | Server port (default 8080; ECS/EB set this automatically) |
| `SPRING_PROFILES_ACTIVE` | Set to `aws` for AWS profile |
| `FSM_CORS_ORIGINS` | Comma-separated frontend URLs (e.g. `https://app.example.com`) |

### Health check

- **Path:** `GET /actuator/health`
- Use this for ALB, ECS, Elastic Beanstalk, or App Runner health checks.

### Docker (ECS / App Runner / ECR)

```bash
# Build
docker build -t fsm:latest .

# Run locally (set env vars)
docker run -p 8080:8080 \
  -e SPRING_DATA_MONGODB_URI=mongodb://host.docker.internal:27017/fsm \
  -e FSM_JWT_SECRET=your-secret-min-32-chars \
  -e FSM_ENCRYPTION_KEY=your-base64-key \
  fsm:latest
```

### AWS deployment options

1. **Amazon ECS (Fargate)** – Push image to ECR, create ECS service with task definition.
2. **AWS App Runner** – Connect to ECR or GitHub; auto-scaling, managed.
3. **Elastic Beanstalk** – Single-container Docker or Java platform.
4. **AWS Lambda** – Use [Spring Cloud Function](https://spring.io/projects/spring-cloud-function) adapter (requires additional setup).
