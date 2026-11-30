package com.database;
import java.io.*;
import java.nio.file.*;
import java.util.*;

public class Database {
    static class Table implements Serializable {
        private static final long serialVersionUID=1L;
        final List<String> columns, types;
        final int key;
        final List<List<String>> rows=new ArrayList<>();
        final Map<String,List<String>> index=new HashMap<>();
        Table(List<String> c,List<String> t,int k){columns=c;types=t;key=k;}
        int column(String n){int i=columns.indexOf(n.toLowerCase(Locale.ROOT));if(i<0)throw new IllegalArgumentException("Unknown column: "+n);return i;}
        String value(int i,String v){return switch(types.get(i)){case "INT"->Integer.toString(Integer.parseInt(v));case "FLOAT"->{double d=Double.parseDouble(v);if(!Double.isFinite(d))throw new IllegalArgumentException("Invalid number");yield Double.toString(d);}default->v;};}
        void rebuild(){index.clear();if(key>=0)for(var r:rows)if(index.put(r.get(key),r)!=null)throw new IllegalArgumentException("Duplicate primary key");}
    }
    private final Path file;
    private Map<String,Table> tables=new TreeMap<>();
    public Database(Path directory) throws IOException {Files.createDirectories(directory);file=directory.resolve("database.bin");if(Files.exists(file))try(var in=new ObjectInputStream(Files.newInputStream(file))){in.setObjectInputFilter(ObjectInputFilter.Config.createFilter("maxdepth=30;maxrefs=1000000;java.base/*;com.database.Database$Table;!*"));Object obj=in.readObject();if(!(obj instanceof Map<?,?> map))throw new IOException("Invalid database");for(var e:map.entrySet())tables.put((String)e.getKey(),(Table)e.getValue());}catch(ClassNotFoundException|ClassCastException e){throw new IOException("Invalid database",e);}}
    private byte[] snapshot() throws IOException {var bytes=new ByteArrayOutputStream();try(var out=new ObjectOutputStream(bytes)){out.writeObject(tables);}return bytes.toByteArray();}
    private void save() throws IOException {Path tmp=Files.createTempFile(file.getParent(),"db-",".tmp");try{Files.write(tmp,snapshot());try{Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}catch(AtomicMoveNotSupportedException e){Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING);}}finally{Files.deleteIfExists(tmp);}}
    @SuppressWarnings("unchecked") private void restore(byte[] bytes) throws IOException {try(var in=new ObjectInputStream(new ByteArrayInputStream(bytes))){tables=(Map<String,Table>)in.readObject();}catch(ClassNotFoundException e){throw new IOException(e);}}
    private Table table(String n){Table t=tables.get(n);if(t==null)throw new IllegalArgumentException("Unknown table: "+n);return t;}
    public synchronized String execute(String sql) throws IOException {byte[] before=snapshot();try{Parser p=new Parser(sql);String command=p.word().toUpperCase(Locale.ROOT);String result;boolean changed=true;switch(command){
        case "CREATE"->{p.expect("TABLE");String n=p.name();if(tables.containsKey(n))throw new IllegalArgumentException("Table exists");p.expect("(");List<String> c=new ArrayList<>(),t=new ArrayList<>();int k=-1;do{String col=p.name();if(c.contains(col))throw new IllegalArgumentException("Duplicate column");c.add(col);String type=p.word().toUpperCase(Locale.ROOT);if(!List.of("INT","FLOAT","STRING").contains(type))throw new IllegalArgumentException("Unknown type");t.add(type);if(p.take("PRIMARY")){p.expect("KEY");if(k>=0)throw new IllegalArgumentException("Only one primary key");k=c.size()-1;}}while(p.take(","));p.expect(")");tables.put(n,new Table(c,t,k));result="Table created";}
        case "DROP"->{p.expect("TABLE");String n=p.name();table(n);tables.remove(n);result="Table dropped";}
        case "INSERT"->{p.expect("INTO");Table t=table(p.name());p.expect("VALUES");p.expect("(");List<String> r=new ArrayList<>();for(int i=0;i<t.columns.size();i++){if(i>0)p.expect(",");r.add(t.value(i,p.literal()));}p.expect(")");t.rows.add(r);t.rebuild();result="1 record inserted";}
        case "SELECT"->{p.expect("*");p.expect("FROM");Table t=table(p.name());var rows=matching(p,t);StringBuilder b=new StringBuilder(String.join(" | ",t.columns)).append('\n');for(var r:rows)b.append(String.join(" | ",r)).append('\n');result=b.append(rows.size()).append(" records found").toString();changed=false;}
        case "UPDATE"->{Table t=table(p.name());p.expect("SET");int i=t.column(p.name());p.expect("=");String v=t.value(i,p.literal());var rows=matching(p,t);for(var r:rows)r.set(i,v);t.rebuild();result=rows.size()+" records updated";}
        case "DELETE"->{p.expect("FROM");Table t=table(p.name());var rows=matching(p,t);t.rows.removeAll(rows);t.rebuild();result=rows.size()+" records deleted";}
        case "SHOW"->{p.expect("TABLES");result=String.join("\n",tables.keySet());changed=false;}
        case "DESCRIBE"->{Table t=table(p.name());StringBuilder b=new StringBuilder();for(int i=0;i<t.columns.size();i++)b.append(t.columns.get(i)).append(' ').append(t.types.get(i)).append(i==t.key?" PRIMARY KEY":"").append('\n');result=b.toString();changed=false;}
        default->throw new IllegalArgumentException("Unsupported command");}p.end();if(changed)save();return result;}catch(RuntimeException|IOException e){restore(before);throw e;}}
    private List<List<String>> matching(Parser p,Table t){if(!p.take("WHERE"))return new ArrayList<>(t.rows);int i=t.column(p.name());p.expect("=");String v=t.value(i,p.literal());if(i==t.key){var r=t.index.get(v);return r==null?new ArrayList<>():new ArrayList<>(List.of(r));}var result=new ArrayList<List<String>>();for(var r:t.rows)if(r.get(i).equals(v))result.add(r);return result;}
}
