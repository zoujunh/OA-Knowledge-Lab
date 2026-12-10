import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.*;
import java.security.cert.CertificateFactory;
import java.sql.*;
import java.util.*;
import com.mysql.cj.jdbc.Driver;
class A022Provision {
 static String read(BufferedReader in) throws Exception {return new String(Base64.getDecoder().decode(in.readLine()),StandardCharsets.UTF_8);}
 static String sha(byte[] bytes) throws Exception {return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));}
 static String sha(String v) throws Exception {return sha(v.getBytes(StandardCharsets.UTF_8));}
 static void need(boolean ok,String msg){if(!ok)throw new IllegalStateException(msg);}
 static void create(Connection c,String name,String pw) throws Exception {
  try(var s=c.prepareStatement("CREATE USER '"+name+"'@'127.0.0.1' IDENTIFIED BY ? REQUIRE SSL")){
   s.setString(1,pw);s.executeUpdate();
  }
  System.out.println("created="+name);
 }
    static long count(Statement s,String q)throws SQLException {
        try(var rs=s.executeQuery(q)){if(!rs.next())throw new SQLException("Missing count");return rs.getLong(1);}
    }
    static List<String> statements(byte[] bytes,String prefix,int count) {
        var result=new ArrayList<String>();
        var current=new StringBuilder();
        for(String line:new String(bytes,StandardCharsets.UTF_8).split("\\R")){
            if(line.isBlank()||line.stripLeading().startsWith("--"))continue;
            current.append(line).append('\n');
            if(line.stripTrailing().endsWith(";")){
                String s=current.toString().trim();
                need(s.startsWith(prefix)&&s.indexOf(';')==s.length()-1,"unexpected-sql-statement");
                result.add(s.substring(0,s.length()-1));current.setLength(0);
            }
        }
        need(current.length()==0&&result.size()==count,"unexpected-statement-count");
        return result;
    }

 static final String DB = "oa_knowledge_lab_a022";
 static final String MIGRATOR = "oa_a022_migrator";
 static final String RUNTIME = "oa_a022_runtime";
 static final String OBSERVER = "oa_a022_observer";
 static final String MODES = "ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION";
 static final String UUID_SHA = "26c7505239b19f383389ab11cddd87e528352ba712da09ee8af46a31012b7e8b";
 static final String CA_SHA = "b519b8d48f291ef335e7ef770a6b0d80c73a91bb26d46c81f037de72c2552e31";
 static final String DATA_SHA = "fe84ec1f3dd5e7474b54749f3258c067646c8bff18c94d251866fdfc7369de27";
 static final String DB_GRANT = "`oa\\_knowledge\\_lab\\_a022`.*";
 static String stage = "read-input";
 static Connection open(Path trust, String tp, String role, String pass, String schema) throws Exception {
  var p = new Properties();
  p.setProperty("user", role);
  p.setProperty("password", pass);
  p.setProperty("sslMode", "VERIFY_IDENTITY");
  p.setProperty("fallbackToSystemTrustStore", "false");
  p.setProperty("trustCertificateKeyStoreUrl", trust.toUri().toASCIIString());
  p.setProperty("trustCertificateKeyStoreType", "PKCS12");
  p.setProperty("trustCertificateKeyStorePassword", tp);
  p.setProperty("autoReconnect", "false");
  p.setProperty("allowPublicKeyRetrieval", "false");
  p.setProperty("allowLoadLocalInfile", "false");
  p.setProperty("allowMultiQueries", "false");
  p.setProperty("connectTimeout", "5000");
  p.setProperty("socketTimeout", "60000");
  p.setProperty("connectionTimeZone", "+00:00");
  p.setProperty("forceConnectionTimeZoneToSession", "true");
  p.setProperty("connectionCollation", "utf8mb4_0900_ai_ci");
  p.setProperty("characterEncoding", "UTF-8");
  p.setProperty("characterSetResults", "UTF-8");
  var c = new Driver().connect("jdbc:mysql://127.0.0.1:3307/" + (schema == null ? "" : schema), p);
  try (var st = c.createStatement()) {
   try (var rs = st.executeQuery("SELECT @@version,@@version_comment,@@server_uuid,@@port,@@hostname,@@datadir,@@innodb_page_size,DATABASE(),CURRENT_USER(),@@SESSION.sql_mode,@@SESSION.time_zone,@@SESSION.transaction_isolation,@@SESSION.character_set_connection,@@SESSION.collation_connection,@@SESSION.foreign_key_checks,CONNECTION_ID()")) {
    need(rs.next(), "fingerprint");
    need(rs.getString(1).equals("8.4.13") && rs.getString(2).equals("MySQL Community Server - GPL"), "version");
    need(sha(UUID.fromString(rs.getString(3)).toString()).equals(UUID_SHA), "UUID");
    need(rs.getInt(4) == 3307 && rs.getString(5).equalsIgnoreCase(System.getenv("COMPUTERNAME")), "host-port");
    need(sha(Path.of(rs.getString(6)).normalize().toString()).equals(DATA_SHA), "datadir");
    need(rs.getInt(7) == 16384 && Objects.equals(rs.getString(8), schema), "page-schema");
    var account = rs.getString(9);
    need(account.equals(role+"@127.0.0.1") || (schema == null && account.equals(role+"@localhost")), "account");
    need(Set.of(rs.getString(10).split(",")).equals(Set.of(MODES.split(","))), "SQL modes");
    need(rs.getString(11).equals("+00:00") && rs.getString(12).equals("REPEATABLE-READ"), "timezone-isolation");
    need(rs.getString(13).equals("utf8mb4") && rs.getString(14).equals("utf8mb4_0900_ai_ci"), "charset-collation");
    need(rs.getInt(15) == 1 && rs.getLong(16) > 0, "FK-session");
    System.out.println("verified-session="+rs.getLong(16)+" role="+(schema==null?"installation-delegate":role)+" schema="+schema);
   }
   try (var rs = st.executeQuery("SHOW SESSION STATUS LIKE 'Ssl_cipher'")) {
    need(rs.next() && !rs.getString(2).isBlank(), "TLS cipher");
   }
   return c;
  } catch (Exception ex) { c.close(); throw ex; }
 }
 static String account(String role) { return "'"+role+"'@'127.0.0.1'"; }
 static void deny(Statement s, String sql, int... allowed) throws SQLException {
  try { s.execute(sql); } catch (SQLException ex) {
   for (int code : allowed) if (code == ex.getErrorCode()) {
    System.out.println("denied errno="+code+" sqlstate="+ex.getSQLState());
    return;
   }
   throw ex;
  }
  throw new IllegalStateException("permission check unexpectedly succeeded");
 }
 public static void main(String[] args) throws Exception {
  try (var in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8))) {
   String admin=read(in), password=read(in), migrator=read(in), runtime=read(in), observer=read(in), tp=read(in);
   Path ca=Path.of(read(in)), trust=Path.of(read(in)), migrations=Path.of(read(in)), manifest=Path.of(read(in));
   need(admin.matches("[A-Za-z0-9_.-]{1,32}") && !password.isBlank(), "explicit credential");
   stage="verify-fixed-migrations";
   int[] counts={16,8,12,13,11,3,102,15,12};
   var batches=new LinkedHashMap<String,List<String>>();
   for (String row : Files.readAllLines(manifest)) {
    var fields=row.split(" ",2);
    var bytes=Files.readAllBytes(migrations.resolve(fields[1]));
    need(sha(bytes).equals(fields[0]),"migration digest");
    int i=batches.size();
    batches.put(fields[1], statements(bytes, i<6?"CREATE TABLE ":"ALTER TABLE ", counts[i]));
   }
   need(batches.size()==9, "migration files");
   stage="verify-ca";
   byte[] pem=Files.readAllBytes(ca);
   need(sha(pem).equals(CA_SHA), "CA pin");
   var store=KeyStore.getInstance("PKCS12");
   store.load(null,null);
   store.setCertificateEntry("oa-lab-ca", CertificateFactory.getInstance("X.509").generateCertificate(new ByteArrayInputStream(pem)));
   try (var out=Files.newOutputStream(trust, StandardOpenOption.CREATE_NEW)) { store.store(out,tp.toCharArray()); }
   stage="verify-admin";
   try (var c=open(trust,tp,admin,password,null); var st=c.createStatement()) {
    stage="collision-and-grant-mode";
    need(count(st,"SELECT @@GLOBAL.partial_revokes")==0,"grant wildcard mode");
    need(count(st,"SELECT COUNT(*) FROM information_schema.schemata WHERE schema_name='"+DB+"'")==0,"schema exists");
    need(count(st,"SELECT COUNT(*) FROM mysql.user WHERE User IN ('oa_a022_migrator','oa_a022_runtime','oa_a022_observer')")==0,"an A-02.2 account already exists");
    stage="isolated-schema-and-roles";
    st.executeUpdate("CREATE DATABASE "+DB+" CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin");
    create(c,MIGRATOR,migrator);
    create(c,RUNTIME,runtime);
    create(c,OBSERVER,observer);
    st.executeUpdate("GRANT CREATE,ALTER,INDEX,REFERENCES,SELECT ON "+DB_GRANT+" TO "+account(MIGRATOR));
    st.executeUpdate("GRANT SELECT ON "+DB_GRANT+" TO "+account(OBSERVER));
    try (var migration=open(trust,tp,MIGRATOR,migrator,DB); var sql=migration.createStatement()) {
     deny(sql,"SELECT 1 FROM mysql.user LIMIT 0",1142);
     for (var batch : batches.entrySet()) {
      stage=batch.getKey();
      need(count(sql,"SELECT @@SESSION.foreign_key_checks")==1,"FK changed");
      for (String ddl : batch.getValue()) {
       sql.executeUpdate(ddl);
       if (sql.getWarnings()!=null) throw sql.getWarnings();
      }
      System.out.println("migration="+stage+" statements="+batch.getValue().size()+" fk_checks=1");
     }
    }
    stage="runtime-grants-and-migrator-lock";
    st.executeUpdate("REVOKE CREATE,ALTER,INDEX,REFERENCES,SELECT ON "+DB_GRANT+" FROM "+account(MIGRATOR));
    st.executeUpdate("ALTER USER "+account(MIGRATOR)+" ACCOUNT LOCK");
    for (String table : List.of("idempotency_record","idempotency_attempt","transactional_outbox")) {
     st.executeUpdate("GRANT SELECT,INSERT,UPDATE ON "+DB+"."+table+" TO "+account(RUNTIME));
    }
    st.executeUpdate("GRANT SELECT,INSERT ON "+DB+".audit_event TO "+account(RUNTIME));
    st.executeUpdate("GRANT SELECT,INSERT,UPDATE ON "+DB+".logical_document TO "+account(RUNTIME));
    st.executeUpdate("GRANT SELECT,INSERT ON "+DB+".experiment_principal TO "+account(RUNTIME));
   }
   stage="observer-and-runtime-boundaries";
   try (var c=open(trust,tp,OBSERVER,observer,DB);var s=c.createStatement()) {
    long tables=count(s,"SELECT COUNT(*) FROM information_schema.tables WHERE table_schema=DATABASE() AND table_type='BASE TABLE'");
    long fks=count(s,"SELECT COUNT(*) FROM information_schema.referential_constraints WHERE constraint_schema=DATABASE()");
    long composite=count(s,"SELECT COUNT(*) FROM (SELECT table_name,constraint_name FROM information_schema.key_column_usage WHERE constraint_schema=DATABASE() AND referenced_table_name IS NOT NULL GROUP BY table_name,constraint_name HAVING COUNT(*)>1) f");
    long generated=count(s,"SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND extra LIKE '%STORED GENERATED%'");
    need(tables==63 && fks==129 && composite==59 && generated==4,"frozen model counts");
    System.out.printf("tables=%d fk=%d composite_fk=%d stored_generated=%d%n",tables,fks,composite,generated);
    deny(s,"DELETE FROM logical_document WHERE 1=0",1142);
   }
   try (var c=open(trust,tp,RUNTIME,runtime,DB);var s=c.createStatement()) {
    deny(s,"SELECT 1 FROM mysql.user LIMIT 0",1142);
    need(count(s,"SELECT COUNT(*) FROM information_schema.schemata WHERE schema_name IN ('oa_knowledge_lab','oa_knowledge_lab_a021','oa_knowledge_lab_a021_restore')")==0,"protected schema visibility");
    try (var r = s.executeQuery("SELECT SUBSTRING_INDEX(HOST,':',1), USER FROM information_schema.PROCESSLIST WHERE ID=CONNECTION_ID()")) {
     need(r.next() && Set.of("localhost","127.0.0.1").contains(r.getString(1)) && RUNTIME.equals(r.getString(2)),"runtime origin");
     System.out.println("runtime-loopback-host="+r.getString(1));
    }
    try (var r = s.executeQuery("SELECT USER(),@@SESSION.character_set_client,@@SESSION.character_set_connection,@@SESSION.character_set_results,@@SESSION.max_allowed_packet,@@GLOBAL.innodb_default_row_format")) {
     need(r.next(),"runtime-session-values");
     System.out.printf("runtime-login=%s client=%s connection=%s results=%s max_packet=%s row=%s%n",
         r.getString(1),r.getString(2),r.getString(3),r.getString(4),r.getString(5),r.getString(6));
    }
   }
   System.out.println("provision-and-migrate=PASS; admin-closed=true");
  } catch (SQLException ex) {
   System.out.println("STOP stage="+stage+" SQLState="+ex.getSQLState()+" errno="+ex.getErrorCode());
   System.exit(3);
  } catch (Exception ex) {
   System.out.println("STOP stage="+stage+" assertion="+(ex instanceof IllegalStateException?ex.getMessage():ex.getClass().getSimpleName()));
   System.exit(4);
  }
 }
}
