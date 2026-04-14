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

            // Migration for new columns in daily_schedules
            addColumnIfNotExists("daily_schedules", "version", "INTEGER DEFAULT 1");
            addColumnIfNotExists("daily_schedules", "is_fallback", "BOOLEAN DEFAULT FALSE");
            
            // Ensure no NULLs in version for the unique constraint to work
            count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM daily_schedules WHERE version IS NULL", Integer.class);
            log.info("Found {} rows with NULL version in daily_schedules", count);
            if (count > 0) {
                jdbcTemplate.execute("UPDATE daily_schedules SET version = 1 WHERE version IS NULL");
                log.info("Updated {} rows to version 1", count);
            }

            count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM daily_schedules WHERE is_fallback IS NULL", Integer.class);
            log.info("Found {} rows with NULL is_fallback in daily_schedules", count);
            if (count > 0) {
                jdbcTemplate.execute("UPDATE daily_schedules SET is_fallback = FALSE WHERE is_fallback IS NULL");
                log.info("Updated {} rows to is_fallback = FALSE", count);
            }

            // Migration for new columns in subjects
            addColumnIfNotExists("subjects", "difficulty_level", "INTEGER DEFAULT 3");
            addColumnIfNotExists("subjects", "exam_date", "DATE");
            
            count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM subjects WHERE difficulty_level IS NULL", Integer.class);
            log.info("Found {} rows with NULL difficulty_level in subjects", count);
            if (count > 0) {
                jdbcTemplate.execute("UPDATE subjects SET difficulty_level = 3 WHERE difficulty_level IS NULL");
                log.info("Updated {} rows to difficulty_level = 3", count);
            }
            
            log.info("Checking for potential duplicates that might break the unique constraint...");
            String dupCheck = "SELECT COUNT(*) FROM daily_schedules ds1 " +
                             "JOIN daily_schedules ds2 ON ds1.id < ds2.id " +
                             "WHERE ds1.study_plan_id = ds2.study_plan_id " +
                             "AND ds1.date = ds2.date " +
                             "AND ds1.chapter_id = ds2.chapter_id " +
                             "AND ds1.version = ds2.version";
            Integer dups = jdbcTemplate.queryForObject(dupCheck, Integer.class);
            log.info("Found {} potential duplicate schedule entries.", dups);

            log.info("Database migration completed successfully!");
        } catch (Exception e) {
            log.error("Error during database migration: {}", e.getMessage());
        }
    }
    
    private void addColumnIfNotExists(String tableName, String columnName, String columnDefinition) {
        try {
            String checkColumn = "SELECT COUNT(*) FROM information_schema.columns " +
                    "WHERE table_name = '" + tableName + "' AND column_name = '" + columnName + "'";
            Integer count = jdbcTemplate.queryForObject(checkColumn, Integer.class);
            
            if (count == null || count == 0) {
                log.info("Adding column {} to table {}...", columnName, tableName);
                jdbcTemplate.execute("ALTER TABLE " + tableName + " ADD COLUMN " + columnName + " " + columnDefinition);
                log.info("Column {} added successfully!", columnName);
            }
        } catch (Exception e) {
            log.error("Error adding column {} to table {}: {}", columnName, tableName, e.getMessage());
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

