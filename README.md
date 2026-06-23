# FirstClub Membership Service

Backend service for **FirstClub** — *Groceries you don't have to second guess.*

Manages membership plans, loyalty tiers, benefit evaluation, and subscription lifecycle for FirstClub's clean-label grocery delivery platform.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 25 |
| Framework | Spring Boot 4.1.0 |
| Web | Spring MVC (`spring-boot-starter-webmvc`) |
| Persistence | Spring Data JPA + Hibernate |
| Database | H2 (in-memory, `create-drop`) |
| Boilerplate | Lombok |
| Validation | Jakarta Bean Validation (`spring-boot-starter-validation`) |
| Build | Maven |

---

## Running the Service

```bash
./mvnw spring-boot:run
```

The service starts on **http://localhost:8080**.

Database is seeded automatically on startup with plans, tiers, and benefits.

### H2 Console

Browse the in-memory database at **http://localhost:8080/h2-console**

| Field | Value |
|---|---|
| JDBC URL | `jdbc:h2:mem:membershipdb` |
| Username | `sa` |
| Password | _(leave blank)_ |

---

## Running Tests

```bash
./mvnw test
```

16 tests across unit, integration, and concurrency suites.

---

## Domain Model

### Membership Plans

A plan defines **billing period and price**. Users subscribe to a plan.

| Plan | Price | Duration |
|---|---|---|
| MONTHLY | ₹149 | 30 days |
| QUARTERLY | ₹399 | 90 days |
| YEARLY | ₹1,199 | 365 days |

### Membership Tiers

A tier defines the **benefit level** a subscriber receives. Tiers are earned based on purchase behaviour.

| Tier | Display Order | Upgrade Criteria |
|---|---|---|
| SILVER | 1 | ≥ 1 order |
| GOLD | 2 | ≥ 4 orders **or** ≥ ₹2,500 total spend |
| PLATINUM | 3 | ≥ 8 orders **or** ≥ ₹5,000 total spend **or** `FOUNDING_MEMBER` cohort |

### Benefits per Tier

**SILVER**
- Free delivery on orders ≥ ₹499

**GOLD**
- Free delivery on orders ≥ ₹299
- 5% discount on `DAIRY_EGGS`, `ORGANIC`, `FRESH_PRODUCE`
- Coupon `FC5FRESH` — ₹50 off orders ≥ ₹299

**PLATINUM**
- Free delivery on all orders (no minimum)
- 10% discount on `DAIRY_EGGS`, `ORGANIC`, `FRESH_PRODUCE`, `STAPLES`, `BEVERAGES`
- Early access to new products
- Priority customer support (2-hour resolution SLA)
- Coupon `FCPLAT10` — ₹100 off orders ≥ ₹999
- Coupon `FCFRESH` — complimentary fresh produce box (`FRESH_PRODUCE` category)

---

## Project Structure

```
src/main/java/in/co/firstclub/membership_service/
├── config/
│   ├── DataInitializer.java        # Seeds plans, tiers, benefits on startup
│   └── TransactionConfig.java      # TransactionTemplate bean
├── controller/
│   ├── MembershipPlanController.java
│   ├── MembershipTierController.java
│   └── MembershipSubscriptionController.java
├── dto/
│   ├── request/
│   │   ├── SubscribeRequest.java
│   │   ├── TierChangeRequest.java
│   │   └── EligibilityCheckRequest.java
│   └── response/
│       ├── MembershipPlanResponse.java
│       ├── MembershipTierResponse.java
│       ├── BenefitResponse.java
│       ├── BenefitCriteriaResponse.java
│       ├── UserMembershipResponse.java
│       └── BenefitsCheckResponse.java
├── entity/
│   ├── BaseEntity.java             # @MappedSuperclass: id, createdAt, updatedAt, version
│   ├── MembershipPlan.java
│   ├── MembershipTier.java
│   ├── TierBenefit.java
│   ├── TierCriteria.java
│   ├── BenefitCriteria.java
│   └── UserMembership.java
├── enums/
│   ├── PlanType.java               # MONTHLY, QUARTERLY, YEARLY
│   ├── TierName.java               # SILVER, GOLD, PLATINUM
│   ├── MembershipStatus.java       # ACTIVE, CANCELLED, EXPIRED, PENDING
│   ├── BenefitType.java            # FREE_DELIVERY, DISCOUNT_PERCENT, EARLY_ACCESS, PRIORITY_SUPPORT, EXCLUSIVE_COUPON
│   ├── CriteriaType.java           # ORDER_COUNT, ORDER_VALUE, COHORT_MEMBERSHIP
│   └── BenefitCriteriaType.java    # PRODUCT_CATEGORY, MIN_ORDER_VALUE
├── exception/
│   ├── MembershipException.java
│   ├── AlreadySubscribedException.java
│   ├── SubscriptionNotFoundException.java
│   ├── InvalidTierTransitionException.java
│   └── GlobalExceptionHandler.java
├── repository/
│   ├── MembershipPlanRepository.java
│   ├── MembershipTierRepository.java
│   ├── TierBenefitRepository.java
│   ├── TierCriteriaRepository.java
│   ├── BenefitCriteriaRepository.java
│   └── UserMembershipRepository.java
└── service/
    ├── strategy/
    │   ├── TierEvaluationStrategy.java   # Interface
    │   ├── OrderCountStrategy.java
    │   ├── OrderValueStrategy.java
    │   └── CohortStrategy.java
    ├── TierEligibilityService.java
    ├── MembershipPlanService.java
    ├── MembershipTierService.java
    ├── MembershipSubscriptionService.java
    └── BenefitService.java
```

