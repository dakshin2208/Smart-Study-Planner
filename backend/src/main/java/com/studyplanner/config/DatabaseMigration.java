package com.studyplanner.config;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@Order(1)
public class DatabaseMigration {
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    @PostConstruct
    public void migrate() {
        try {
            // Check if password column exists
            String checkColumn = "SELECT COUNT(*) FROM information_schema.columns " +
                    "WHERE table_name = 'users' AND column_name = 'password'";
            
            Integer count = jdbcTemplate.queryForObject(checkColumn, Integer.class);
            
            if (count == null || count == 0) {
                log.info("Adding password column to users table...");
                jdbcTemplate.execute("ALTER TABLE users ADD COLUMN password VARCHAR(255)");
                log.info("Password column added successfully!");
            } else {
                log.info("Password column already exists.");
            }
            
            // Create new tables if they don't exist
            createTableIfNotExists("study_timer_sessions", 
                "CREATE TABLE IF NOT EXISTS study_timer_sessions (" +
                "id BIGSERIAL PRIMARY KEY, " +
                "daily_schedule_id BIGINT REFERENCES daily_schedules(id) ON DELETE CASCADE, " +
                "start_time TIMESTAMP NOT NULL, " +
                "paused_at TIMESTAMP, " +
                "duration_minutes INTEGER DEFAULT 25, " +
                "status VARCHAR(50) DEFAULT 'ACTIVE', " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
            
            createTableIfNotExists("revision_schedules",
                "CREATE TABLE IF NOT EXISTS revision_schedules (" +
                "id BIGSERIAL PRIMARY KEY, " +
                "chapter_id BIGINT REFERENCES chapters(id) ON DELETE CASCADE, " +
                "user_id BIGINT REFERENCES users(id) ON DELETE CASCADE, " +
                "first_review_date DATE NOT NULL, " +
                "next_review_date DATE NOT NULL, " +
                "review_count INTEGER DEFAULT 0, " +
                "interval_days INTEGER NOT NULL, " +
                "status VARCHAR(50) DEFAULT 'PENDING', " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "completed_at TIMESTAMP)");
            
            createTableIfNotExists("study_streaks",
                "CREATE TABLE IF NOT EXISTS study_streaks (" +
                "id BIGSERIAL PRIMARY KEY, " +
                "user_id BIGINT REFERENCES users(id) ON DELETE CASCADE, " +
                "study_plan_id BIGINT REFERENCES study_plans(id) ON DELETE CASCADE, " +
                "current_streak INTEGER DEFAULT 0, " +
                "longest_streak INTEGER DEFAULT 0, " +
                "last_study_date DATE, " +
                "total_study_days INTEGER DEFAULT 0, " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "UNIQUE(user_id, study_plan_id))");
            
            createTableIfNotExists("study_statistics",
                "CREATE TABLE IF NOT EXISTS study_statistics (" +
                "id BIGSERIAL PRIMARY KEY, " +
                "user_id BIGINT REFERENCES users(id) ON DELETE CASCADE, " +
                "study_plan_id BIGINT REFERENCES study_plans(id) ON DELETE CASCADE, " +
                "date DATE NOT NULL, " +
                "hours_studied DECIMAL(5,2) DEFAULT 0, " +
                "chapters_completed INTEGER DEFAULT 0, " +
                "sessions_count INTEGER DEFAULT 0, " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "UNIQUE(user_id, study_plan_id, date))");
            
            log.info("Database migration completed successfully!");
        } catch (Exception e) {
            log.error("Error during database migration: {}", e.getMessage());
            // Don't throw - allow app to start even if migration fails
        }
    }
    
    private void createTableIfNotExists(String tableName, String createSql) {
        try {
            String checkTable = "SELECT COUNT(*) FROM information_schema.tables " +
                    "WHERE table_name = '" + tableName + "'";
            Integer count = jdbcTemplate.queryForObject(checkTable, Integer.class);
            
            if (count == null || count == 0) {
                log.info("Creating table: {}", tableName);
                jdbcTemplate.execute(createSql);
                log.info("Table {} created successfully!", tableName);
            } else {
                log.info("Table {} already exists.", tableName);
            }
        } catch (Exception e) {
            log.error("Error creating table {}: {}", tableName, e.getMessage());
        }
    }
}

