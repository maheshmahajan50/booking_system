-- Seed data using portable INSERT...SELECT WHERE NOT EXISTS (works on PostgreSQL and H2).

INSERT INTO teachers (name, email, timezone)
SELECT 'John Doe', 'john@example.com', 'America/New_York'
WHERE NOT EXISTS (SELECT 1 FROM teachers WHERE email = 'john@example.com');

INSERT INTO teachers (name, email, timezone)
SELECT 'Aiko Sato', 'aiko@example.com', 'Asia/Tokyo'
WHERE NOT EXISTS (SELECT 1 FROM teachers WHERE email = 'aiko@example.com');

INSERT INTO parents (name, email, timezone)
SELECT 'Priya Sharma', 'priya@example.com', 'Asia/Kolkata'
WHERE NOT EXISTS (SELECT 1 FROM parents WHERE email = 'priya@example.com');

INSERT INTO parents (name, email, timezone)
SELECT 'Maria Garcia', 'maria@example.com', 'Europe/Madrid'
WHERE NOT EXISTS (SELECT 1 FROM parents WHERE email = 'maria@example.com');

INSERT INTO courses (title, description)
SELECT 'Python Coding', 'Intro to Python for kids'
WHERE NOT EXISTS (SELECT 1 FROM courses WHERE title = 'Python Coding');

INSERT INTO courses (title, description)
SELECT 'Art Drawing Class', 'Watercolor and sketching fundamentals'
WHERE NOT EXISTS (SELECT 1 FROM courses WHERE title = 'Art Drawing Class');

INSERT INTO courses (title, description)
SELECT 'Public Speaking', 'Build confidence on stage'
WHERE NOT EXISTS (SELECT 1 FROM courses WHERE title = 'Public Speaking');
