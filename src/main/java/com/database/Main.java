package com.database;
import java.nio.file.*;
import java.util.*;
public class Main {
 public static void main(String[] args) throws Exception {Database db=new Database(Path.of("data"));System.out.println("Lightweight Database Management Engine | HELP; or EXIT;");try(Scanner sc=new Scanner(System.in)){while(true){System.out.print("db> ");if(!sc.hasNextLine())break;String q=sc.nextLine().trim();if(q.equalsIgnoreCase("EXIT;")||q.equalsIgnoreCase("EXIT"))break;if(q.equalsIgnoreCase("HELP;")||q.equalsIgnoreCase("HELP")){System.out.println("CREATE TABLE, INSERT INTO, SELECT *, UPDATE, DELETE, SHOW TABLES, DESCRIBE, DROP TABLE. WHERE supports equality.");continue;}if(q.isEmpty())continue;try{System.out.println(db.execute(q));}catch(Exception e){System.out.println("Error: "+e.getMessage());}}}}
}
