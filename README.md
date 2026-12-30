# Schedule Lab

면접과 지원 마감일을 관리하고 매일의 루틴을 체크하는 웹 애플리케이션입니다. 면접을 등록하면 **등록 직후와 면접 전날 오전 9시(한국 시간)**에 알림이 한 건씩 저장됩니다. 알림 내역은 `GET /notifications`에서 조회할 수 있습니다.

일정 저장 직후 Kafka가 멈추면 알림이 누락될 수 있고, 복구 과정에서 메시지를 다시 보내면 알림이 중복될 수 있습니다. 이를 해결하기 위해 **일정과 발행할 이벤트를 함께 저장**하고, 같은 알림을 다시 처리할 때 **동일한 이벤트 ID**를 사용합니다.

[알림 처리 흐름](#알림-처리-흐름) · [로컬 실행](#로컬-실행) · [면접 알림 확인](#면접-알림-확인)

## 주요 기능

| 기능 | 사용 방법 |
| --- | --- |
| 일정 관리 | 일정을 등록하고 유형·기간으로 필터링합니다. 시작일순 정렬, 페이지 이동, 완료 체크와 삭제를 지원합니다. |
| 면접 관리 | 회사명과 면접 일정을 등록합니다. 면접 후에는 API로 회고를 작성하고 조회할 수 있습니다. |
| 오늘의 루틴 | 오늘 유효한 루틴을 체크하고 완료 개수를 확인합니다. 루틴별로 기간을 지정하거나 활성화·비활성화할 수 있습니다. |

루틴 완료 기록은 한국 시간 기준으로 날짜별로 저장합니다. 같은 날 같은 루틴에 완료 요청이 두 번 들어와도 [`(routine_id, completed_date)`](./src/main/java/com/etyproject/schedulelab/routine/repository/DailyRoutineCompletionCommandRepository.java) 유니크 제약으로 한 건만 저장합니다. 다음 날에는 전날 기록을 유지한 채 새 체크리스트를 보여 줍니다.

## 알림 처리 흐름

예를 들어 **12월 30일 오후 2시** 면접을 등록하면 등록 알림을 저장하고 **12월 29일 오전 9시**에 보낼 리마인더를 예약합니다. 알림 서비스는 PostgreSQL에 예약 시각을 저장합니다. Kafka는 일정의 등록·삭제 사실을 전달하고, RabbitMQ는 예약 시간이 된 리마인더의 처리 요청을 전달합니다.

<img width="2200" height="1060" alt="notification-flow" src="https://github.com/user-attachments/assets/9515bc19-2e0e-4924-b91b-85a891446e22" />


### 장애와 중복 처리

| 상황 | 처리 방식 | 확인할 곳 |
| --- | --- | --- |
| 일정 저장 중 트랜잭션 롤백 | 일정과 Outbox 이벤트를 같은 트랜잭션에 저장해 함께 롤백합니다. | [일정 저장](./src/main/java/com/etyproject/schedulelab/schedule/service/ScheduleCommandService.java) |
| Kafka 발행 실패 | 발행기는 직전 작업을 마치고 3초 후에 미발행 이벤트를 최대 20건씩 다시 조회합니다. 전송에 성공한 뒤에만 `published_at`을 기록합니다. | [Outbox 발행기](./src/main/java/com/etyproject/schedulelab/schedule/outbox/ScheduleOutBoxPublisher.java) |
| 알림 서비스의 일시적인 저장 실패 | 재시도 가능한 오류는 1초 간격으로 최대 2회 더 처리합니다. 총 3회 실패하면 원본 이벤트를 해당 토픽의 `-dlt`로 보냅니다. | [Kafka 오류 처리](./notification-service/src/main/java/com/etyproject/notificationservice/notification/config/KafkaErrorHandlerConfig.java) |
| RabbitMQ 중단 또는 라우팅 실패 | 10초 간격으로 예약을 조회합니다. 브로커가 발행을 확인하고 메시지가 반환되지 않은 경우에만 예약에 발행 시각을 기록합니다. | [스케줄러](./notification-service/src/main/java/com/etyproject/notificationservice/notification/scheduler/InterviewReminderScheduler.java) · [발행 결과 확인](./notification-service/src/main/java/com/etyproject/notificationservice/notification/publisher/InterviewReminderPublisher.java) |
| 같은 메시지 재수신 | 등록 알림은 원본 이벤트 ID를 사용합니다. 리마인더는 일정 ID에서 매번 동일한 이벤트 ID를 생성하고 `notifications.event_id`의 유니크 제약으로 중복 저장을 막습니다. | [알림 저장](./notification-service/src/main/java/com/etyproject/notificationservice/notification/service/NotificationCommandService.java) |

브로커가 메시지를 받은 직후 발행기가 종료되면 DB에 발행 시각을 기록하지 못해 같은 메시지를 다시 보낼 수 있습니다. 그래서 **브로커의 발행 확인**과 **소비자의 알림 저장**을 각각 검증합니다. 일정 삭제 이벤트가 먼저 도착한 경우에도 삭제 이력을 확인해 뒤늦게 도착한 등록 이벤트와 리마인더를 건너뜁니다.

## 로컬 실행

JDK 21, Docker Compose, Node.js 22.12 이상과 npm을 준비합니다. 아래 명령은 Windows PowerShell 기준이며, 저장소 루트에서 시작합니다. 두 Spring Boot 애플리케이션은 각각 Gradle Wrapper로 실행합니다.

| 구성 요소 | 기술 | 기본 주소 |
| --- | --- | --- |
| 웹 화면 | React 19, Vite | [localhost:5173](http://localhost:5173) |
| 일정·루틴 API | Java 21, Spring Boot, JPA, QueryDSL | [localhost:8080/schedules](http://localhost:8080/schedules) |
| 알림 API | Spring Boot, Spring Kafka, Spring AMQP | [localhost:8081/notifications](http://localhost:8081/notifications) |
| 인프라 | PostgreSQL, Kafka, RabbitMQ | `5432` · `9092` · `5672` |
| 운영 화면 | RabbitMQ 관리 콘솔, Prometheus | [localhost:15672](http://localhost:15672) · [localhost:9090](http://localhost:9090) |

### 1. 환경 변수와 인프라 준비

저장소를 내려받은 뒤 루트에 `.env` 파일을 만들고 아래 값을 로컬 개발용 값으로 채웁니다. 이미 PostgreSQL 볼륨이 있다면 최초 설정한 비밀번호를 사용합니다.

```dotenv
POSTGRES_PASSWORD=replace_with_local_db_password
RABBITMQ_USERNAME=schedule_lab
RABBITMQ_PASSWORD=replace_with_local_rabbit_password
```

```powershell
docker compose up -d
docker compose exec postgres pg_isready -U schedule_lab -d schedule_lab
```

PostgreSQL이 `accepting connections`를 출력하면 **처음 한 번** 알림용 DB를 만듭니다. [Compose](./compose.yaml)는 일정용 `schedule_lab`만 초기화합니다. 각 서비스가 시작하면 Hibernate가 해당 DB에 테이블을 생성합니다.

```powershell
docker compose exec postgres psql -U schedule_lab -d schedule_lab -c "CREATE DATABASE notification_lab;"
```

### 2. 백엔드 실행

Compose는 `.env`를 읽지만 별도로 실행하는 Gradle 프로세스에는 값이 자동으로 전달되지 않습니다. **두 PowerShell 창에서 각각** 루트로 이동한 뒤 아래 코드를 실행합니다.

```powershell
Get-Content .env | ForEach-Object {
    if ($_ -match '^(POSTGRES_PASSWORD|RABBITMQ_USERNAME|RABBITMQ_PASSWORD)=(.+)$') {
        Set-Item -Path "Env:$($Matches[1])" -Value $Matches[2]
    }
}
```

첫 번째 창에서 일정 서비스를 실행합니다.

```powershell
.\gradlew.bat bootRun
```

두 번째 창에서 알림 서비스를 실행합니다.

```powershell
cd notification-service
.\gradlew.bat bootRun
```

### 3. 프론트엔드 실행

세 번째 창에서 아래 명령을 실행하고 [내 일정 관리](http://localhost:5173)를 엽니다. Vite가 `/schedules`와 `/routines` 요청을 일정 서비스로 전달합니다.

```powershell
cd frontend
npm ci
npm run dev
```

## 면접 알림 확인

전날 오전 9시가 이미 지난 **오늘 날짜**로 면접을 등록하면 기다리는 시간을 줄일 수 있습니다. 두 서비스가 실행된 상태에서 새 PowerShell 창을 열고 아래 예제를 실행합니다.

```powershell
$body = @{
    type = 'INTERVIEW'
    title = '백엔드 1차 면접'
    companyName = '테스트 회사'
    startDate = [TimeZoneInfo]::ConvertTimeBySystemTimeZoneId([DateTime]::UtcNow, 'Korea Standard Time').ToString('yyyy-MM-dd')
} | ConvertTo-Json

$schedule = Invoke-RestMethod -Method Post -Uri 'http://localhost:8080/schedules' `
    -ContentType 'application/json; charset=utf-8' -Body ([Text.Encoding]::UTF8.GetBytes($body))

$schedule.id
```

Outbox 발행과 리마인더 처리가 끝날 때까지 잠시 기다린 뒤 아래 명령으로 같은 일정 ID의 알림을 확인합니다.

```powershell
$alerts = Invoke-RestMethod 'http://localhost:8081/notifications?size=100'
$alerts.content | Where-Object { $_.scheduleId -eq $schedule.id } | Select-Object message, createdAt
```

정상 처리되면 **면접 등록 알림 1건과 리마인더 1건**이 조회됩니다. 화면에서 해당 면접을 삭제하면 삭제 이벤트 처리 후 두 알림 모두 조회 목록에서 사라집니다.

### 알림이 보이지 않을 때

저장소 루트에서 아래 쿼리를 실행합니다. 첫 번째 쿼리는 Kafka 발행 상태를, 두 번째 쿼리는 예약 시각과 RabbitMQ 발행 상태를 보여 줍니다.

```powershell
docker compose exec postgres psql -U schedule_lab -d schedule_lab -c "SELECT topic, published_at FROM schedule_outbox_events WHERE schedule_id = '$($schedule.id)';"
docker compose exec postgres psql -U schedule_lab -d notification_lab -c "SELECT reminder_at, published_at FROM interview_reminders WHERE schedule_id = '$($schedule.id)';"
```

- Outbox의 `published_at`이 비어 있으면 일정 서비스의 Kafka 전송 로그를 확인합니다.
- 예약 행이 없으면 알림 서비스의 Kafka 소비 로그와 `schedule.created-dlt`를 확인합니다.
- 예약 시각이 지났는데 예약의 `published_at`이 비어 있으면 RabbitMQ 연결과 `interview.reminder` 큐를 확인합니다. 발행 시각이 기록됐다면 소비자 로그와 `notifications` 테이블을 확인합니다.
