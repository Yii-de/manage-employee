# 🏢 Employee Management Microservices System

Hệ thống Quản lý Nhân viên và Phòng ban được thiết kế theo kiến trúc **Microservices (Event-Driven & RESTful APIs)** chuẩn doanh nghiệp, tích hợp Service Discovery, Config Server tập trung, API Gateway, cùng với Apache Kafka để đồng bộ dữ liệu asynchronously.

---

## 📐 1. Sơ đồ Kiến trúc (Architecture Overview)

```mermaid
flowchart TD
    Client[📱 Client / Frontend] -->|HTTP Requests :8080| Gateway[🚪 API Gateway :8080]

    subgraph Service Infrastructure
        Eureka[🔍 Discovery Service - Eureka :8761]
        Config[⚙️ Config Server :8888]
    end

    Gateway -->|Service Discovery| Eureka
    Gateway -->|Route /api/departments/**| DeptService[🏢 Department Service :8081]
    Gateway -->|Route /api/employees/**| EmpService[👤 Employee Service :8082]
    Gateway -->|Route /api/notifications/**| NotifService[🔔 Notification Service :8083]

    DeptService -->|Fetch Config| Config
    EmpService -->|Fetch Config| Config
    NotifService -->|Fetch Config| Config

    subgraph Synchronous Communication
        EmpService -.->|OpenFeign Client| DeptService
    end

    subgraph Event-Driven Architecture (Kafka Broker)
        Kafka((⚡ Apache Kafka :9092))
        DeptService -->|Publish 'department-events'| Kafka
        Kafka -->|Consume & Cache| EmpService
        EmpService -->|Publish 'employee-events'| Kafka
        Kafka -->|Consume & Notify| NotifService
    end

    subgraph Database Layer
        DeptService --> MySQL_Dept[(🗄️ department_db)]
        EmpService --> MySQL_Emp[(🗄️ employee_db + Local Cache)]
        NotifService --> MySQL_Notif[(🗄️ notification_db)]
    end
```

---

## 🛠️ 2. Công nghệ & Thư viện (Tech Stack)

| Hạng mục | Công nghệ sử dụng |
|---|---|
| **Core Framework** | Java 17, Spring Boot 3.x / 4.x, Spring Cloud (2025.x / 2023.x) |
| **Service Discovery** | Netflix Eureka (`discovery-service`) |
| **Centralized Config** | Spring Cloud Config Server (`config-server`) |
| **API Gateway** | Spring Cloud Gateway (`api-gateway`) |
| **Inter-Service Communication** | Spring Cloud OpenFeign (Sync REST), Apache Kafka (Async Event-Driven) |
| **Database & ORM** | MySQL 8.0, Spring Data JPA / Hibernate |
| **Mapping & Tooling** | MapStruct, Lombok, Jakarta Validation (`@Valid`) |
| **Build & Containerization** | Gradle 8.x, Multi-stage Dockerfile, Docker Compose |
| **CI/CD Pipeline** | GitHub Actions (GHCR & Auto-Deployment SSH) |

---

## ⚙️ 3. Danh sách Microservices & Port Mapping

| Service Name | Port | Mô tả chức năng |
|---|---|---|
| **`api-gateway`** | `8080` | Cổng tiếp nhận request duy nhất, Router & Cân bằng tải |
| **`config-server`** | `8888` | Quản lý cấu hình tập trung cho toàn hệ thống |
| **`discovery-service`** | `8761` | Eureka Registry Server theo dõi và phát hiện dịch vụ |
| **`department-service`** | `8081` | Quản lý phòng ban, phát sự kiện Kafka `department-events` |
| **`employee-service`** | `8082` | Quản lý nhân viên, Feign Client, cập nhật Local Cache qua Kafka |
| **`notification-service`** | `8083` | Lắng nghe `employee-events` để tự động tạo thông báo chào mừng |
| **`mysql-db`** | `3306` | MySQL Container (`employee_db`, `department_db`, `notification_db`) |
| **`kafka`** | `9092` / `29092` | Kafka Broker (KRaft Mode - Không cần Zookeeper) |

---

## 📡 4. Luồng xử lý dữ liệu (Event Flow & CQRS Sync)

### 🔴 Luồng 1: Đồng bộ Phòng ban (Department Event Flow)
1. Khi **`department-service`** tạo/sửa/xóa phòng ban, một sự kiện `DepartmentEvent` (`CREATED`, `UPDATED`, `DELETED`) được đẩy lên Kafka topic `department-events`.
2. **`employee-service`** lắng nghe sự kiện này và tự động cập nhật vào bảng **`DepartmentCache`** local.
3. Khi truy vấn nhân viên, `employee-service` đọc trực tiếp thông tin phòng ban từ Cache Local giúp **giảm thiểu độ trễ (latency)**. Nếu cache miss, hệ thống tự động fallback qua **OpenFeign Client** để bù đắp dữ liệu.

