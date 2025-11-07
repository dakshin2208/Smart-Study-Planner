@echo off
echo Adding password column to users table...
psql -U postgres -d study_planner_db -c "ALTER TABLE users ADD COLUMN IF NOT EXISTS password VARCHAR(255);"
if %errorlevel% == 0 (
    echo.
    echo SUCCESS: Password column added!
    echo Please restart your Spring Boot application.
) else (
    echo.
    echo ERROR: Failed to add column. Please run manually:
    echo psql -U postgres -d study_planner_db -c "ALTER TABLE users ADD COLUMN IF NOT EXISTS password VARCHAR(255);"
)
pause

