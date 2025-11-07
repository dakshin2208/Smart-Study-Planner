# Smart Study Planner

A full-stack application to help students organize their study routine and stay consistent with their learning goals.

## Tech Stack

- **Frontend**: React + TypeScript + Tailwind CSS
- **Backend**: Spring Boot
- **Database**: PostgreSQL

## Features

1. **Automatic Study Plan Generation**: Creates day-by-day timetable based on subjects, chapters, exam date, and daily study hours
2. **Progress Tracking**: Track completion of chapters and view progress percentages
3. **Daily Dashboard**: View today's study schedule and overall progress
4. **In-App Reminders**: Get reminders to stay on track with your study plan

## Setup Instructions

### Prerequisites

- Node.js (v16 or higher)
- Java 17 or higher
- Maven
- PostgreSQL

### Database Setup

1. Create a PostgreSQL database:
```sql
CREATE DATABASE study_planner_db;
```

2. Update database credentials in `backend/src/main/resources/application.properties` if needed.

### Backend Setup

1. Navigate to the backend directory:
```bash
cd backend
```

2. Run the Spring Boot application:
```bash
mvn spring-boot:run
```

The backend will run on `http://localhost:8080`

### Frontend Setup

1. Navigate to the frontend directory:
```bash
cd frontend
```

2. Install dependencies:
```bash
npm install
```

3. Start the development server:
```bash
npm start
```

The frontend will run on `http://localhost:3000`

## API Endpoints

- `POST /api/study-plans` - Create a new study plan
- `GET /api/study-plans/{id}` - Get study plan details
- `GET /api/study-plans/{id}/dashboard` - Get daily dashboard
- `PUT /api/chapters/{id}/complete` - Mark chapter as complete
- `GET /api/study-plans/{id}/progress` - Get progress statistics

## Project Structure

```
smart-study-planner/
├── frontend/          # React application
├── backend/           # Spring Boot application
└── README.md
```

