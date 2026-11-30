package com.database;
import java.util.*;
final class Parser {
    private final List<String> tokens=new ArrayList<>();private int pos;
    Parser(String sql){for(int i=0;i<sql.length();){char c=sql.charAt(i);if(Character.isWhitespace(c)){i++;continue;}if("(),=*;".indexOf(c)>=0){tokens.add(""+c);i++;continue;}if(c=='\''){StringBuilder b=new StringBuilder("'");i++;boolean closed=false;while(i<sql.length()){char x=sql.charAt(i++);if(x=='\''){if(i<sql.length()&&sql.charAt(i)=='\''){b.append('\'');i++;}else{closed=true;break;}}else b.append(x);}if(!closed)throw new IllegalArgumentException("Unclosed string");tokens.add(b.toString());continue;}int start=i;while(i<sql.length()&&!Character.isWhitespace(sql.charAt(i))&&"(),=*;'".indexOf(sql.charAt(i))<0)i++;tokens.add(sql.substring(start,i));}}
    String word(){if(pos==tokens.size())throw new IllegalArgumentException("Unexpected end of query");return tokens.get(pos++);}
    boolean take(String s){if(pos<tokens.size()&&tokens.get(pos).equalsIgnoreCase(s)){pos++;return true;}return false;}
    void expect(String s){if(!take(s))throw new IllegalArgumentException("Expected "+s);}
    String name(){String n=word();if(!n.matches("[A-Za-z_][A-Za-z0-9_]*"))throw new IllegalArgumentException("Invalid identifier");return n.toLowerCase(Locale.ROOT);}
    String literal(){String s=word();if(s.startsWith("'"))return s.substring(1);if(!s.matches("[-+]?(?:[0-9]+(?:\\.[0-9]*)?|\\.[0-9]+)(?:[eE][-+]?[0-9]+)?"))throw new IllegalArgumentException("Expected quoted string or number");return s;}
    void end(){take(";");if(pos!=tokens.size())throw new IllegalArgumentException("Unexpected token: "+tokens.get(pos));}
}
