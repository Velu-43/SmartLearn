# 🎓 SmartLearn
🔗 **Live Demo:** https://smart-learn-mauve.vercel.app
> First load may take about a minute (free server).

> **Learn. Practise. Get certified.**

A full-stack e-learning platform where instructors build courses and students learn, take quizzes and earn certificates.

![Java](https://img.shields.io/badge/Java-17%2B-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-brightgreen)
![React](https://img.shields.io/badge/React-Vite-blue)
![MySQL](https://img.shields.io/badge/MySQL-8.4-informational)

## ✨ Features

| 👩‍🏫 Instructor | 👨‍🎓 Student |
|---|---|
| Create courses by category | Search and filter courses |
| Add YouTube or MP4 lessons | Enroll and track lesson progress |
| Build quizzes with a pass mark | Take quizzes with instant scores |
| View a course dashboard | Earn a printable certificate with a unique ID |

## 🛠️ Tech Stack

- **Frontend:** React, Vite
- **Backend:** Spring Boot, Spring Data JPA
- **Database:** MySQL

## 🚀 Getting Started

**Prerequisites:** JDK 17+, Maven, Node.js (LTS), MySQL 8

**1. Database** (run only once)

Open `database/schema.sql` in MySQL Workbench and execute it.

**2. Backend** (Terminal 1, PowerShell)

```powershell
cd backend
$env:DB_PASSWORD="your_password"
mvn spring-boot:run
```

Using Command Prompt? Replace the second line with `set "DB_PASSWORD=your_password"`

**3. Frontend** (Terminal 2)

```bash
cd frontend
npm install
npm run dev
```

**4. Open** http://localhost:5173

## 📁 Project Structure

```
SmartLearn/
├── backend/    # REST API
├── frontend/   # React app
└── database/   # SQL scripts
```

## 👤 Author

**Velmurugan M** · [@Velu-43](https://github.com/Velu-43)
