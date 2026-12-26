# Smart Banking Application

Smart Banking is a web-based banking application developed using Java and Spring Boot. It allows users to create accounts, securely log in, check account balances, deposit money, withdraw money, and view transaction history.

The application provides a simple and user-friendly interface with secure authentication and database management.

## Technologies Used

### Backend
- Java 17
- Spring Boot
- Spring Security
- Spring Data JPA
- Hibernate
- Gradle

### Frontend
- HTML
- CSS
- JavaScript
- Vue.js
- Bootstrap 5

### Database
- PostgreSQL

##  Features

- **User Registration:** New users can create a banking account.
- **User Login:** Secure authentication using Spring Security.
- **Session Management:** Maintains user sessions after successful login.
- **Check Balance:** Users can view their current account balance.
- **Deposit Money:** Users can deposit money into their accounts.
- **Withdraw Money:** Users can withdraw money from their accounts.
- **Transaction History:** Users can view their previous banking transactions.
- **Multi-language Support:** Supports language selection through the translation feature.
- **Secure Access:** Protects account-related operations from unauthorized access.

##  Application Architecture

The application follows a layered architecture:

1. **Frontend Layer:** Provides the user interface using Vue.js, HTML, CSS and Bootstrap.
2. **Controller Layer:** Handles HTTP requests and responses.
3. **Service Layer:** Contains the banking business logic.
4. **Repository Layer:** Handles database operations using Spring Data JPA.
5. **Database Layer:** PostgreSQL stores user, account and transaction information.

##  Prerequisites

Make sure you have installed:

- Java JDK 17
- PostgreSQL
- Gradle (or use the included Gradle Wrapper)
- IntelliJ IDEA / Eclipse / VS Code
- Web Browser

##  Installation and Setup

**Step 1: Clone the Repository**

```bash
git clone https://github.com/darshansgr/Banking-Application
```

**Step 2: Navigate to the Project Directory**

```bash
cd BankingApplication
```

**Step 3: Configure PostgreSQL**

Create a database:

```sql
CREATE DATABASE banking_db;
```

Update your database username, password and connection details in `application.properties`.

**Step 4: Run the Application**

Using Gradle:

```bash
./gradlew bootRun
```

On Windows:

```bash
gradlew.bat bootRun
```

**Step 5: Open the Application**

Open your browser and navigate to:

```text
http://localhost:8081
```

##  Security

- Spring Security for authentication and authorization.
- Password encryption using BCrypt.
- Session-based authentication.
- Protected account-related endpoints.
- Role-based access control.

##  Project Objective

The main objective of this project is to understand and implement real-world banking operations using Java and Spring Boot while learning backend development, database connectivity, authentication, session management and frontend integration.

##  Developer

**Darshan**

Java | Spring Boot | PostgreSQL | Vue.js

---

 If you find this project useful, consider giving it a star!
