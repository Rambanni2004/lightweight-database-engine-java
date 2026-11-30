package com.database;
import java.nio.file.*;
public class SmokeTest {
 static void check(boolean ok){if(!ok)throw new AssertionError();}
 public static void main(String[] args)throws Exception{Path p=Files.createTempDirectory("db-test");try{Database d=new Database(p);d.execute("CREATE TABLE students (id INT PRIMARY KEY, name STRING, marks FLOAT);");d.execute("INSERT INTO students VALUES (1, 'O''Brien, Jr', 85.5);");try{d.execute("INSERT INTO students VALUES (1, 'duplicate', 1);");throw new AssertionError();}catch(IllegalArgumentException expected){}check(d.execute("SELECT * FROM students WHERE id = 1;").contains("O'Brien, Jr"));d.execute("UPDATE students SET id = 2 WHERE id = 1;");check(d.execute("SELECT * FROM students WHERE id = 1;").contains("0 records"));d=new Database(p);check(d.execute("SELECT * FROM students WHERE id = 2;").contains("1 records"));d.execute("DELETE FROM students WHERE id = 2;");check(d.execute("SELECT * FROM students;").contains("0 records"));d.execute("DROP TABLE students;");check(d.execute("SHOW TABLES;").isEmpty());System.out.println("Smoke tests passed");}finally{Files.deleteIfExists(p.resolve("database.bin"));Files.deleteIfExists(p);}}
}
