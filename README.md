# Lightweight Database Management Engine

An educational Java 17 database engine supporting basic SQL, CRUD, primary-key HashMap indexing and persistent local storage.

## Run

Requires JDK 17. Run `run.bat` on Windows or `sh run.sh` on Linux/macOS. Alternatively use `mvn package` and `java -jar target/lightweight-database-engine.jar`.

## Example

```sql
CREATE TABLE students (id INT PRIMARY KEY, name STRING, marks FLOAT);
INSERT INTO students VALUES (1, 'Rahul', 85.5);
SELECT * FROM students WHERE id = 1;
UPDATE students SET marks = 95 WHERE id = 1;
DELETE FROM students WHERE id = 1;
SHOW TABLES;
DESCRIBE students;
DROP TABLE students;
EXIT;
```

## Design

Database manages schemas, rows, indexes and storage; Parser handles SQL tokenization; Main provides the CLI. Primary-key equality queries use a HashMap; other filters scan rows. Data is stored in data/database.bin using Java serialization and temporary-file replacement. Only use trusted local files.

## Tests

```sh
mkdir -p out
javac -d out src/main/java/com/database/*.java src/test/java/com/database/*.java
java -cp out com.database.SmokeTest
```

## Limitations

Single-process educational engine, no joins, multi-command transactions or full SQL compliance. Each command snapshots state; not optimized for large datasets. Tests are standalone, not JUnit.
