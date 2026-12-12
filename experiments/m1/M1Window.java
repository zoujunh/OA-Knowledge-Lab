package com.oaknowledgelab.backend.readiness;

import com.oaknowledgelab.backend.persistence.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.*;
import java.sql.*;
import java.util.*;
import java.util.concurrent.TimeUnit;

/** One M1 window. Admin credentials stay in this process and the child receives temporary role secrets via stdin. */
public class M1Window {
    static final String DB="oa_knowledge_lab_m1", R="oa_m1r2_a031_readonly", W="oa_m1r2_fixture_writer",
        D="oa_m1r2_diagnostic", O="oa_m1r2_observer";
    static final String RUNTIME = "oa_m1r2_a022_runtime", RECEIVER = "oa_m1r2_receiver";
    static final List<String> ACCOUNTS = List.of(RUNTIME, RECEIVER, R, W, O, D);
    static final List<String> ORIGINAL = List.of("oa_m1_migrator","oa_m1_a022_runtime","oa_m1_receiver",
            "oa_m1_a031_readonly","oa_m1_fixture_writer","oa_m1_observer","oa_m1_diagnostic");
    static final List<String> CLEANUP = List.of("transactional_inbox", "transactional_outbox", "publication_event", "search_index_generation",
            "wiki_build", "wiki_page", "topic_generation", "audit_event",
            "idempotency_attempt", "idempotency_record", "policy_binding", "acl_version",
            "access_scope_binding", "access_scope_member", "access_scope", "policy_guard",
            "policy_definition", "policy_version", "principal_membership", "principal_mapping_dependency",
            "principal_mapping_guard", "principal_mapping_domain", "experiment_principal", "logical_document");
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
    static void grants(Connection a,String u)throws SQLException{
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
    static void empty() throws Exception {
        try (var c=connect(O,secrets.get(O),DB)) { requireEmpty(c); }
    }
    static void requireEmpty(Connection c) throws SQLException {
        try (var statement = c.createStatement()) {
            var tables = query(statement, "SELECT TABLE_NAME FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_TYPE='BASE TABLE' ORDER BY TABLE_NAME");
            check(tables.size() == 64);
            boolean empty = true;
            for (var row : tables) {
                String table = row.get("TABLE_NAME");
                check(table.matches("[a-z_0-9]+"));
                String count = scalar(c, "SELECT COUNT(*) FROM " + table);
                System.out.println(table + " count=" + count);
                empty &= "0".equals(count);
            }
            check(empty);
        }
    }
    static void reconcile(String input, String output) throws Exception {
        var node = new ProcessBuilder(System.getenv("LOCALAPPDATA")
                +"/OA-C01-Runtime/node-v24.24.0-win-x64/node.exe",
                "backend/db/reconcile-physical-dictionary.mjs","--inbox64", work.resolve(input).toString(),
                work.resolve(output).toString()).redirectErrorStream(true)
                .redirectOutput(work.resolve(output+".log").toFile()).start();
        try {
            check(node.waitFor(20, TimeUnit.SECONDS) && node.exitValue() == 0);
        } finally {
            if (node.isAlive()) node.destroyForcibly().waitFor();
        }
    }
    static void run(Connection a)throws Exception {
        check("1".equals(scalar(a,"SELECT COUNT(*) FROM information_schema.SCHEMATA WHERE SCHEMA_NAME='"+DB
                +"' AND DEFAULT_CHARACTER_SET_NAME='utf8mb4' AND DEFAULT_COLLATION_NAME='utf8mb4_0900_bin'")));
        for (String u : ACCOUNTS) check("0".equals(scalar(a,"SELECT COUNT(*) FROM mysql.user WHERE user='"+u+"'")));
        check("0".equals(scalar(a,"SELECT COUNT(*) FROM mysql.user WHERE LEFT(user,8)='oa_m1r2_'")));
        exec(a, "USE " + DB);
        verifyClosed(a, ORIGINAL);
        requireEmpty(a);
        exportDictionary(a, work.resolve("dictionary.json"));
        reconcile("dictionary.json", "diff.json");
        System.out.println("M1 REUSE preflight PASS: 20 fields, pinned TLS, 64 empty tables, dictionary, original accounts");
        for (String u : ACCOUNTS) {
            String pw=random();
            exec(a,"CREATE USER "+account(u)+" IDENTIFIED BY '"+pw+"' REQUIRE SSL");
            secrets.put(u,pw);
        }
        grant(a,O,"SELECT",DB+".*");
        for (var t : TABLES) grant(a,R,"SELECT",DB+"."+t);
        var mutable = new LinkedHashSet<>(TABLES);
        var immutable = Set.of("acl_version", "policy_version", "policy_definition",
                "audit_event", "publication_event", "transactional_inbox");
        mutable.removeAll(immutable);
        mutable.addAll(List.of("idempotency_record", "idempotency_attempt", "transactional_outbox",
                "search_index_generation", "topic_generation"));
        for (var t : mutable) grant(a,W,"SELECT, INSERT, UPDATE, DELETE",DB+"."+t);
        for (var t : immutable) grant(a,W,"SELECT, INSERT, DELETE",DB+"."+t);
        // Proposed D-M1-03 supplement. Only reached by the separately approved live entry.
        grant(a,W,"INSERT, DELETE",DB+".wiki_page");
        grant(a,W,"SELECT, INSERT, UPDATE, DELETE",DB+".wiki_build");
        for (var t : List.of("idempotency_record", "idempotency_attempt", "transactional_outbox", "logical_document"))
            grant(a,RUNTIME,"SELECT, INSERT, UPDATE",DB+"."+t);
        grant(a,RUNTIME,"SELECT, INSERT",DB+".audit_event");
        grant(a,RECEIVER,"SELECT, INSERT",DB+".transactional_inbox");
        for (var t : List.of("transactional_outbox", "search_index_generation"))
            grant(a,RECEIVER,"SELECT, UPDATE",DB+"."+t);
        for (var t : List.of("topic_generation", "publication_event", "policy_guard", "principal_mapping_guard", "wiki_build"))
            grant(a,RECEIVER,"SELECT",DB+"."+t);
        grant(a,D,"SELECT","performance_schema.data_locks");
        grant(a,D,"SELECT","performance_schema.data_lock_waits");
        for (var u : ACCOUNTS) grants(a,u);
        empty();
        String classPath = System.getProperty("java.class.path");
        for (int attempt = 1;; attempt++) {
            try {
                executeAttempt(classPath, work.resolve("joint-" + attempt + ".log"));
                return;
            } catch (Exception failed) {
                report(failed);
                if (attempt >= 3 || failed instanceof IllegalStateException || failed.getSuppressed().length != 0) throw failed;
                empty();
                Path nextStage = work.resolveSibling("retry-" + (attempt + 1));
                Path ready = work.resolve("retry-" + (attempt + 1) + ".ready");
                System.out.println("M1 joint attempt " + attempt + " ended; waiting for a staged corrective retry or stop");
                long deadline = System.nanoTime() + TimeUnit.MINUTES.toNanos(4);
                while (!Files.isRegularFile(ready)) {
                    if (Files.exists(work.resolve("stop")) || System.nanoTime() > deadline) throw failed;
                    Thread.sleep(250);
                }
                classPath = Files.readString(nextStage.resolve("classpath.txt"));
                var preflight = new ProcessBuilder(ProcessHandle.current().info().command().orElseThrow(),
                        "-cp", classPath, M1Window.class.getName(), nextStage.toString(), "--preflight")
                        .redirectErrorStream(true)
                        .redirectOutput(work.resolve("retry-" + (attempt + 1) + "-preflight.log").toFile()).start();
                try {
                    check(preflight.waitFor(15, TimeUnit.SECONDS) && preflight.exitValue() == 0);
                } finally {
                    if (preflight.isAlive()) preflight.destroyForcibly().waitFor();
                }
            }
        }
    }

    static void executeAttempt(String classPath, Path log) throws Exception {
        Process child = null;
        Exception liveFailure = null;
        try {
            try (var c = connect(W,secrets.get(W),DB)) {
                for (var sql : Files.readString(Path.of("experiments/m1/fixture.sql")).split(";"))
                    if (!sql.isBlank()) exec(c,sql);
            }

            child = new ProcessBuilder(ProcessHandle.current().info().command().orElseThrow(),
                "-cp", classPath,
                "com.oaknowledgelab.backend.readiness.M1JointMysqlRuntimeTest", trust.toString())
                .redirectOutput(log.toFile()).redirectErrorStream(true).start();
            try {
                try (var out = new PrintWriter(child.getOutputStream())) {
                    for (var u : List.of(RUNTIME, RECEIVER, R, W, D)) out.println(secrets.get(u));
                    out.println(tp);
                    if (out.checkError()) throw new IOException("Joint child credential handoff failed");
                }
                if (!child.waitFor(120, TimeUnit.SECONDS)) throw new IOException("Joint child timed out");
                long markers = Files.readAllLines(log).stream().filter("M1_JOINT_PASS cases=11"::equals).count();
                assertChildResult(child.exitValue(), markers);
            } finally {
                if (child.isAlive()) {
                    child.destroyForcibly();
                    if (!child.waitFor(10, TimeUnit.SECONDS)) throw new IOException("Joint child did not terminate");
                }
            }
        } catch (Exception failed) {
            liveFailure = failed;
            throw failed;
        } finally {
            if (child != null && child.isAlive()) {
                System.out.println("M1 cleanup BLOCKED: joint child did not stop");
                throw new IllegalStateException("Unsafe to clean the schema with a live child", liveFailure);
            }
            Exception cleanupFailure = null;
            try (var c = connect(W,secrets.get(W),DB)) {
                c.setAutoCommit(false);
                try {
                    exec(c,"UPDATE topic_generation SET active_build_id=NULL, active_index_generation_id=NULL, availability_state='unavailable'");
                    exec(c,"UPDATE wiki_build SET candidate_index_generation_id=NULL, candidate_index_hash=NULL");
                    exec(c,"UPDATE idempotency_record SET current_attempt_id=NULL, attempt_count=0, status='processing', lease_expires_at=UTC_TIMESTAMP(6), result_ref=NULL, failure_code=NULL");
                    exec(c,"UPDATE idempotency_attempt SET outcome_audit_event_id=NULL, attempt_status='processing', finished_at=NULL, outcome_code=NULL");
                    for (var table : CLEANUP) exec(c,"DELETE FROM " + table);
                    c.commit();
                } finally {
                    c.rollback();
                }
            } catch (Exception failed) {
                cleanupFailure = failed;
            }
            try {
                empty();
            } catch (Exception failed) {
                if (cleanupFailure == null) cleanupFailure = failed;
                else cleanupFailure.addSuppressed(failed);
            }
            if (cleanupFailure != null) {
                System.out.println("M1 cleanup or 64-table audit FAIL");
                if (liveFailure != null) liveFailure.addSuppressed(cleanupFailure);
                else throw cleanupFailure;
            }
        }
    }
    static void assertChildResult(int status, long markers) throws IOException {
        if (status != 0 || markers != 1) {
            throw new IOException("Joint child exit=" + status + ", completion records=" + markers);
        }
    }

    static void auditClosed(Connection admin) throws Exception {
        exec(admin, "USE " + DB);
        requireEmpty(admin);
        verifyClosed(admin, ORIGINAL);
        verifyClosed(admin, ACCOUNTS);
        exportDictionary(admin, work.resolve("post-dictionary.json"));
        reconcile("post-dictionary.json", "post-diff.json");
        System.out.println("M1 independent post-window audit PASS");
    }

    static void verifyClosed(Connection admin, List<String> accounts) throws SQLException {
        for (var user : accounts) {
            check("1".equals(scalar(admin, "SELECT COUNT(*) FROM mysql.user WHERE user='"+user+"'")));
            grants(admin, user);
            check("Y/ANY".equals(scalar(admin, "SELECT CONCAT(account_locked,'/',ssl_type) FROM mysql.user WHERE user='"+user+"' AND host='127.0.0.1'")));
            try (var s = admin.createStatement(); var rows = s.executeQuery("SHOW GRANTS FOR " + account(user))) {
                check(rows.next() && rows.getString(1).startsWith("GRANT USAGE ON *.*") && !rows.next());
            }
        }
    }
    static void report(Throwable e){
        System.out.println(e.getClass().getName()+" errno="+(e instanceof SQLException s?s.getErrorCode():0));
        if (e instanceof IOException) System.out.println(e.getMessage());
        for(var frame:e.getStackTrace())if(frame.getClassName().startsWith("com.oaknowledgelab"))System.out.println(frame);
    }
    public static void main(String[] args){
        try{
            if (args.length != 2) throw new IllegalArgumentException("Expected staged directory and explicit mode");
            boolean cleanProbe = "--preflight-clean-probe".equals(args[1]);
            if (cleanProbe) {
                System.out.println("M1 staged JVM waiting for clean");
                if (!"target removed".equals(new BufferedReader(new InputStreamReader(System.in)).readLine())) {
                    throw new IOException("Missing offline clean-probe signal");
                }
            }
            work = M1StagedPreflight.verify(Path.of(args[0]));
            if (cleanProbe || "--preflight".equals(args[1])) {
                assertChildResult(0, 1);
                for (long[] failure : new long[][]{{1,1},{0,0},{0,2}}) {
                    try {
                        assertChildResult((int) failure[0], failure[1]);
                        throw new AssertionError("Accepted failed child");
                    } catch (IOException expected) {
                        System.out.println(expected.getMessage());
                    }
                }
                System.out.println("M1 staged classpath and child exit assertions PASS");
                return;
            }
            boolean audit = "--audit".equals(args[1]);
            if (!audit && !"--approved-reuse-window".equals(args[1])) throw new IllegalArgumentException("Unrecognized window mode");
            trust=work.resolve("public.p12");tp=random();
            byte[] pem=Files.readAllBytes(Path.of(System.getenv("LOCALAPPDATA"),"OA-A021-Local-Authorization/lab-staging/ca-cert.pem"));
            check(sha(pem).equals("b519b8d48f291ef335e7ef770a6b0d80c73a91bb26d46c81f037de72c2552e31"));
            var store=KeyStore.getInstance("PKCS12");store.load(null,null);
            var cert = java.security.cert.CertificateFactory.getInstance("X.509").generateCertificate(new ByteArrayInputStream(pem));
            check(sha(cert.getEncoded()).equals("e79c2cf08355c72dbfb3fa0b42925ab4bf4938890408c8ba48a04f958afce300"));
            store.setCertificateEntry("oa-lab-ca", cert);
            try(var out=Files.newOutputStream(trust)){store.store(out,tp.toCharArray());}
            var console = Objects.requireNonNull(System.console(), "Secure console required");
            String user = console.readLine("MySQL84Lab delegated account: ");
            char[] entered = console.readPassword("MySQL84Lab delegated password: ");
            if (entered == null) throw new IllegalStateException("Delegate unavailable");
            String pw;
            try { pw = new String(entered); }
            finally { Arrays.fill(entered, '\0'); }
            try(var a=connect(user,pw,"")){
                if (audit) {
                    try (var log = new PrintStream(Files.newOutputStream(work.resolve("post-window-audit.log")), true, StandardCharsets.UTF_8)) {
                        var original = System.out;
                        try { System.setOut(log); auditClosed(a); }
                        finally { System.setOut(original); }
                    }
                    return;
                }
                Exception failure = null;
                try (var log = new PrintStream(Files.newOutputStream(work.resolve("window.log")), true, StandardCharsets.UTF_8)) {
                    var original = System.out;
                    try {
                        System.setOut(log);
                        run(a);
                    } catch (Exception failed) {
                        report(failed);
                        failure = failed;
                    } finally {
                        for (var u : ACCOUNTS) {
                            if (!secrets.containsKey(u)) continue;
                            try (var cleanup = connect(user, pw, "")) {
                                lock(cleanup, u);
                            } catch (Exception closure) {
                                report(closure);
                                if (failure == null) failure = closure;
                                else failure.addSuppressed(closure);
                            }
                        }
                        System.setOut(original);
                    }
                }
                if (failure != null) throw failure;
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

    static void exportDictionary(Connection c, Path outFile) throws Exception {
        try(var st=c.createStatement()) {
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
