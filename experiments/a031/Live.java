package com.oaknowledgelab.backend.readiness;

import com.oaknowledgelab.backend.persistence.*;
import com.zaxxer.hikari.*;
import java.io.*;
import java.nio.file.*;
import java.sql.*;
import java.util.*;
import java.util.concurrent.*;
import static com.oaknowledgelab.backend.readiness.Window.*;

public class Live {
    static Connection writer, diag;
    static LabPooledConnections primary, verifier;
    static final String[] fields="version distribution server_uuid port hostname datadir page_size row_format schema_name effective_account login_identity sql_mode time_zone isolation_level client_charset connection_charset results_charset connection_collation max_packet fk_checks".split(" ");
    static void log(String s){System.out.println(System.nanoTime()+" "+Thread.currentThread().getName()+" "+s);}
    static LabPooledConnections pool(String name)throws Exception{
        var source=new LabMysqlSource(new com.mysql.cj.jdbc.Driver(),3307,DB,R,()->secrets.get(R),trust.toUri(),()->tp,3000,9000);
        var expected=new HashMap<String,String>();
        try(var c=source.open()){
            var values=identity(c,R,DB);
            for(int i=0;i<20;i++)expected.put(fields[i],values[i]);
            expected.put("server_uuid", "sha256:" + UUID_HASH);
            expected.put("datadir", "sha256:" + DIR);
        }
        var verified=new LabVerifiedConnections(()->{
            var c=source.open();
            try{identity(c,R,DB);return c;}catch(Exception e){c.close();throw e;}
        },expected,(connection,id,login)->id>0&&login.equals(R+"@localhost"));
        return new LabPooledConnections(verified,ds->{
            var config=new HikariConfig();
            config.setPoolName(name);config.setDataSource(ds);
            config.setMinimumIdle(0);config.setMaximumPoolSize(1);config.setConnectionTimeout(2000);
            var h=new HikariDataSource(config);
            return new LabPooledConnections.Pool(){
                public Connection borrow()throws SQLException{return h.getConnection();}
                public void evict(Connection c){h.evictConnection(c);}
                public void close(){log(name+" active="+h.getHikariPoolMXBean().getActiveConnections());h.close();}
            };
        });
    }
    static void denied(Connection c,String sql)throws SQLException{
        try{exec(c,sql);throw new AssertionError();}
        catch(SQLException e){log(sql+" errno="+e.getErrorCode());check(e.getErrorCode()==1142);}
    }
    static String state(Connection c)throws SQLException{
        String id=scalar(c,"SELECT CONNECTION_ID()");
        String v=scalar(c,"SELECT CONCAT(@@transaction_isolation,'/',@@transaction_read_only,'/',@@autocommit)");
        log(id+" "+v+" jdbc="+c.isReadOnly()+"/"+c.getAutoCommit());
        check(v.equals("REPEATABLE-READ/0/1")&&!c.isReadOnly()&&c.getAutoCommit());
        return id;
    }
    static List<Map<String,String>> locks()throws SQLException{
        try(var s=diag.createStatement()){
            var l=query(s,"SELECT ENGINE_TRANSACTION_ID, THREAD_ID, OBJECT_NAME, INDEX_NAME,LOCK_TYPE,LOCK_MODE,LOCK_STATUS,LOCK_DATA FROM performance_schema.data_locks WHERE OBJECT_SCHEMA='"+DB+"'");
            log("locks="+l);return l;
        }
    }
    static void c1()throws Exception{
        exec(writer,"INSERT INTO experiment_principal VALUES ('l38-p','l38-p',1,NOW(),NOW())");
        try{
            String pk="SELECT * FROM experiment_principal WHERE principal_id='l38-p'";
            for(boolean ro:new boolean[]{false,true}){
                var pool=ro?verifier:primary;
                String id;
                try(var c=pool.open()){
                    id=state(c);
                    c.setReadOnly(ro);c.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);c.setAutoCommit(false);
                    try{
                        exec(c,ro?"START TRANSACTION READ ONLY, WITH CONSISTENT SNAPSHOT":"START TRANSACTION READ WRITE");
                        log("jdbc="+c.isReadOnly()+" auto="+c.getAutoCommit()+" session="+scalar(c,"SELECT CONCAT(@@transaction_isolation,'/',@@transaction_read_only)"));
                        if(!ro){
                            check("l38-p".equals(scalar(c,pk+" FOR SHARE")));
                            check(locks().stream().anyMatch(m->"PRIMARY".equals(m.get("INDEX_NAME"))&&"S,REC_NOT_GAP".equals(m.get("LOCK_MODE"))));
                            for(var t:TABLES)exec(c,"SELECT * FROM "+t+" LIMIT 0");
                            denied(c,"UPDATE experiment_principal SET enabled=0 WHERE FALSE");
                            denied(c,"DELETE FROM experiment_principal WHERE FALSE");
                            denied(c,"INSERT INTO experiment_principal SELECT * FROM experiment_principal WHERE FALSE");
                            denied(c,"SELECT * FROM audit_event LIMIT 0");
                            denied(c,"CREATE TABLE audit_event (id INT)");
                            for(var t:List.of("policy_definition","policy_version","acl_version"))
                                denied(writer,"UPDATE "+t+" SET policy_version=1 WHERE FALSE");
                        }else for(var suffix:List.of(" FOR SHARE"," FOR UPDATE")){
                            try{exec(c,pk+suffix);log("RO"+suffix+" accepted");}
                            catch(SQLException e){log("RO"+suffix+" errno="+e.getErrorCode());}
                        }
                    }finally{c.rollback();}
                }
                check(locks().isEmpty());
                try(var c=pool.open()){check(id.equals(state(c)));}
            }
            try(var c=primary.open()){exec(c,"SET time_zone='+01:00'");}
            try(var bad=primary.open()){throw new AssertionError();}
            catch(SQLException e){check(e.getMessage().contains("time_zone"));log("drift rejected");}
            try(var c=primary.open()){state(c);}
            log("C1 PASS");
        }finally{exec(writer,"DELETE FROM experiment_principal WHERE principal_id='l38-p'");}
    }
    public static void main(String[] args){
        try{
            work=Path.of(args[0]);trust=work.resolve("public.p12");
            var in=new BufferedReader(new InputStreamReader(System.in));
            for(var u:List.of(R,W,D))secrets.put(u,in.readLine());
            tp=in.readLine();
            try(var w=connect(W,secrets.get(W),DB);var d=connect(D,secrets.get(D),"");
                var a=pool("primary");var b=pool("verifierReadOnlyPool")){
                writer=w;diag=d;primary=a;verifier=b;
                c1();
                if(!args[1].equals("c1"))Suite.run(args[1]);
            }
        }catch(Throwable e){for(;e!=null;e=e.getCause())report(e);System.exit(1);}
    }
}
