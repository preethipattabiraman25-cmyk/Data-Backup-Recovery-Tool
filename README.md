# Data Backup & Recovery Tool

## 1. Project Overview

The **Data Backup & Recovery Tool** is a Java-based application developed using Spring Boot and MySQL. It helps users create backups of files and folders, restore backed-up data, verify backup integrity, and manage scheduled backup operations.

The application provides a web-based dashboard and REST APIs to manage backup activities.

## 2. Key Features

- **File Backup:** Create backups of individual files.
- **Folder Backup:** Back up complete folders.
- **Data Recovery:** Restore files from available backups.
- **ZIP Compression:** Compress files and folders using Zip4j.
- **Checksum Verification:** Verify backup integrity using SHA-256.
- **Scheduled Backup:** Automatically execute backups every five minutes.
- **Retry Mechanism:** Retry failed scheduled backup operations.
- **Email Notifications:** Send backup success and failure notifications.
- **Database Backup:** Create MySQL database backups using `mysqldump`.
- **Storage Statistics:** Display storage usage for backup locations.
- **Operation Logs:** Maintain backup and recovery activity logs.
- **Backup History:** View previously completed backup operations.
- **REST API:** Perform backup operations through HTTP endpoints.
- **Scheduler Controls:** Pause and resume scheduled backups.
- **Configuration Management:** Save backup configurations and prevent duplicates.

## 3. Technologies Used

| Technology | Purpose |
|---|---|
| Java 17 | Programming language |
| Spring Boot 4.0.10 | Backend framework |
| Maven | Build management |
| MySQL 8 | Database |
| Spring Data JPA | Database operations |
| Thymeleaf | Frontend templates |
| HTML and CSS | Dashboard interface |
| Zip4j | ZIP compression |
| Apache Commons IO | Folder operations |
| SHA-256 | Backup integrity verification |
| SMTP | Email notifications |
| JUnit 5 | Unit testing |
| VS Code REST Client | API testing |

## 4. Project Requirements

Install the following before running the application:

- Java Development Kit (JDK) 17
- MySQL Server 8
- Git
- Visual Studio Code (recommended)

## 5. Project Setup

### Step 1: Clone the Repository

After uploading this project to GitHub, use:

```bash
git clone <your-repository-url>
```

Open the downloaded project folder in VS Code.

### Step 2: Create the Database

Open MySQL and execute:

```sql
CREATE DATABASE backup_recovery_db;
```

### Step 3: Configure Environment Variables

Configure these environment variables on your computer:

```text
DB_USERNAME
DB_PASSWORD
MAIL_USERNAME
MAIL_PASSWORD
MAIL_RECIPIENT
```

Use your own MySQL and email configuration values. Never upload passwords or secret credentials to GitHub.

### Step 4: Run the Application

Open the project terminal and execute:

```powershell
.\mvnw.cmd spring-boot:run
```

### Step 5: Open the Dashboard

Visit:

http://localhost:8080

## 6. REST API Endpoints

Base URL: `http://localhost:8080`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/backups/manual` | Create a manual file backup |
| POST | `/api/backups/restore` | Restore a backed-up file |
| POST | `/api/backups/configurations` | Save a backup configuration |
| GET | `/api/backups/configurations` | View saved configurations |
| GET | `/api/backups/history` | View backup history |

### Example Request: Manual Backup

```json
{
  "fileName": "notes.txt",
  "storageLocation": "location1"
}
```

### Example Request: Restore

```json
{
  "fileName": "notes.txt",
  "storageLocation": "location1"
}
```

## 7. Scheduled Backup

The application supports automatic scheduled backups.

- Scheduled interval: Every 5 minutes.
- Retry mechanism for failed operations.
- Operation logging.
- Email notifications.
- Dashboard controls to pause and resume scheduling.

## 8. Testing

Run the following command to execute unit tests:

```powershell
.\mvnw.cmd clean test
```

The project unit tests have been executed successfully.

REST API endpoints have also been tested using the VS Code REST Client extension.

## 9. Screenshots

Add your actual project screenshots to a folder named `screenshots`.

Suggested screenshots:

1. Main Dashboard
2. Successful File Backup
3. Folder Backup
4. Backup History
5. REST API Testing
6. Scheduled Backup Logs
7. Database Backup

## 10. Future Enhancements

- Cloud storage integration.
- User authentication and authorization.
- Advanced backup scheduling options.
- Automatic backup cleanup and retention policies.
- Deployment to a cloud hosting platform.

## 11. Author

**Java Full Stack Internship Project**

Project Title: Data Backup & Recovery Tool

Internship Task ID: JV-AT-003

---

**Note:** This project is developed for learning and internship purposes. Cloud deployment and GitHub repository links will be added after completion.
