# Notification Service (`notification-service`)

**Version:** `2.0.0`  
**Group ID:** `co.appointment`

Appointment system notification service responsible for consuming asynchronous events, enriching payload data via gRPC microservices, and dispatching templated email notifications across the Appointment System ecosystem.

---

## Core Capabilities

### 1. Event-Driven Kafka Consumption (`KafkaConsumer`)
* Listens to `${app.kafka.topic.incoming.topic-name}` using manual acknowledgment (`Acknowledgment`) and a custom `filterStrategy`.
* Routes messages based on the `eventType` Kafka header while propagating `X-Correlation-ID` for end-to-end request tracing.
* Handles the following domain events:
  * **`BOOKING_PENDING_CONFIRMATION_EVENT`** — Triggers a pending confirmation notification email.
  * **`BOOKING_CONFIRMED_EVENT`** — Triggers a booking confirmation notification email.
  * **`BOOKING_CANCELLED_EVENT`** — Triggers a booking cancellation notification email including the cancellation reason.
  * **`PASSWORD_RESET_EVENT`** — Triggers a password reset email with a tokenized recovery link.
  * **`VERIFY_EMAIL_EVENT`** — Triggers an account verification email with a tokenized confirmation link.

### 2. Inter-Service Data Enrichment via gRPC
Because incoming Kafka events carry lightweight identifiers (`referenceNo`, `email`, `tokenType`), the service queries upstream microservices via gRPC to hydrate full notification context before rendering templates:
* **Appointment Service (`GrpcAppointmentService`):** Fetches appointment details (`appointmentDate`, time slot, status, `branchId`, `customerId`, and `cancellationReason`) by reference number.
* **Branch Service (`GrpcBranchService`):** Retrieves branch details (branch name, physical address, email, landline, and fax number) to include in appointment emails.
* **Auth Service (`GrpcAuthService`):** Looks up user profiles (full name and email address) by user ID or email, and fetches active verification tokens for authentication workflows.

### 3. Templated Email Dispatch (`AppointmentService` & `AuthNotificationService`)
* Formats HTML email bodies dynamically using externalized templates from `AppConfigProperties` alongside standardized system footers and branch contact blocks.
* **Appointment Notifications:** Sends emails with subject `Appointment - <referenceNo>`, formatting slot windows (`slotStart - slotEnd`, defaulting to `"Any time"` when unspecified) and branch contact details.
* **Authentication Notifications:** Generates deep links to `${app.url}/account/reset-password` and `${app.url}/account/confirm-email` embedded with the user's email and verification token.

### 4. Dead Letter Topic (DLT) Error Handling (`KafkaProducerService`)
* Wraps email dispatch calls (`NotificationDispatcher.sendEmail`) in both `AppointmentService` and `AuthNotificationService` to prevent transient or permanent SMTP failures from blocking consumer offset progression.
* When an exception occurs during email delivery, publishes the original domain event (`AppointmentEvent` or `AuthEvent`), raw consumer record metadata, and exception details to `${app.kafka.topic.incoming.dlt-topic}` via `KafkaUtils.sendDLTEvent` with event type `notificationMailFailed`.
---

## Tech Stack & Dependencies

* **Language:** Java 25
* **Framework:** Spring Boot `4.1.2`
* **Cloud Ecosystem:** Spring Cloud `2025.1.4`
* **Build Tool:** Apache Maven
* **Messaging:** Apache Kafka (`spring-boot-starter-kafka`)
* **RPC / Inter-Service Communication:** gRPC Client (`spring-boot-starter-grpc-client`)
* **Email Delivery:** Spring Mail (`spring-boot-starter-mail`)
* **Configuration Management:** Spring Cloud Config Client (`spring-cloud-starter-config`)
* **Observability:** Spring Boot Actuator (`spring-boot-starter-actuator`) with Kubernetes Liveness & Readiness probes enabled
* **Shared Libraries:** `co.appointment.shared:appointment-system-shared:1.0.0`
* **Code Quality & Formatting:**
  * **Spotless** (`3.10.4`) with Palantir Java Format (`2.102.0`) and POM sorting
  * **Maven Checkstyle** (`3.6.0`) enforced via `za.co:code-format:1.0.0` (`custom_check_style.xml`)

---

## Prerequisites

Before running the application locally, ensure the following are installed and running:

1. **JDK 25** installed and configured on your `PATH`.
2. **Apache Maven 3.9+** (or use the included `./mvnw` wrapper).
3. **Internal Maven Artifacts:** Access to the repository hosting `appointment-system-shared` (`1.0.0`) and `code-format` (`1.0.0`).
4. **Infrastructure Dependencies:**
    * **Spring Cloud Config Server** running at `http://localhost:8888`
    * **Apache Kafka** broker (configured via Config Server)
    * **Upstream gRPC Services:** Appointment, Branch, and Auth services
    * **SMTP Server** (configured via Config Server for `spring-boot-starter-mail`)
---

## Running the Application
```shell
mvn spring-boot:run
```
