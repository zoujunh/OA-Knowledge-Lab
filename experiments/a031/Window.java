package com.oaknowledgelab.backend.readiness;

import com.oaknowledgelab.backend.persistence.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.*;
import java.sql.*;
import java.util.*;
import java.util.concurrent.TimeUnit;

/** One isolated L-035 window. The live child gets only three short-lived test inputs via stdin. */
public class Window {
    static final String DB="oa_knowledge_lab_a031", R="oa_a031_readonly", W="oa_a031_fixture_writer",
        M="oa_a031_migrator", D="oa_a031_diagnostic", O="oa_a031_observer";
    static final String UUID_HASH="26c7505239b19f383389ab11cddd87e528352ba712da09ee8af46a31012b7e8b";
    static final String DIR="fe84ec1f3dd5e7474b54749f3258c067646c8bff18c94d251866fdfc7369de27";
    static final String MODES="ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION";
    static final List<String> TABLES=List.of("policy_binding","acl_version","access_scope_binding","access_scope_member",
        "access_scope","policy_guard","policy_definition","policy_version","principal_membership",
        "principal_mapping_dependency","principal_mapping_guard","principal_mapping_domain","experiment_principal","logical_document");
    static final Map<String,String> secrets=new HashMap<>();
    static Path work, trust;
    static String tp;
    static void check(boolean ok) { if(!ok) throw new IllegalStateException(); }
    static String sha(byte[] b) {
        try {return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));}
        catch(Exception ex){throw new IllegalStateException(ex);}
    }
    static String hash(String s){return sha(s.getBytes(StandardCharsets.UTF_8));}
    static String random(){
        var b=new byte[28];
        new SecureRandom().nextBytes(b);
        return "Ab2!"+HexFormat.of().formatHex(b);
    }
    static String scalar(Connection c,String sql)throws SQLException{
        try(var s=c.createStatement();var r=s.executeQuery(sql)){check(r.next());return r.getString(1);}
    }
    static void exec(Connection c,String sql)throws SQLException{
        try(var s=c.createStatement()){s.execute(sql);}
    }
    static Connection connect(String user,String password,String schema)throws Exception{
        var p=new Properties();
        p.setProperty("user",user);
        p.setProperty("password",password);
        p.setProperty("sslMode","VERIFY_IDENTITY");
        p.setProperty("trustCertificateKeyStoreUrl",trust.toUri().toString());
        p.setProperty("trustCertificateKeyStoreType","PKCS12");
        p.setProperty("trustCertificateKeyStorePassword",tp);
        p.setProperty("fallbackToSystemTrustStore","false");
        p.setProperty("connectTimeout","4000");
        p.setProperty("socketTimeout","15000");
        var c=new com.mysql.cj.jdbc.Driver().connect("jdbc:mysql://127.0.0.1:3307/"+schema,p);
        try{identity(c,user,schema);return c;}catch(Exception e){c.close();throw e;}
    }
    static String[] identity(Connection c,String user,String schema)throws SQLException{
        exec(c,"SET time_zone='+00:00'");
        exec(c,"SET NAMES utf8mb4 COLLATE utf8mb4_0900_ai_ci");
        try(var s=c.createStatement(); var r=s.executeQuery("SHOW SESSION STATUS LIKE 'Ssl_cipher'")){
            check(r.next()&&!r.getString(2).isBlank());
        }
        String uuid=scalar(c,"SELECT @@server_uuid"),dir=scalar(c,"SELECT @@datadir");
        check(hash(uuid).equals(UUID_HASH)&&hash(Path.of(dir).normalize().toString()).equals(DIR));
        String account=user+(schema.isEmpty()&&user.equals("root")?"@localhost":"@127.0.0.1");
        String[] expected={"8.4.13","MySQL Community Server - GPL",uuid,"3307",System.getenv("COMPUTERNAME"),dir,
            "16384","dynamic",schema,account,user+"@localhost",MODES,"+00:00","REPEATABLE-READ","utf8mb4",
            "utf8mb4","utf8mb4","utf8mb4_0900_ai_ci","67108864","1"};
        try(var s=c.createStatement();var r=s.executeQuery("SELECT @@version,@@version_comment,@@server_uuid,@@port,@@hostname,@@datadir,@@innodb_page_size,@@global.innodb_default_row_format,IFNULL(DATABASE(),''),CURRENT_USER(),USER(),@@sql_mode,@@time_zone,@@transaction_isolation,@@character_set_client,@@character_set_connection,@@character_set_results,@@collation_connection,@@max_allowed_packet,@@foreign_key_checks")){
            check(r.next());
            for(int i=0;i<20;i++) if(!expected[i].equals(r.getString(i+1))){
                System.out.println("identity mismatch field="+(i+1));check(false);
            }
        }
        return expected;
    }
    static String account(String user){return "'"+user+"'@'127.0.0.1'";}
    static void grants(Connection a,String u)throws Exception{
        System.out.println(u+" locked/ssl="+scalar(a,"SELECT CONCAT(account_locked,'/',ssl_type) FROM mysql.user WHERE user='"+u+"' AND host='127.0.0.1'"));
        try(var s=a.createStatement();var r=s.executeQuery("SHOW GRANTS FOR "+account(u))){
            while(r.next())System.out.println(r.getString(1));
        }
    }
    static void lock(Connection a,String u)throws Exception{
        exec(a,"REVOKE ALL PRIVILEGES, GRANT OPTION FROM "+account(u));
        exec(a,"ALTER USER "+account(u)+" ACCOUNT LOCK");
        grants(a,u);
        try(var c=connect(u,secrets.get(u),"")){check(false);}
        catch(SQLException e){System.out.println(u+" login errno="+e.getErrorCode());check(e.getErrorCode()==3118);}
    }
    static void grant(Connection a,String u,String rights,String object)throws Exception{
        exec(a,"GRANT "+rights+" ON "+object+" TO "+account(u));
    }
    static void empty()throws Exception{
        try(var c=connect(O,secrets.get(O),DB);var s=c.createStatement()){
            var rows=query(s,"SELECT TABLE_NAME FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE()");
            check(rows.size()==63);
            for(var t:rows){
                String name=t.get("TABLE_NAME");
                check(name.matches("[a-z_0-9]+"));
                String n=scalar(c,"SELECT COUNT(*) FROM "+name);
                System.out.println(name+" count="+n);check("0".equals(n));
            }
        }
    }
    static void run(Connection a)throws Exception{
        check("0".equals(scalar(a,"SELECT COUNT(*) FROM information_schema.SCHEMATA WHERE SCHEMA_NAME='"+DB+"'")));
        for(String u:List.of(M,O,R,W,D)) check("0".equals(scalar(a,"SELECT COUNT(*) FROM mysql.user WHERE user='"+u+"'")));
        System.out.println("20 fields + TLS + collision checks PASS");
        exec(a,"CREATE DATABASE "+DB+" CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin");
        for(String u:List.of(M,O,R,W,D)){
            String pw=random();
            exec(a,"CREATE USER "+account(u)+" IDENTIFIED BY '"+pw+"' REQUIRE SSL");
            secrets.put(u,pw);
            grants(a,u);
        }
        grant(a,M,"CREATE, ALTER, INDEX, REFERENCES, SELECT",DB+".*");
        grant(a,O,"SELECT",DB+".*");
        grants(a,M);grants(a,O);
        try(var c=connect(M,secrets.get(M),DB);var files=Files.list(Path.of("backend/db/migrations"))){
            var paths=files.sorted().toList();check(paths.size()==9);
            for(var file:paths){
                var raw=Files.readAllBytes(file);
                System.out.println(file.getFileName()+" "+sha(raw));
                int n=0;
                for(String sql:new String(raw,StandardCharsets.UTF_8).replaceAll("(?m)^--.*","").split(";")){
                    if(sql.isBlank())continue;
                    check(sql.strip().matches("(?s)(CREATE|ALTER) TABLE .*"));
                    exec(c,sql);n++;
                }
                System.out.println("executed="+n);
            }
        }
        exportDictionary(work.resolve("dictionary.json"));
        var node=new ProcessBuilder(System.getenv("LOCALAPPDATA")+"/OA-C01-Runtime/node-v24.24.0-win-x64/node.exe",
            "backend/db/reconcile-physical-dictionary.mjs",work.resolve("dictionary.json").toString(),work.resolve("diff.json").toString())
            .redirectOutput(ProcessBuilder.Redirect.INHERIT).start();
        check(node.waitFor()==0);
        lock(a,M);
        for(var t:TABLES){
            grant(a,R,"SELECT",DB+"."+t);
            boolean fixed=Set.of("principal_membership","access_scope","access_scope_member","policy_version","policy_definition","acl_version").contains(t);
            grant(a,W,fixed?"SELECT, INSERT, DELETE":"SELECT, INSERT, UPDATE, DELETE",DB+"."+t);
        }
        grants(a,R);grants(a,W);
        empty();
        grant(a,D,"SELECT","performance_schema.data_locks");
        grant(a,D,"SELECT","performance_schema.data_lock_waits");
        grants(a,D);
        System.out.println("WINDOW OPEN");
        long end=System.nanoTime()+TimeUnit.MINUTES.toNanos(45);
        for(int i=1;System.nanoTime()<end;){
            if(Files.exists(work.resolve("stop")))break;
            var signal=work.resolve("run"+i);
            if(!Files.exists(signal)){Thread.sleep(500);continue;}
            var child=new ProcessBuilder(ProcessHandle.current().info().command().orElseThrow(),"-cp",System.getProperty("java.class.path"),
                "com.oaknowledgelab.backend.readiness.Live",work.toString(),Files.readString(signal).trim())
                .redirectOutput(work.resolve("live"+i+".log").toFile()).redirectErrorStream(true).start();
            try(var out=new PrintWriter(child.getOutputStream())){
                for(String u:List.of(R,W,D))out.println(secrets.get(u));
                out.println(tp);
            }
            if(!child.waitFor(180,TimeUnit.SECONDS)){child.destroyForcibly().waitFor();throw new IllegalStateException();}
            System.out.println("run="+i+" exit="+child.exitValue());i++;
        }
        empty();grants(a,R);grants(a,O);
    }
    static void report(Throwable e){
        System.out.println(e.getClass().getName()+" errno="+(e instanceof SQLException s?s.getErrorCode():0));
        for(var frame:e.getStackTrace())if(frame.getClassName().startsWith("com.oaknowledgelab"))System.out.println(frame);
    }
    public static void main(String[] args){
        try{
            work=Path.of(args[0]); trust=work.resolve("public.p12");tp=random();
            byte[] pem=Files.readAllBytes(Path.of(System.getenv("LOCALAPPDATA"),"OA-A021-Local-Authorization/lab-staging/ca-cert.pem"));
            check(sha(pem).equals("b519b8d48f291ef335e7ef770a6b0d80c73a91bb26d46c81f037de72c2552e31"));
            var store=KeyStore.getInstance("PKCS12");store.load(null,null);
            store.setCertificateEntry("ca",java.security.cert.CertificateFactory.getInstance("X.509").generateCertificate(new ByteArrayInputStream(pem)));
            try(var out=Files.newOutputStream(trust)){store.store(out,tp.toCharArray());}
            var in=new BufferedReader(new InputStreamReader(System.in));
            String user=in.readLine(),pw=new String(Base64.getDecoder().decode(in.readLine()),StandardCharsets.UTF_8);
            try(var a=connect(user,pw,"")){
                try{run(a);}
                finally{
                    for(var u:List.of(M,W,D))if(secrets.containsKey(u)){
                        try(var cleanup=connect(user,pw,"")){
                            if("N".equals(scalar(cleanup,"SELECT account_locked FROM mysql.user WHERE user='"+u+"' AND host='127.0.0.1'")))lock(cleanup,u);
                        }catch(Exception ex){report(ex);}
                    }
                }
            }
        }catch(Throwable e){report(e);System.exit(1);}
    }
    static String esc(String s) {
        if (s == null) return "null";
        var sb = new StringBuilder("\"");
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
                }
            }
        }
        return sb.append("\"").toString();
    }

    static List<Map<String, String>> query(Statement st, String sql) throws SQLException {
        var list = new ArrayList<Map<String, String>>();
        try (var rs = st.executeQuery(sql)) {
            var md = rs.getMetaData();
            int n = md.getColumnCount();
            while (rs.next()) {
                var row = new LinkedHashMap<String, String>();
                for (int i = 1; i <= n; i++) row.put(md.getColumnLabel(i), rs.getString(i));
                list.add(row);
            }
        }
        return list;
    }

    static String toJsonArray(List<Map<String, String>> rows) {
        var sb = new StringBuilder("[\n");
        for (int i = 0; i < rows.size(); i++) {
            sb.append("  {");
            int j = 0;
            for (var e : rows.get(i).entrySet()) {
                if (j++ > 0) sb.append(", ");
                sb.append(esc(e.getKey())).append(": ").append(esc(e.getValue()));
            }
            sb.append("}").append(i + 1 < rows.size() ? "," : "").append("\n");
        }
        return sb.append("]").toString();
    }

    static void exportDictionary(Path outFile) throws Exception {
        try(var c=connect(O,secrets.get(O),DB); var st=c.createStatement()) {
            var fp = query(st, "SELECT @@version AS version, @@version_comment AS version_comment, @@server_uuid AS server_uuid, @@port AS port, @@hostname AS hostname, @@datadir AS datadir, @@innodb_page_size AS innodb_page_size, DATABASE() AS db, CURRENT_USER() AS current_user_val, @@sql_mode AS sql_mode, @@time_zone AS time_zone, @@transaction_isolation AS transaction_isolation, @@max_allowed_packet AS max_allowed_packet, @@character_set_server AS charset_server, @@collation_server AS collation_server, @@character_set_connection AS charset_connection, @@collation_connection AS collation_connection, @@GLOBAL.foreign_key_checks AS fk_global, @@SESSION.foreign_key_checks AS fk_session");
            var f = fp.get(0);
            f.put("server_uuid_sha256", UUID_HASH);
            f.remove("server_uuid");
            f.put("datadir_sha256", DIR);
            f.remove("datadir");
            f.put("hostname", "<HOST>"); // R-11 sanitization

            var tables = query(st, "SELECT TABLE_NAME, ENGINE, ROW_FORMAT, TABLE_COLLATION FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() ORDER BY TABLE_NAME");
            var columns = query(st, "SELECT TABLE_NAME, ORDINAL_POSITION, COLUMN_NAME, COLUMN_TYPE, IS_NULLABLE, COLUMN_DEFAULT, CHARACTER_SET_NAME, COLLATION_NAME, EXTRA, GENERATION_EXPRESSION FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() ORDER BY TABLE_NAME, ORDINAL_POSITION");
            var indexes = query(st, "SELECT TABLE_NAME, INDEX_NAME, NON_UNIQUE, SEQ_IN_INDEX, COLUMN_NAME, SUB_PART, INDEX_TYPE FROM information_schema.STATISTICS WHERE TABLE_SCHEMA=DATABASE() ORDER BY TABLE_NAME, INDEX_NAME, SEQ_IN_INDEX");
            var fks = query(st,
                "SELECT rc.CONSTRAINT_NAME, rc.CONSTRAINT_SCHEMA, rc.TABLE_NAME, kcu.COLUMN_NAME, kcu.ORDINAL_POSITION, kcu.REFERENCED_TABLE_SCHEMA, rc.REFERENCED_TABLE_NAME, kcu.REFERENCED_COLUMN_NAME, rc.UPDATE_RULE, rc.DELETE_RULE, rc.UNIQUE_CONSTRAINT_SCHEMA, rc.UNIQUE_CONSTRAINT_NAME " +
                "FROM information_schema.REFERENTIAL_CONSTRAINTS rc " +
                "JOIN information_schema.KEY_COLUMN_USAGE kcu ON rc.CONSTRAINT_SCHEMA = kcu.CONSTRAINT_SCHEMA AND rc.TABLE_NAME = kcu.TABLE_NAME AND rc.CONSTRAINT_NAME = kcu.CONSTRAINT_NAME " +
                "WHERE rc.CONSTRAINT_SCHEMA = DATABASE() ORDER BY rc.TABLE_NAME, rc.CONSTRAINT_NAME, kcu.ORDINAL_POSITION");
            var checks = query(st,
                "SELECT tc.TABLE_NAME, tc.CONSTRAINT_NAME, tc.ENFORCED, cc.CHECK_CLAUSE " +
                "FROM information_schema.TABLE_CONSTRAINTS tc " +
                "JOIN information_schema.CHECK_CONSTRAINTS cc ON tc.CONSTRAINT_SCHEMA = cc.CONSTRAINT_SCHEMA AND tc.CONSTRAINT_NAME = cc.CONSTRAINT_NAME " +
                "WHERE tc.TABLE_SCHEMA = DATABASE() AND tc.CONSTRAINT_TYPE = 'CHECK' ORDER BY tc.TABLE_NAME, tc.CONSTRAINT_NAME");
            var keywords = query(st, "SELECT WORD FROM information_schema.KEYWORDS WHERE RESERVED = 1 ORDER BY WORD");

            var json = "{\n" +
                "  \"fingerprint\": " + toJsonArray(fp) + ",\n" +
                "  \"tables\": " + toJsonArray(tables) + ",\n" +
                "  \"columns\": " + toJsonArray(columns) + ",\n" +
                "  \"indexes\": " + toJsonArray(indexes) + ",\n" +
                "  \"foreignKeys\": " + toJsonArray(fks) + ",\n" +
                "  \"checks\": " + toJsonArray(checks) + ",\n" +
                "  \"reservedKeywords\": " + toJsonArray(keywords) + "\n" +
                "}\n";
            Files.writeString(outFile, json, StandardCharsets.UTF_8);
            System.out.println("dictionary_export=PASS schema=" + DB + " tables=" + tables.size());
        }
    }
}
