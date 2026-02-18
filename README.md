# LMS Microservicios — Guía Completa

## Arquitectura del sistema

```
┌──────────────┐   REST (sync)    ┌──────────────┐
│  user-service│◄─────────────────│              │
│   :8081      │                  │  enrollment  │
└──────────────┘                  │  -service    │
                                  │   :8083      │
┌──────────────┐   REST (sync)    │              │
│ course-service◄─────────────────│              │
│   :8082      │                  └──────┬───────┘
└──────────────┘                         │
                                         │ Kafka (async)
                                         ▼
┌──────────────┐   Kafka          ┌──────────────────────┐
│  payment-    │─────────────────►│   lms.payment.events │
│  service     │                  └──────┬───────────────-┘
│   :8084      │                         │
└──────────────┘            ┌────────────┴────────────┐
                             ▼                         ▼
                    ┌────────────────┐    ┌────────────────────┐
                    │ enrollment-svc │    │ notification-svc   │
                    │ (actualiza BD) │    │   :8085            │
                    └────────────────┘    └────────────────────┘
```

---

## Paso 1 — Levantar infraestructura con Docker Compose

```bash
# Desde la raíz del proyecto
docker-compose up -d

# Verificar que todo esté corriendo
docker ps
```

Servicios que se levantan:
- **Zookeeper** en puerto 2181
- **Kafka** en puerto 9092
- **userdb** (PostgreSQL) en puerto 5440
- **coursedb** (PostgreSQL) en puerto 5441
- **enrollmentdb** (PostgreSQL) en puerto 5442
- **paymentdb** (PostgreSQL) en puerto 5443
- **notificationdb** (PostgreSQL) en puerto 5444

---

## Paso 2 — Compilar cada microservicio

Dentro de cada carpeta de microservicio:

```bash
cd user-service && mvn clean package -DskipTests
cd ../course-service && mvn clean package -DskipTests
cd ../enrollment-service && mvn clean package -DskipTests
cd ../payment-service && mvn clean package -DskipTests
cd ../notification-service && mvn clean package -DskipTests
```

---

## Paso 3 — Ejecutar los microservicios

Abre **5 terminales** y ejecuta uno en cada una:

```bash
# Terminal 1
cd user-service && mvn spring-boot:run

# Terminal 2
cd course-service && mvn spring-boot:run

# Terminal 3
cd enrollment-service && mvn spring-boot:run

# Terminal 4
cd payment-service && mvn spring-boot:run

# Terminal 5
cd notification-service && mvn spring-boot:run
```

---

## Paso 4 — Flujo end-to-end con Postman

### 4.1 Crear usuario
```http
POST http://localhost:8081/users
Content-Type: application/json

{
  "fullName": "Juan Perez",
  "email": "juan@example.com"
}
```
Guarda el `id` del usuario (ej: `1`).

---

### 4.2 Crear curso
```http
POST http://localhost:8082/courses
Content-Type: application/json

{
  "title": "Spring Boot con Microservicios",
  "description": "Curso completo de arquitectura de microservicios"
}
```
Guarda el `id` del curso (ej: `1`).

---

### 4.3 Publicar curso ⚠️ OBLIGATORIO
El enrollment-service valida que el curso esté publicado.
```http
POST http://localhost:8082/courses/1/publish
```

---

### 4.4 Crear matrícula
Aquí ocurre la comunicación síncrona (RestTemplate):
1. enrollment-service valida el usuario en user-service
2. enrollment-service valida que el curso esté publicado en course-service
3. Crea la matrícula en PENDING_PAYMENT
4. Publica `EnrollmentCreatedEvent` en Kafka → notification-service recibe y guarda la notificación

```http
POST http://localhost:8083/enrollments
Content-Type: application/json

{
  "userId": 1,
  "courseId": 1
}
```
Guarda el `id` de la matrícula (ej: `1`).

---

### 4.5 Registrar pago APROBADO
```http
POST http://localhost:8084/payments
Content-Type: application/json

{
  "enrollmentId": 1,
  "userId": 1,
  "amount": 150.00,
  "status": "APPROVED"
}
```

Esto desencadena:
1. payment-service publica `PaymentApprovedEvent` en `lms.payment.events`
2. enrollment-service consume el evento → actualiza matrícula a `CONFIRMED`
3. enrollment-service publica `EnrollmentUpdatedEvent`
4. notification-service consume ambos eventos → guarda 2 notificaciones