---

## API Reference

Base URL: `http://localhost:8080`

All error responses follow a consistent shape:
```json
{
  "timestamp": "2026-06-24T02:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "No active subscription found for user: user-123"
}
```

---

### Plans — `/api/v1/plans`

#### `GET /api/v1/plans`
Returns all active membership plans.

**Response `200 OK`**
```json
[
  {
    "id": "uuid",
    "name": "MONTHLY",
    "price": 149.00,
    "durationInDays": 30,
    "description": "Monthly — try FirstClub, cancel anytime",
    "active": true
  }
]
```

---

#### `GET /api/v1/plans/{planId}`
Returns a single plan by ID.

| Parameter | Type | Description |
|---|---|---|
| `planId` | UUID (path) | Plan identifier |

**Response `200 OK`** — same shape as single item above.
**Response `404`** — plan not found.

---

### Tiers — `/api/v1/tiers`

#### `GET /api/v1/tiers`
Returns all active tiers ordered by display order (SILVER → GOLD → PLATINUM), each with their full benefit list.

**Response `200 OK`**
```json
[
  {
    "id": "uuid",
    "name": "SILVER",
    "displayOrder": 1,
    "description": "Start fresh — clean groceries delivered to your door",
    "active": true,
    "benefits": [
      {
        "benefitType": "FREE_DELIVERY",
        "benefitValue": "true",
        "description": "Free delivery on orders above ₹499",
        "applicableTo": [
          { "criteriaType": "MIN_ORDER_VALUE", "threshold": 499, "categoryName": null }
        ]
      }
    ]
  }
]
```

---

#### `GET /api/v1/tiers/{tierId}`
Returns a single tier by ID with benefits.

| Parameter | Type | Description |
|---|---|---|
| `tierId` | UUID (path) | Tier identifier |

**Response `404`** — tier not found.

---

#### `GET /api/v1/tiers/{tierId}/benefits`
Returns only the benefits list for a tier.

**Response `200 OK`** — array of `BenefitResponse` objects (same shape as the `benefits` array above).

---

### Subscriptions — `/api/v1/subscriptions`

#### `POST /api/v1/subscriptions`
Subscribe a user to a plan and tier.

**Request body**
```json
{
  "userId": "user-123",
  "planId": "uuid-of-plan",
  "tierId": "uuid-of-tier"
}
```

| Field | Required | Validation |
|---|---|---|
| `userId` | Yes | non-blank string |
| `planId` | Yes | valid UUID |
| `tierId` | Yes | valid UUID |

**Response `201 Created`**
```json
{
  "id": "uuid",
  "userId": "user-123",
  "tierId": "uuid",
  "planName": "MONTHLY",
  "tierName": "SILVER",
  "status": "ACTIVE",
  "startDate": "2026-06-24T00:00:00",
  "endDate": "2026-07-24T00:00:00",
  "daysRemaining": 30,
  "autoRenewal": false
}
```

**Response `409 Conflict`** — user already has an active subscription.
**Response `400`** — validation errors.

---

#### `GET /api/v1/subscriptions/user/{userId}`
Returns the active subscription for a user.