### 🟢 Luồng 2: Thông báo Nhân viên mới (Notification Event Flow)
1. Khi tạo thành công nhân viên mới tại **`employee-service`**, một sự kiện `EmployeeEvent` (`CREATED`) được gửi tới Kafka topic `employee-events`.
2. **`notification-service`** nhận sự kiện, tự động sinh thông báo chào mừng (`WELCOME_EMAIL`) và lưu nhật ký vào `notification_db`.

---

## 🚀 5. Hướng dẫn Khởi chạy (Getting Started)

### Yêu cầu môi trường
* **Java**: JDK 17 trở lên
* **Docker & Docker Compose**: Đã cài đặt và đang chạy
* **Gradle**: Đã tích hợp qua `./gradlew`

---

### Cách 1: Khởi chạy toàn bộ hệ thống bằng Docker Compose (Khuyên dùng)

```bash
# 1. Clone repository
git clone https://github.com/Yii-de/manage-employee.git
cd employee-management-microservices

# 2. Build & chạy tất cả các containers
docker-compose up -d --build

# 3. Kiểm tra trạng thái các container
docker-compose ps
```

Sau khi các dịch vụ khởi chạy hoàn tất:
* **Eureka Dashboard**: [http://localhost:8761](http://localhost:8761)
* **API Gateway Entrypoint**: [http://localhost:8080](http://localhost:8080)
* **Config Server**: [http://localhost:8888/department-service/default](http://localhost:8888/department-service/default)

---

### Cách 2: Khởi chạy từng Service thủ công (Local Development)

#### Bước 1: Khởi chạy Infrastructure Services (Database & Kafka)
```bash
docker-compose up -d mysql-db kafka
```

#### Bước 2: Chạy Core Microservices theo thứ tự
```bash
# 1. Discovery Service (Chờ chạy xong trên cổng 8761)
./gradlew :discovery-service:bootRun

# 2. Config Server (Chờ chạy xong trên cổng 8888)
./gradlew :config-server:bootRun

# 3. Chạy các Business Services
./gradlew :department-service:bootRun
./gradlew :employee-service:bootRun
./gradlew :notification-service:bootRun

# 4. API Gateway
./gradlew :api-gateway:bootRun
```

---

## 📌 6. Danh sách REST APIs tiêu biểu (Routing qua Gateway :8080)

### 🏢 Quản lý Phòng ban (`/api/departments`)
| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/departments` | Tạo phòng ban mới |
| `GET` | `/api/departments` | Lấy danh sách tất cả phòng ban |
| `GET` | `/api/departments/{id}` | Lấy chi tiết phòng ban theo ID |
| `GET` | `/api/departments/name/{name}` | Lấy chi tiết phòng ban theo tên |
| `PUT` | `/api/departments/{id}` | Cập nhật thông tin phòng ban |
| `DELETE` | `/api/departments/{id}` | Xóa phòng ban |

### 👤 Quản lý Nhân viên (`/api/employees`)
| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/employees` | Tạo nhân viên mới |
| `GET` | `/api/employees` | Lấy danh sách nhân viên kèm thông tin phòng ban |
| `GET` | `/api/employees/{id}` | Lấy chi tiết nhân viên theo ID |
| `PUT` | `/api/employees/{id}` | Cập nhật thông tin nhân viên |
| `DELETE` | `/api/employees/{id}` | Xóa nhân viên |

### 🔔 Dịch vụ Thông báo (`/api/notifications`)
| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/notifications` | Lấy danh sách nhật ký thông báo |
| `GET` | `/api/notifications/{id}` | Xem chi tiết thông báo |
| `GET` | `/api/notifications/recipient/{email}` | Lấy thông báo theo email người nhận |

---

## 📁 7. Cấu trúc Thư mục Dự án

```text
employee-management-microservices/
├── api-gateway/            # Spring Cloud Gateway Service
├── config-server/          # Spring Cloud Config Server Service
├── department-service/     # Microservice Quản lý Phòng ban
├── discovery-service/      # Netflix Eureka Discovery Server
├── employee-service/       # Microservice Quản lý Nhân viên
├── notification-service/   # Microservice Dịch vụ Thông báo
├── docker-compose.yaml     # File Docker Compose orchestration toàn hệ thống
├── build.gradle            # Root Gradle config
├── settings.gradle         # Gradle multi-project include settings
└── README.md               # Tài liệu hướng dẫn dự án
```

---

## 📄 License
Project này được phát hành dưới bản quyền MIT License.
