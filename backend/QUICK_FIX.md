# Quick Fix: Add Password Column

## The Problem
The database table `users` is missing the `password` column.

## Quick Solution

### Option 1: Using psql (Command Line)
Open Command Prompt or PowerShell and run:
```bash
psql -U postgres -d study_planner_db -f add_password_column.sql
```

Or run directly:
```bash
psql -U postgres -d study_planner_db -c "ALTER TABLE users ADD COLUMN IF NOT EXISTS password VARCHAR(255);"
```

### Option 2: Using pgAdmin
1. Open pgAdmin
2. Connect to your PostgreSQL server
3. Right-click on `study_planner_db` database → Query Tool
4. Paste and run:
   ```sql
   ALTER TABLE users ADD COLUMN IF NOT EXISTS password VARCHAR(255);
   ```
5. Click Execute (F5)

### Option 3: Using SQL Shell (psql)
1. Open SQL Shell (psql) from Start Menu
2. Enter your PostgreSQL password when prompted
3. Connect to database:
   ```sql
   \c study_planner_db
   ```
4. Run:
   ```sql
   ALTER TABLE users ADD COLUMN IF NOT EXISTS password VARCHAR(255);
   ```

## After Adding the Column
1. Restart your Spring Boot application
2. The error should be resolved
3. You can now register and login users

## Note
If you have existing users in the database, they won't have passwords. You'll need to either:
- Delete them: `DELETE FROM users;`
- Or register new users (existing ones won't be able to login)

