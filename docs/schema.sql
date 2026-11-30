-- Optional: Hibernate (ddl-auto=update) creates this automatically.
-- Paste into the H2 console (http://localhost:8080/h2-console) if you want sample rows.
-- JDBC URL: jdbc:h2:file:./data/studentmarksdb;AUTO_SERVER=TRUE   User: sa   Password: (empty)

INSERT INTO StudentMarks (StudentName, Subject, Marks, ExamDate) VALUES
('Ananya Rao',   'Mathematics', 92, '2026-10-12'),
('Rohan Shetty', 'Mathematics', 67, '2026-10-12'),
('Priya Nayak',  'Physics',     81, '2026-10-14'),
('Kiran Bhat',   'Physics',     38, '2026-10-14'),
('Sneha Kamath', 'Chemistry',   74, '2026-10-16');
