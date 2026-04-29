INSERT INTO student (name, email, course)
VALUES
    ('Alice Johnson', 'alice.johnson@example.com', 'Computer Science'),
    ('Brian Lee', 'brian.lee@example.com', 'Software Engineering'),
    ('Carla Gomez', 'carla.gomez@example.com', 'Information Systems')
ON CONFLICT (email) DO NOTHING;