---

### 4.6 Simular pago RECHAZADO (opcional)
```http
POST http://localhost:8084/payments
Content-Type: application/json

{
  "enrollmentId": 1,
  "userId": 1,
  "amount": 150.00,
  "status": "REJECTED"
}
```
La matrícula pasaría a `CANCELLED`.

---

### 4.7 Verificar estados finales

```http
# Ver matrícula (debe estar CONFIRMED)
GET http://localhost:8083/enrollments/1

# Ver matrículas del usuario
GET http://localhost:8083/enrollments?userId=1

# Ver pago
GET http://localhost:8084/payments/1

# Ver todos los usuarios
GET http://localhost:8081/users

# Ver todos los cursos
GET http://localhost:8082/courses
```

---

## Estructura del proyecto

```
lms-microservices/
├── docker-compose.yml
├── user-service/          → Puerto 8081
│   └── src/main/java/com/lms/userservice/
│       ├── model/User.java
│       ├── dto/UserDto.java
│       ├── repository/UserRepository.java
│       ├── service/UserService.java
│       └── controller/UserController.java
│
├── course-service/        → Puerto 8082
│   └── src/main/java/com/lms/courseservice/
│       ├── model/Course.java
│       ├── dto/CourseDto.java, CoursePublishedEvent.java
│       ├── repository/CourseRepository.java
│       ├── service/CourseService.java           ← Publica Kafka
│       └── controller/CourseController.java
│
├── enrollment-service/    → Puerto 8083
│   └── src/main/java/com/lms/enrollmentservice/
│       ├── model/Enrollment.java
│       ├── dto/EnrollmentDto.java, EnrollmentCreatedEvent.java,
│       │       EnrollmentUpdatedEvent.java, PaymentEvent.java
│       ├── repository/EnrollmentRepository.java
│       ├── client/RestTemplateConfig.java       ← Bean RestTemplate
│       │         UserServiceClient.java         ← REST a user-service
│       │         CourseServiceClient.java       ← REST a course-service
│       ├── kafka/PaymentEventConsumer.java      ← Consume lms.payment.events
│       │         KafkaConsumerConfig.java
│       ├── service/EnrollmentService.java       ← Publica Kafka
│       └── controller/EnrollmentController.java
│
├── payment-service/       → Puerto 8084
│   └── src/main/java/com/lms/paymentservice/
│       ├── model/Payment.java
│       ├── dto/PaymentDto.java, PaymentEvent.java
│       ├── repository/PaymentRepository.java
│       ├── service/PaymentService.java          ← Publica Kafka
│       └── controller/PaymentController.java
│
└── notification-service/  → Puerto 8085
    └── src/main/java/com/lms/notificationservice/
        ├── model/Notification.java
        ├── repository/NotificationRepository.java
        └── kafka/NotificationKafkaConsumer.java ← Consume 2 topics
```

---

## Topics Kafka

| Topic | Productor | Consumidores |
|---|---|---|
| `lms.enrollment.events` | enrollment-service | notification-service |
| `lms.payment.events` | payment-service | enrollment-service, notification-service |
| `lms.course.events` | course-service | (opcional) notification-service |

---

## Puertos de referencia rápida

| Servicio | Puerto |
|---|---|
| user-service | 8081 |
| course-service | 8082 |
| enrollment-service | 8083 |
| payment-service | 8084 |
| notification-service | 8085 |
| Kafka | 9092 |
| userdb (PostgreSQL) | 5432 |
| coursedb (PostgreSQL) | 5433 |
| enrollmentdb (PostgreSQL) | 5434 |
| paymentdb (PostgreSQL) | 5435 |
| notificationdb (PostgreSQL) | 5436 |

---

## Solución de problemas comunes

**Error: "Usuario no válido"**
→ Asegúrate de que user-service esté corriendo en el puerto 8081.

**Error: "El curso no está publicado"**
→ Debes llamar `POST /courses/{id}/publish` antes de crear la matrícula.

**Kafka no conecta**
→ Verifica que el docker-compose esté corriendo con `docker ps`. Espera 20-30 segundos tras levantar Kafka antes de iniciar los servicios.

**Error de deserialización Kafka**
→ Las propiedades `spring.json.trusted.packages: "*"` en application.yml resuelven este problema.
