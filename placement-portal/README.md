# NSN College Placement Portal

A mini project: a Placement Management System for **NSN College of Engineering and Technology**,
built with **Spring Boot (Maven) + Java + MySQL**, server-rendered with **Thymeleaf + HTML/CSS**.

## Features

**Placement Officer**
- Post a job / company drive with a job link, description, eligibility (department, year, min CGPA), deadline
- View all posted jobs and how many students applied to each
- View the list of students who applied to a job and update their status: Applied → Test Scheduled → Attended Test → Selected / Rejected
- View messages sent by students (with name, dept, register number, year, description)
- Post announcements (MoU, Government Order, Placement News, General) that students can see
- Browse the full students directory with resumes

**Student**
- Register and log in, build a profile (photo, register no., roll no., mobile, CGPA, skills, about, resume upload)
- View job openings and apply (only if eligible by department/year/CGPA)
- Track application status with a visual progress tracker
- Explore companies that have visited
- Send a message to the Placement Cell
- View announcements
- Add projects (name + description) to showcase to recruiters

## Tech stack
- Java 17, Spring Boot 3.2 (Web, Thymeleaf, Spring Data JPA, Validation)
- MySQL (via Spring Data JPA / Hibernate, `ddl-auto=update` auto-creates tables)
- Maven build
- Plain HTML/CSS (Thymeleaf templates), no JS framework needed
- Password hashing with BCrypt (`spring-security-crypto`)
- Session-based login (no full Spring Security), route-guard via `HandlerInterceptor`

## Project structure
```
src/main/java/com/campus/placement/
  entity/        Student, Officer, Job, JobApplication, Message, Announcement, ProjectEntry
  repository/    Spring Data JPA repositories
  controller/    HomeController (auth), StudentController, OfficerController
  config/        AuthInterceptor (login guard), WebConfig, FileStorageUtil (uploads)
src/main/resources/
  templates/     Thymeleaf pages (index, login/register, student/*, officer/*, fragments/nav)
  static/css/    style.css — single design-system stylesheet
  application.properties
```

## Setup

### 1. Create the database
You don't need to create tables manually — Hibernate creates/updates them automatically.
Just make sure MySQL is running. The app will create the `placement_portal` database itself
(`createDatabaseIfNotExist=true` in the JDBC URL).

### 2. Configure your MySQL credentials
Edit `src/main/resources/application.properties`:
```
spring.datasource.username=root
spring.datasource.password=root
```
Change `root`/`root` to your own MySQL username/password.

### 3. Run the app
```bash
mvn spring-boot:run
```
Or build a jar and run it:
```bash
mvn clean package
java -jar target/placement-portal.jar
```
The app runs at **http://localhost:8080**

### 4. First-time setup — create the Placement Officer account
There's no officer in the database yet, so visit:
```
http://localhost:8080/register/officer
```
to create the first Placement Officer login. After that, officers just use `/login/officer`.
(You may want to remove/hide this registration route once your officer account is created,
since anyone could otherwise create an officer account.)

Students self-register at `/register/student`.

## Notes for your project report
- Uploaded profile photos and resumes are stored in an `uploads/` folder created next to the
  jar/project at runtime, and served back at `/uploads/...`.
- Eligibility for a job is checked automatically: department, year, and minimum CGPA (leave
  a field blank when posting a job to mean "no restriction" / ALL).
- This is a learning/mini-project scaffold — for real deployment you'd want proper Spring
  Security, email verification, CSRF protection, and a production-grade file store (e.g. S3)
  instead of local disk storage.
