package com.oaknowledgelab.backend.readiness;

import java.sql.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import static com.oaknowledgelab.backend.content.PolicyAclSnapshotDecoder.CapabilityProfile.*;
import static com.oaknowledgelab.backend.readiness.JdbcReadOnlyAuthority.*;
import static com.oaknowledgelab.backend.readiness.ReadAuthorization.Decision.*;
import static com.oaknowledgelab.backend.readiness.Live.*;
import static com.oaknowledgelab.backend.readiness.Window.*;

final class Suite {
    static final Principal P=new Principal("z38p");
    static final String OP="fixture:op:read-body", H=hash("z38"), DOC="z38d";
    static final String POLICY="SELECT * FROM policy_guard WHERE policy_domain_key='z38q' FOR UPDATE";
    static final String MAP="SELECT * FROM principal_mapping_guard WHERE principal_mapping_domain_key='z38m' FOR UPDATE";
    static final String M2=MAP.replace("z38m","z38n");
    static final String ROOT="SELECT * FROM logical_document WHERE logical_document_id='z38d' FOR UPDATE";
    static final String PERSON="SELECT * FROM experiment_principal WHERE principal_id='z38p' FOR UPDATE";
    static final String ROLE="INSERT INTO principal_membership VALUES ('z38p','z38m','ROLE','reader')";
    static final String DROP_ROLE="DELETE FROM principal_membership WHERE principal_id='z38p' AND domain_key='z38m' AND dimension='ROLE' AND member_key='reader'";
    static final String MEMBER="INSERT INTO access_scope_member VALUES ('z38s','ROLE','reader')";
    static final String BIND="INSERT INTO access_scope_binding VALUES ('z38b','z38d','z38s','z38q',1,'active',NOW(),NOW())";
    static final String EXTRA=BIND.replace("z38b","z38x");
    static final String UNBIND="UPDATE access_scope_binding SET status='removed' WHERE binding_id='z38b'";
    static final String RESTORE=UNBIND.replace("removed","active");
    static final String DEP="INSERT INTO principal_mapping_dependency VALUES ('z38m','z38d',1,'"+H+"',NOW(),NOW())";
    static final String DISABLE="UPDATE experiment_principal SET enabled=0 WHERE principal_id='z38p'";
    static final String ENABLE=DISABLE.replace("=0","=1");
    static final String[] keys={"binding_id","acl_version_id","binding_id","access_scope_id","access_scope_id",
        "policy_domain_key","policy_domain_key","policy_domain_key","principal_id","logical_document_id",
        "principal_mapping_domain_key","principal_mapping_domain_key","principal_id","logical_document_id"};
    static void tx(boolean commit,String... sql)throws SQLException{
        writer.setAutoCommit(false);
        try{
            for(var q:sql){log("writer "+q);exec(writer,q);}
            if(commit)writer.commit();else writer.rollback();
            log("writer commit="+commit);
        }finally{writer.rollback();writer.setAutoCommit(true);}
    }
    static void clean()throws SQLException{
        writer.setAutoCommit(false);
        try{
            for(int i=0;i<TABLES.size();i++)exec(writer,"DELETE FROM "+TABLES.get(i)+" WHERE "+keys[i]+" IN ('z38p','z38q','z38m','z38n','z38d','z38a','z38b','z38s','z38x','z38k','z38y')");
            writer.commit();
        }finally{writer.rollback();writer.setAutoCommit(true);}
    }
    static void fixture(String mode)throws SQLException{
        clean();
        log("fixture "+mode);
        String op="{\"capability\":\"fixture:op:read-body\",\"department_allow_set\":[],\"department_mode\":\"UNRESTRICTED\",\"role_allow_set\":[],\"role_mode\":\"UNRESTRICTED\"}";
        String ops=op+(mode.equals("no-content")?"":","+op.replace("read-body","read-content"));
        String raw="{\"operations\":["+ops+"],\"policy_domain_key\":\"z38q\",\"policy_version\":1,\"schema_version\":\"policy-definition-jcs-v1\"}";
        if(mode.equals("space"))raw+=" ";
        if(mode.startsWith("1"))raw=raw.replace(":1,",":"+mode+",");
        if(mode.equals("profile"))raw=raw.replace("read-body","other");
        String ph=hash(raw);
        if(mode.equals("tamper"))raw+=" ";
        String body=mode.equals("hidden")?"DENY":"ALLOW";
        String acl="{\"access_scope_id\":\"z38s\",\"acl_version\":1,\"acl_version_id\":\"z38a\",\"body_visibility\":\""+body+"\",\"department_allow_set\":[],\"department_mode\":\"UNRESTRICTED\",\"logical_document_id\":\"z38d\",\"metadata_visibility\":\"ALLOW\",\"policy_domain_key\":\"z38q\",\"policy_hash\":\""+ph+"\",\"policy_version\":1,\"role_allow_set\":[\"reader\"],\"role_mode\":\"ALLOW_SET\",\"schema_version\":\"acl-snapshot-jcs-v1\"}";
        String ah=hash(acl);
        if(mode.equals("acl-tamper"))acl+=" ";
        writer.setAutoCommit(false);
        try{
            for(var q:List.of(
                "INSERT INTO experiment_principal VALUES ('z38p','z38p',1,NOW(),NOW())",
                "INSERT INTO policy_version VALUES ('z38q',1,'"+ph+"',NOW(),'z38p')",
                "INSERT INTO policy_definition VALUES ('z38q',1,'policy-definition-jcs-v1','"+raw+"','"+ph+"')",
                "INSERT INTO policy_guard VALUES ('z38q',1,'"+ph+"',NOW())",
                "INSERT INTO logical_document VALUES ('z38d','z38','z38','synthetic','z38',1,'"+H+"','z38d',NOW())",
                "INSERT INTO access_scope VALUES ('z38s','z38q','ALLOW_SET','UNRESTRICTED','ALLOW','"+body+"',1)",
                BIND,
                "INSERT INTO acl_version VALUES ('z38a','z38d','z38s','z38q',1,'"+ah+"','"+acl+"',1,'"+ph+"',NOW())",
                "INSERT INTO policy_binding VALUES ('z38k','z38b','z38d','z38s','z38q','z38a',1,'"+ph+"','"+ah+"','active')"))exec(writer,q);
            for(String m:List.of("z38m","z38n")){
                exec(writer,"INSERT INTO principal_mapping_domain VALUES ('"+m+"',1,'"+H+"',NOW())");
                exec(writer,"INSERT INTO principal_mapping_guard VALUES ('"+m+"',1,'"+H+"',NOW())");
            }
            exec(writer,ROLE.replace("z38m","z38n"));
            if(!mode.equals("empty"))exec(writer,ROLE);
            if(!mode.equals("scope-empty"))exec(writer,MEMBER);
            if(!mode.equals("missing"))exec(writer,mode.equals("stale")?DEP.replace(H,hash("stale")):DEP);
            writer.commit();
        }finally{writer.rollback();writer.setAutoCommit(true);}
    }
    static JdbcReadOnlyAuthority service(Trace listener){
        return JdbcReadOnlyAuthority.physical(primary,verifier,A031_ISOLATED_FIXTURE_4,
            event->{log(event);listener.event(event);});
    }
    static Evaluation evaluate(Trace listener){
        var result=service(listener).evaluateWithReceipt(P,DOC,OP,true);
        log("decision="+result.decision());return result;
    }
    static void expect(ReadAuthorization.Decision decision,Trace trace)throws SQLException{
        var result=evaluate(trace);
        check(result.decision()==decision);
        if(decision==ALLOW)check(result.receipt()!=null);
        check(locks().isEmpty());
    }
    static void physical()throws SQLException{
        fixture("good");
        var sequence=List.of("policy_guard","principal_mapping_guard","principal_mapping_domain","experiment_principal",
            "principal_membership","logical_document","access_scope_binding","access_scope","access_scope_member",
            "policy_binding","acl_version","policy_version","policy_definition","principal_mapping_dependency");
        var ids=List.of("'z38q'","'z38m'","'z38m'","'z38p'","'z38p', 'z38m', 'ROLE', 'reader'","'z38d'",
            "'z38b'","'z38s'","'z38s', 'ROLE', 'reader'","'z38k'","'z38a'","'z38q', 1","'z38q', 1","'z38m', 'z38d'");
        var seen=new HashSet<String>();
        var txs=new HashSet<String>();
        expect(ALLOW,e->{
            if(!e.contains("FOR SHARE"))return;
            String table=sequence.get(seen.size());
            check(e.contains("FROM "+table+" "));
            seen.add(table);
            var actual=new HashSet<String>();
            for(var m:locks()){
                txs.add(m.get("THREAD_ID")+"/"+m.get("ENGINE_TRANSACTION_ID"));
                if("TABLE".equals(m.get("LOCK_TYPE"))){check("IS".equals(m.get("LOCK_MODE")));continue;}
                check("PRIMARY".equals(m.get("INDEX_NAME"))&&"S,REC_NOT_GAP".equals(m.get("LOCK_MODE")));
                String t=m.get("OBJECT_NAME");
                check(seen.contains(t)&&actual.add(t)&&ids.get(sequence.indexOf(t)).equals(m.get("LOCK_DATA")));
            }
            check(actual.equals(seen)&&txs.size()==1);
        });
        check(seen.size()==14);log("LIVE-01 10E 10F PASS");
    }
    static void drift(String id,String fixture,ReadAuthorization.Decision decision,String marker,String... changes)throws Exception{
        log(id);fixture(fixture);
        var attempts=new AtomicInteger();
        var drift=new AtomicBoolean();
        expect(decision,e->{
            if(e.equals("afterDiscovery")&&attempts.incrementAndGet()==1)tx(true,changes);
            if(e.equals(marker)){
                drift.set(true);
                for(var m:locks())check(!Set.of("access_scope_binding","principal_mapping_dependency","policy_binding").contains(m.get("OBJECT_NAME")));
            }
        });
        check(drift.get()&&attempts.get()==2);
        log(id+" PASS");
    }
    static void negatives()throws Exception{
        for(var m:List.of("tamper","acl-tamper","space","1.0","1e0","1.5","profile","stale","missing","scope-empty")){
            fixture(m);expect(AUTHORITY_UNAVAILABLE,e->{});
        }
        fixture("empty");expect(NOT_VISIBLE,e->{});
        fixture("hidden");expect(NOT_VISIBLE,e->{});
        fixture("no-content");expect(DENIED,e->{});
        fixture("good");
        check(service(e->{}).evaluate(P,DOC,"fixture:op:restricted-action",true)==DENIED);
        tx(true,PERSON,DISABLE);expect(PRINCIPAL_REQUIRED,e->{});
        tx(true,PERSON,ENABLE);
        check(service(e->{}).evaluate(new Principal("unknown"),DOC,OP,true)==PRINCIPAL_REQUIRED);
        fixture("good");
        tx(true,MAP,M2,ROOT,"UPDATE principal_mapping_dependency SET principal_mapping_domain_key='z38n' WHERE logical_document_id='z38d' AND principal_mapping_domain_key='z38m'");
        tx(true,MAP,PERSON,DROP_ROLE);
        expect(ALLOW,e->{});
        tx(true,M2,PERSON,DROP_ROLE.replace("z38m","z38n"));
        expect(NOT_VISIBLE,e->{});
        fixture("good");
        tx(true,MAP,PERSON,ROLE.replace("'reader'","'zz'"),ROLE.replace("'reader'","'aaaa'"));
        var order=new ArrayList<String>();
        expect(ALLOW,e->{if(e.contains("FROM principal_membership FORCE"))order.add(e);});
        check(order.size()==3&&order.get(0).contains("zz]")&&order.get(1).contains("aaaa]")&&order.get(2).contains("reader]"));
        log("LIVE-04 PASS");
        drift("09A","good",AUTHORITY_UNAVAILABLE,"V2 false",POLICY,ROOT,EXTRA);
        drift("09B/09E","good",AUTHORITY_UNAVAILABLE,"V2 false",MAP,M2,ROOT,DEP.replace("z38m","z38n"));
        drift("09C","good",AUTHORITY_UNAVAILABLE,"V2 false",POLICY,ROOT,UNBIND);
        drift("09D/10B membership","empty",ALLOW,"V1 false",MAP,PERSON,ROLE);
        drift("10B scope","scope-empty",ALLOW,"V2 false",POLICY,MEMBER);
        drift("10B dependency","missing",ALLOW,"V2 incomplete -> complete true",MAP,ROOT,DEP);
        fixture("good");tx(true,POLICY,ROOT,UNBIND);
        AtomicInteger attempts=new AtomicInteger(),rollbacks=new AtomicInteger();
        expect(ALLOW,e->{if(e.equals("afterDiscovery")&&attempts.incrementAndGet()==1)tx(true,POLICY,ROOT,RESTORE);});
        check(attempts.get()==2);
        log("10B binding PASS");
        attempts.set(0);
        expect(AUTHORITY_UNAVAILABLE,e->{
            if(e.equals("afterDiscovery"))tx(true,MAP,PERSON,attempts.incrementAndGet()%2==1?DROP_ROLE:ROLE);
            if(e.equals("t_rb"))rollbacks.incrementAndGet();
        });
        check(attempts.get()==3&&rollbacks.get()==3);log("LIVE-03 09J PASS");
        fixture("good");
        try(var c=verifier.open()){
            begin(c,true);
            String q="SELECT COUNT(*) FROM access_scope_binding WHERE logical_document_id='z38d' AND status='active'";
            try{
                check(scalar(c,q).equals("1"));tx(true,POLICY,ROOT,EXTRA);
                log("09F stale="+scalar(c,q));check(scalar(c,q).equals("1"));
            }finally{c.rollback();}
            begin(c,true);
            try{log("09F fresh="+scalar(c,q));check(scalar(c,q).equals("2"));}finally{c.rollback();}
        }
        log("09F PASS");
        fixture("good");
        tx(true,POLICY,ROOT,"UPDATE policy_binding SET status='removed' WHERE binding_id='z38k'");
        var retry=new AtomicInteger();
        expect(ALLOW,e->{if(e.equals("afterDiscovery")&&retry.incrementAndGet()==1)
            tx(true,POLICY,ROOT,"UPDATE policy_binding SET status='active' WHERE binding_id='z38k'");});
        check(retry.get()==2);log("10B policy binding PASS");
    }

