-- Add password column to users table
-- Run this script in your PostgreSQL database

ALTER TABLE users ADD COLUMN IF NOT EXISTS password VARCHAR(255);

-- Verify the column was added
SELECT column_name, data_type 
FROM information_schema.columns 
WHERE table_name = 'users' AND column_name = 'password';

