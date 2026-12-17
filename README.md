# Helpdesk Support Ticket System

## Project Overview

The Helpdesk Support Ticket System is a web-based application developed using Java Spring Boot and MySQL. It helps customers raise support tickets and enables agents and administrators to manage, track, and resolve them efficiently.

## Technologies Used

- Java 17
- Spring Boot
- Spring Security
- Spring Data JPA
- MySQL
- Thymeleaf
- HTML, CSS and JavaScript
- Maven

## Main Features

- User registration and login
- Role-based access for Admin, Agent and Customer
- Customer ticket creation and tracking
- Admin ticket management and agent assignment
- Ticket comments and activity tracking
- Ticket escalation
- SLA policy management and monitoring
- Ticket resolution and status updates
- Admin analytics dashboard
- CSV ticket reports

## Project Structure

```text
Helpdesk-Support-Ticket-System/
├── src/
│   ├── main/
│   │   ├── java/com/helpdesk/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── model/
│   │   │   ├── repository/
│   │   │   └── service/
│   │   └── resources/
│   │       ├── static/
│   │       └── templates/
│   └── test/
├── helpdesk_db.sql
├── pom.xml
├── mvnw
├── mvnw.cmd
├── .gitignore
└── README.md
```

## Requirements

- Java 17 or later
- MySQL Server
- MySQL Workbench (recommended)
- Git

## Database Setup

1. Open MySQL Workbench.
2. Connect to your MySQL server.
3. Open the `helpdesk_db.sql` file.
4. Execute the SQL script to create the database tables and import the exported data.
5. Configure your local database connection in the application's configuration file.

Use your own MySQL username and password. Do not upload database passwords or private credentials to GitHub.

## Run the Application

1. Clone the repository:

```bash
git clone YOUR_GITHUB_REPOSITORY_URL
```

2. Open the project folder.

3. Configure your MySQL connection.

4. Run the application on Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

5. Open your browser and visit:

```text
http://localhost:8080
```

## Run Tests

Execute:

```powershell
.\mvnw.cmd clean test
```

## Database Export

The project includes `helpdesk_db.sql`, containing the exported database structure and data for local setup and testing.

## Internship Task Link

https://www.freeinternships.in/java-full-stack-internship/online-java-internship-free-helpdesk-support-ticket-system-jv-crm-003.php

## Submission Links

- GitHub Repository: https://github.com/preethipattabiraman25-cmyk/Helpdesk-Support-Ticket-System
- YouTube Demonstration: https://www.youtube.com/watch?v=bP6JLU7RfNM


## Developer

Developed as part of the Java Full Stack Internship.
