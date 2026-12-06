# Sports Academy Management System

## Project Overview

Sports Academy is a JavaFX desktop application for managing the daily activities of a sports academy. It allows users to register athletes, update their information, manage subscriptions and reservations, and record payments.

This project is a refactored version of the [original Sports Academy application](https://github.com/saddamhdev/Eclipse_JavaFX_MavenProject_Sports_Academy), developed as part of our Software Engineering course at UM6P. It uses Java, JavaFX, Maven and Apache POI, with Excel files for local data storage.

### Main Menu

![Sports Academy main menu](docs/images/main-menu.png)

## Setup

### Option 1 — Download the Windows application

1. Open the [Releases page](https://github.com/Bioxle/Project_Sports_Academy_Refactoring/releases).
2. If a release is available, download `sports-academy-windows.zip` and extract it.
3. Open the extracted `sports-academy` folder and double-click `run.bat`.

The packaged application includes its own Java runtime, so no separate Java or Maven installation is required.

### Option 2 — Run from source

**Requirements:** JDK 21, Apache Maven and Git.

Clone the repository:

```bash
git clone https://github.com/Bioxle/Project_Sports_Academy_Refactoring.git
cd Project_Sports_Academy_Refactoring
```

Build and launch the application:

```bash
mvn clean install
mvn javafx:run
```

Alternatively, open the repository as a Maven project in IntelliJ IDEA and configure JDK 21.

## Usage Instructions

The main menu provides access to three management sections:

### Athlete Management

- **Register Athlete:** add a new athlete and enter their personal information.
- **Change Athlete Information:** select an existing athlete and update their details.
- **Payment:** select an athlete and register a payment.

![Athlete management screen](docs/images/athlete-management.png)

### Subscription Management

Select an athlete and a training program to create a subscription. Existing subscriptions can also be viewed or cancelled.

![Subscription management screen](docs/images/subscription-management.png)

### Reservation Management

Create reservations for athletes and training programs, view existing reservations or cancel them when necessary.

![Reservation management screen](docs/images/reservation-management.png)

### Data Storage

Application data is stored in Excel files inside the `data/` directory. Keep this directory alongside the application and back up its contents regularly. If a fresh installation requires initial spreadsheets, use empty templates with the expected headers rather than personal data.

## Authors

- Anass Fertat
- Adam Chikri

