CREATE TABLE students (id INT PRIMARY KEY, name STRING, marks FLOAT);
INSERT INTO students VALUES (1, 'Rahul', 85.5);
SELECT * FROM students WHERE id = 1;
UPDATE students SET marks = 95 WHERE id = 1;
DELETE FROM students WHERE id = 1;
SHOW TABLES;
DESCRIBE students;
DROP TABLE students;
EXIT;
