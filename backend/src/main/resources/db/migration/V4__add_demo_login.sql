ALTER TABLE users
  ADD COLUMN username VARCHAR(50),
  ADD COLUMN password VARCHAR(100);

CREATE UNIQUE INDEX uk_users_username ON users (username);

UPDATE users
SET username = 'admin',
    password = 'admin'
WHERE id = 1;
