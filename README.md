[![Review Assignment Due Date](https://classroom.github.com/assets/deadline-readme-button-22041afd0340ce965d47ae6ef1cefeee28c7c493a6346c4f15d667ab976d596c.svg)](https://classroom.github.com/a/pG3gvzt-)
# PCCCS495 – Term II Project

## Project Title

---

## Problem Statement (max 150 words)

---

## Target User

---

## Core Features

- 
- 
- 

---

## OOP Concepts Used

- Abstraction:
- Inheritance:
- Polymorphism:
- Exception Handling:
- Collections / Threads:

---

## Proposed Architecture Description

---

## How to Run

---

## Git Discipline Notes
Minimum 10 meaningful commits required.
# Super Eye Grocery E-Commerce 🛒

A high-performance, modular, and visually modern **Java Swing Desktop Application** for grocery e-commerce. This application features a custom Lightweight ORM, in-memory caching ("Super Eye Cache"), and a responsive Single-Frame navigation system.

## 🚀 Key Features
- **Modern UI/UX**: Built with `FlatLaf` (FlatLightLaf) for a premium, clean aesthetic.
- **In-Memory Cache**: High-performance `CacheManager` with real-time product search.
- **MVC Architecture**: Clean separation of Models, Views, Controllers, and Service layers.
- **Persistent Storage**: Utilizes `SQLite` for local database management.
- **Secure Authentication**: SHA-256 password hashing.
- **Localized Currency**: Indian Rupee (₹) pricing throughout the app.
- **Real Image Assets**: High-resolution product images for a professional feel.

---

## 🛠️ Prerequisites
To run this application on a new Windows system, ensure you have:
1. **Java Development Kit (JDK) 8 or higher** installed.
2. The `JAVA_HOME` environment variable configured.
3. `java` and `javac` commands accessible in your Terminal/CMD.

---

## 🏃 How to Run

### Method 1: Using Apache Maven (Recommended)
If the new system has **Apache Maven** installed, this is the most professional way to build and run the project:
1. **Restore Dependencies & Build**:
   ```cmd
   mvn clean install
   ```
2. **Launch Application**:
   ```cmd
   mvn exec:java -Dexec.mainClass="com.grocery.main.Application"
   ```

### Method 2: Manual Run (Using included JARs)
If the system does **not** have Maven, use the libraries already provided in the `lib/` folder:
1. **Compile**:
   ```cmd
   javac -encoding UTF-8 -cp "lib\*" -d bin src\main\java\com\grocery\util\*.java src\main\java\com\grocery\db\*.java src\main\java\com\grocery\dao\*.java src\main\java\com\grocery\model\*.java src\main\java\com\grocery\service\*.java src\main\java\com\grocery\ui\*.java src\main\java\com\grocery\ui\panels\*.java src\main\java\com\grocery\ui\components\*.java src\main\java\com\grocery\main\Application.java
   ```
2. **Run**:
   ```cmd
   java -cp "lib\*;bin" com.grocery.main.Application
   ```

---

## 📂 Project Structure
- `src/main/java/`: Java source files organized by package (`dao`, `model`, `service`, `ui`, `util`).
- `lib/`: External JAR dependencies (`sqlite-jdbc`, `flatlaf`, `slf4j`).
- `bin/`: Compiled bytecode folder.
- `assets/`: Product images and app icon.
- `grocery.db`: SQLite database file (automatically created on first run).

---

## 🔧 Troubleshooting
- **Missing Database**: The app automatically seeds initial data if `grocery.db` is missing.
- **Broken Images**: Ensure the `assets/` folder is present in the root directory.
- **Encoding Issues**: If you see weird characters, always use `-encoding UTF-8` during compilation.

---

## 🎯 Portolio Note
This application demonstrates expertise in **Core Java**, **Reflection based ORM**, **Concurrency (SwingWorker)**, **Database Design**, and **UI/UX Architecture**.
