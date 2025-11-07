# Database Fix Instructions

## Problem
The `users` table is missing the `password` column, causing the error:
```
ERROR: column u1_0.password does not exist
```

## Solution Options

### Option 1: Add Column Manually (Recommended - Keeps existing data)
Connect to PostgreSQL and run:
```sql
ALTER TABLE users ADD COLUMN IF NOT EXISTS password VARCHAR(255);
```

### Option 2: Recreate Database (WARNING: Deletes all data)
1. In `application.properties`, temporarily change:
   ```
   spring.jpa.hibernate.ddl-auto=create-drop
   ```
2. Restart the application
3. Change it back to:
   ```
   spring.jpa.hibernate.ddl-auto=update
   ```
4. Restart again

### Option 3: Drop and Recreate Table
```sql
DROP TABLE IF EXISTS users CASCADE;
-- Then restart the application, it will recreate the table with password column
```

## After Adding the Column
Once the column is added, restart your Spring Boot application and it should work correctly.

