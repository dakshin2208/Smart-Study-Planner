-- Migration script to add password column to users table
-- Run this script if your database was created before the password field was added

-- Add password column to users table
ALTER TABLE users ADD COLUMN IF NOT EXISTS password VARCHAR(255);

-- If you have existing users without passwords, you may want to set a default
-- or delete them. Uncomment the line below if needed:
-- UPDATE users SET password = '$2a$10$defaultHashedPasswordHere' WHERE password IS NULL;

-- Make password NOT NULL after setting defaults (if needed)
-- ALTER TABLE users ALTER COLUMN password SET NOT NULL;