    static void controls()throws Exception{
        fixture("good");
        var gap=new AtomicBoolean();
        check(service(e->{
            if(e.contains("FROM logical_document")&&e.contains("FOR SHARE")){
                gap.set(locks().stream().anyMatch(m->"PRIMARY".equals(m.get("INDEX_NAME"))&&
                    "logical_document".equals(m.get("OBJECT_NAME"))&&m.get("LOCK_MODE").contains("GAP")));
            }
        }).evaluate(P,"a-missing",OP,true)==NOT_VISIBLE);
        check(gap.get()&&locks().isEmpty());log("10A PASS");
        tx(true,POLICY,ROOT,EXTRA);
        for(String pair:List.of("access_scope_binding ix_1","policy_binding ix_2","principal_mapping_dependency ix_1")){
            String[] bits=pair.split(" ");
            try(var c=primary.open()){
                begin(c,false);
                try{
                    String q="SELECT * FROM "+bits[0]+" FORCE INDEX ("+bits[1]+") WHERE logical_document_id='z38d' FOR SHARE";
                    log("negative control "+q);exec(c,q);
                    var graph=locks();
                    check(graph.stream().anyMatch(m->bits[1].equals(m.get("INDEX_NAME"))&&!"S,REC_NOT_GAP".equals(m.get("LOCK_MODE"))));
                    if(bits[0].equals("access_scope_binding"))check(graph.stream().anyMatch(m->"'z38x'".equals(m.get("LOCK_DATA"))));
                }finally{c.rollback();}
            }
        }
        log("10C PASS");
        fixture("good");
        writer.setAutoCommit(false);
        try{
            for(String q:List.of(POLICY,MAP,M2,PERSON,ROOT,EXTRA,
                "INSERT INTO policy_binding SELECT 'z38y',access_binding_id,logical_document_id,access_scope_id,policy_domain_key,acl_version_id,policy_version,policy_hash,acl_hash,status FROM policy_binding WHERE binding_id='z38k'",
                ROLE.replace("'reader'","'other'"),DEP.replace("z38m","z38n"))){
                log("10D "+q);exec(writer,q);locks();
            }
            var graph=locks();
            for(String parent:List.of("access_scope","access_scope_binding","acl_version","principal_mapping_domain"))
                check(graph.stream().anyMatch(m->parent.equals(m.get("OBJECT_NAME"))&&m.get("LOCK_MODE").startsWith("S,")));
        }finally{writer.rollback();writer.setAutoCommit(true);}
        check(locks().isEmpty());log("10D PASS");
    }
    static final ExecutorService workers=Executors.newFixedThreadPool(4);
    static void await(CountDownLatch latch)throws SQLException{
        try{check(latch.await(6,TimeUnit.SECONDS));log("latch released");}
        catch(InterruptedException e){Thread.currentThread().interrupt();throw new SQLException(e);}
    }
    static void waiting(String table)throws SQLException{
        long deadline=System.nanoTime()+TimeUnit.SECONDS.toNanos(4);
        try(var s=diag.createStatement()){
            while(System.nanoTime()<deadline){
                var rows=query(s,"SELECT w.REQUESTING_ENGINE_TRANSACTION_ID,w.BLOCKING_ENGINE_TRANSACTION_ID,w.REQUESTING_THREAD_ID,w.BLOCKING_THREAD_ID,l.OBJECT_NAME,l.LOCK_DATA,l.LOCK_MODE FROM performance_schema.data_lock_waits w JOIN performance_schema.data_locks l ON l.ENGINE_LOCK_ID=w.REQUESTING_ENGINE_LOCK_ID AND l.ENGINE=w.ENGINE WHERE l.OBJECT_SCHEMA='"+DB+"'");
                if(rows.isEmpty())continue;
                log("waits="+rows);locks();
                check(rows.stream().anyMatch(m->table.equals(m.get("OBJECT_NAME"))&&!m.get("REQUESTING_THREAD_ID").equals(m.get("BLOCKING_THREAD_ID"))));
                return;
            }
        }
        throw new AssertionError("wait edge absent");
    }
    static void writerFirst(boolean mapping,boolean commit,boolean timeout)throws Exception{
        fixture("good");
        log("writer first mapping="+mapping+" commit="+commit+" timeout="+timeout);
        var ready=new CountDownLatch(1);
        if(timeout)try(var c=primary.open()){exec(c,"SET SESSION innodb_lock_wait_timeout=2");}
        writer.setAutoCommit(false);
        try{
            for(String sql:mapping?List.of(MAP,PERSON,DROP_ROLE):List.of(POLICY,ROOT,UNBIND)){
                log(sql);exec(writer,sql);
            }
            var reader=workers.submit(()->evaluate(e->{if(e.equals("afterDiscovery"))ready.countDown();}));
            await(ready);waiting(mapping?"principal_mapping_guard":"policy_guard");
            if(timeout)check(reader.get(5,TimeUnit.SECONDS).decision()==AUTHORITY_UNAVAILABLE);
            if(commit)writer.commit();else writer.rollback();
            log("writer released commit="+commit);
            if(!timeout)check(reader.get(6,TimeUnit.SECONDS).decision()==(!commit?ALLOW:mapping?NOT_VISIBLE:AUTHORITY_UNAVAILABLE));
        }finally{
            writer.rollback();writer.setAutoCommit(true);
            if(timeout)try(var c=primary.open()){exec(c,"SET SESSION innodb_lock_wait_timeout=DEFAULT");}
        }
        check(locks().isEmpty());
    }
    static void readerFirst(String phase,String table,ReadAuthorization.Decision after,String... changes)throws Exception{
        fixture("good");
        var ready=new CountDownLatch(1);
        var release=new CountDownLatch(1);
        var reader=workers.submit(()->evaluate(e->{if(e.equals(phase)){ready.countDown();await(release);}}));
        await(ready);
        var mutator=workers.submit(()->{tx(true,changes);return true;});
        try{waiting(table);}finally{release.countDown();}
        check(reader.get(6,TimeUnit.SECONDS).decision()==ALLOW&&mutator.get(6,TimeUnit.SECONDS));
        expect(after,e->{});
    }
    static void output(boolean late)throws Exception{
        fixture("good");
        var initial=evaluate(e->{});
        check(initial.decision()==ALLOW);
        var start=new CountDownLatch(1);
        var done=new CountDownLatch(1);
        var revoke=workers.submit(()->{
            await(start);tx(true,MAP,PERSON,DROP_ROLE);log("t_revoke committed");done.countDown();return true;
        });
        var steps=new ArrayList<String>();
        var authority=service(e->{
            if(e.startsWith("t_")||e.equals("receipt"))steps.add(e.startsWith("t_ret")?"t_ret":e);
            if(e.startsWith("t_eval")||e.equals("receipt")){
                var expected=new HashSet<>(TABLES);
                if(!late)expected.remove("principal_membership");
                for(var row:locks())if("RECORD".equals(row.get("LOCK_TYPE")))check(expected.remove(row.get("OBJECT_NAME")));
                check(expected.isEmpty());
            }
            if(e.equals("t_rb"))check(locks().isEmpty());
            if(e.equals(late?"t_rb":"afterDiscovery")&&start.getCount()>0){start.countDown();await(done);}
        });
        var sink=new java.io.ByteArrayOutputStream(){
            @Override public void write(byte[] bytes,int off,int length){
                super.write(bytes,off,length);
                log("t_out synthetic byte");steps.add("t_out");
            }
        };
        byte[] content={42};
        var result=authority.deliverBody(P,DOC,OP,initial,sha(content),content,sink);
        check(revoke.get()&&sink.size()==(late?1:0)&&result==(late?ALLOW:NOT_VISIBLE));
        if(late)check(steps.equals(List.of("t_eval ALLOW","receipt","t_rb","t_cmp true","t_ret","t_out")));
        log("output late="+late+" bytes="+sink.size()+" "+steps);
        expect(NOT_VISIBLE,e->{});
    }
    static void pools()throws Exception{
        fixture("good");
        var ready=new CountDownLatch(1);
        var release=new CountDownLatch(1);
        var first=workers.submit(()->evaluate(e->{if(e.equals("V1 true")){ready.countDown();await(release);}}));
        await(ready);
        var second=workers.submit(()->evaluate(e->{}));
        try{check(second.get(5,TimeUnit.SECONDS).decision()==AUTHORITY_UNAVAILABLE);}
        finally{release.countDown();}
        check(first.get().decision()==ALLOW);
        var held=new java.util.concurrent.atomic.AtomicReference<Connection>();
        try{
            expect(AUTHORITY_UNAVAILABLE,e->{if(e.equals("afterDiscovery"))held.set(verifier.open());});
        }finally{held.get().close();}
        var barrier=new CyclicBarrier(3);
        var concurrent=new ArrayList<Future<Evaluation>>();
        for(int i=0;i<3;i++)concurrent.add(workers.submit(()->{barrier.await(5,TimeUnit.SECONDS);return evaluate(e->{});}));
        for(var f:concurrent)check(f.get(6,TimeUnit.SECONDS).decision()==ALLOW);
        check(locks().isEmpty());log("09I PASS");
    }
    static void races()throws Exception{
        for(boolean mapping:List.of(false,true))for(boolean commit:List.of(true,false))writerFirst(mapping,commit,false);
        writerFirst(true,false,true);
        readerFirst("V1 true","principal_mapping_guard",NOT_VISIBLE,MAP,PERSON,DROP_ROLE);
        readerFirst("V2 true","policy_guard",AUTHORITY_UNAVAILABLE,POLICY,ROOT,EXTRA);
        readerFirst("V2 true","logical_document",AUTHORITY_UNAVAILABLE,M2,ROOT,DEP.replace("z38m","z38n"));
        readerFirst("V1 true","experiment_principal",PRINCIPAL_REQUIRED,M2,PERSON,DISABLE);
        log("02 07 08 09G 09H waiting cases PASS");
        fixture("good");
        var first=evaluate(e->{});
        var sink=new java.io.ByteArrayOutputStream();
        byte[] body={42};
        var service=service(e->{});
        check(service.deliverBody(P,DOC,OP,first,hash("other"),body,sink)==AUTHORITY_UNAVAILABLE);
        tx(true,POLICY,ROOT,"UPDATE access_scope_binding SET binding_version=2 WHERE binding_id='z38b'");
        check(service.deliverBody(P,DOC,OP,first,sha(body),body,sink)==AUTHORITY_UNAVAILABLE&&sink.size()==0);
        log("content drift and rebinding zero bytes PASS");
        output(false);output(true);
        log("05 09K 10H PASS");
        pools();
    }
    static void run(String mode)throws Exception{
        try{
            physical();negatives();controls();races();log("suite complete");
        }finally{workers.shutdownNow();check(workers.awaitTermination(12,TimeUnit.SECONDS));clean();}
    }
}
