# Productivity Manager

A Productivity Manager application being developed using Spring Boot. The application helps users organize their academic or personal work by managing users, courses, and tasks in one place.

## Features

- User management
- Course management
- Task management
- Assign tasks to courses
- Mark tasks as completed or incomplete
- Set task priorities
- Set task due dates
- Filter tasks by completion status or course

## Technologies

- Java
- Spring Boot
- Spring Data JPA
- Hibernate
- MySQL
- Maven
- REST API

## Main Entities

### User

Stores information about application users.

### Course

Represents a course belonging to a user.

### Task

Represents a task that can be associated with a course.

## Entity Relationship

User
|
└── Courses
    |
    └── Tasks

## API Endpoints

/api/users
/api/courses
/api/tasks

Example task filters:

GET /api/tasks?completed=false

GET /api/tasks?courseId=2

GET /api/tasks?completed=false&courseId=2

## Database

The application uses MySQL for persistent data storage.

Example configuration:

spring.datasource.url=jdbc:mysql://localhost:3306/productivity_manager
spring.datasource.username=root
spring.datasource.password=your_password

spring.jpa.hibernate.ddl-auto=update

Replace the database username and password with your own credentials.

## Project Structure

src/
└── main/
    └── java/
        └── com.SaifHunYar.Productivity_Manager/
            ├── controller/
            ├── service/
            ├── repository/
            ├── entity/
            ├── specification/
            ├── exception/
            └── ...

## Current Status

Under Development

The project is currently being developed, and additional features and improvements will be added over time.

## Future Improvements

- User authentication and authorization
- Password encryption
- Better task filtering and sorting
- Notifications and reminders
- Task search
- Pagination
- Frontend interface
- API documentation

## Author

Saif Tariq

Built as a Spring Boot productivity management project.