| Parameter | Type | Description |
|---|---|---|
| `userId` | String (path) | User identifier |

**Response `200 OK`** — `UserMembershipResponse` (same shape as subscribe response).
**Response `404`** — no active subscription found.

---

#### `GET /api/v1/subscriptions/user/{userId}/benefits`
Returns the full benefit breakdown for a user's active tier.

**Response `200 OK`**
```json
{
  "userId": "user-123",
  "tierName": "GOLD",
  "hasFreeDelivery": true,
  "discountPercent": 5,
  "hasEarlyAccess": false,
  "hasPrioritySupport": false,
  "exclusiveCoupons": ["FC5FRESH"],
  "benefits": [
    {
      "benefitType": "DISCOUNT_PERCENT",
      "benefitValue": "5",
      "description": "Extra 5% off on dairy & eggs, organic, and fresh produce",
      "applicableTo": [
        { "criteriaType": "PRODUCT_CATEGORY", "threshold": null, "categoryName": "DAIRY_EGGS" },
        { "criteriaType": "PRODUCT_CATEGORY", "threshold": null, "categoryName": "ORGANIC" },
        { "criteriaType": "PRODUCT_CATEGORY", "threshold": null, "categoryName": "FRESH_PRODUCE" }
      ]
    }
  ]
}
```

**Response `404`** — no active subscription.

---

#### `PUT /api/v1/subscriptions/{subscriptionId}/upgrade`
Upgrade a subscription to a higher tier.

| Parameter | Type | Description |
|---|---|---|
| `subscriptionId` | UUID (path) | Subscription identifier |

**Request body**
```json
{ "targetTierId": "uuid-of-higher-tier" }
```

**Response `200 OK`** — updated `UserMembershipResponse`.
**Response `400`** — invalid tier transition (e.g. target is same or lower tier).
**Response `404`** — subscription not found.

---

#### `PUT /api/v1/subscriptions/{subscriptionId}/downgrade`
Downgrade a subscription to a lower tier.

Same shape as upgrade. Returns `400` if target is the same or higher tier.

---

#### `PUT /api/v1/subscriptions/{subscriptionId}/cancel`
Cancel an active subscription.

**Response `204 No Content`**
**Response `404`** — subscription not found.

---

#### `POST /api/v1/subscriptions/user/{userId}/evaluate-tier`
Evaluate a user's purchase history against tier criteria and auto-promote to the highest eligible tier.

| Parameter | Type | Description |
|---|---|---|
| `userId` | String (path) | User identifier |

**Request body**
```json
{
  "orderCount": 5,
  "totalOrderValue": 3200.00,
  "cohortNames": ["FOUNDING_MEMBER"]
}
```

**Response `200 OK`** — updated `UserMembershipResponse` (tier may be unchanged if already at highest eligible tier).
**Response `404`** — no active subscription.

---

## Concurrency & Consistency

- **Optimistic locking** — `@Version` on `UserMembership` (via `BaseEntity`) prevents concurrent tier changes from silently overwriting each other.
- **Subscribe race condition** — a per-userId `ReentrantLock` combined with `TransactionTemplate` ensures the DB commit happens inside the lock, closing the INSERT-gap that `@Transactional` alone cannot prevent.

## Service Layering Rules

Each service owns exactly one set of repositories. Cross-domain data access goes through the owning service, never through a foreign repository.

| Service | Owns |
|---|---|
| `MembershipPlanService` | `MembershipPlanRepository` |
| `MembershipTierService` | `MembershipTierRepository`, `TierBenefitRepository` |
| `MembershipSubscriptionService` | `UserMembershipRepository` |
| `BenefitService` | _(pure aggregator — no own repo)_ |

## Tier Evaluation Strategy Pattern

Tier eligibility uses the **Strategy pattern**. Each `CriteriaType` maps to a `TierEvaluationStrategy` implementation. Adding a new criteria type requires only a new `@Component` class — no changes to existing logic.

| Strategy | CriteriaType | Logic |
|---|---|---|
| `OrderCountStrategy` | `ORDER_COUNT` | `orderCount >= threshold` |
| `OrderValueStrategy` | `ORDER_VALUE` | `totalOrderValue >= threshold` |
| `CohortStrategy` | `COHORT_MEMBERSHIP` | `cohortNames.contains(cohortName)` |

Tier criteria within a tier use **OR logic** — a user qualifies if they meet any one criterion.
