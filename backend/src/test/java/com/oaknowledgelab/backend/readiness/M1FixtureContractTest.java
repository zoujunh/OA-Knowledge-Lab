package com.oaknowledgelab.backend.readiness;

import com.oaknowledgelab.backend.content.ContentSha256;
import com.oaknowledgelab.backend.content.PolicyAclSnapshotDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import static com.oaknowledgelab.backend.content.PolicyAclSnapshotDecoder.*;
import static org.junit.jupiter.api.Assertions.*;

class M1FixtureContractTest {
    @Test
    void stagedFixtureHasMatchingCanonicalPolicyAndAclForBothReadLayers() throws Exception {
        String sql = Files.readString(Path.of("../experiments/m1/fixture.sql"));
        byte[] policy = canonicalBytes(sql, "policy_definition");
        byte[] acl = canonicalBytes(sql, "acl_version");
        String policyHash = ContentSha256.digest(policy);
        String aclHash = ContentSha256.digest(acl);
        assertTrue(sql.lines().filter(line -> line.startsWith("INSERT INTO policy_binding "))
                .anyMatch(line -> line.contains(policyHash) && line.contains(aclHash)));
        var identity = new PolicyIdentity("m1-synthetic-policy", 2, policyHash);
        var decoder = new PolicyAclSnapshotDecoder(CapabilityProfile.A031_ISOLATED_FIXTURE_4);
        assertEquals(Set.of("fixture:op:read-content", "fixture:op:read-metadata"),
                decoder.decodePolicy(policy, POLICY_SCHEMA, identity).operations().keySet());
        var scope = new Rule(new Dimension(Mode.ALLOW_SET, Set.of("reader")),
                new Dimension(Mode.UNRESTRICTED, Set.of()));
        var expected = new Acl(new AclIdentity("m1-scope", 1, "m1-acl", "m1-synthetic-document", identity),
                Visibility.ALLOW, Visibility.ALLOW, scope);
        assertEquals(expected, decoder.decodeAcl(acl, aclHash, expected));
    }

    private static byte[] canonicalBytes(String sql, String table) {
        var line = sql.lines().filter(value -> value.startsWith("INSERT INTO " + table + " ")).findFirst().orElseThrow();
        var matcher = Pattern.compile("'(\\{.*\\})'").matcher(line);
        assertTrue(matcher.find(), table);
        return matcher.group(1).getBytes(StandardCharsets.UTF_8);
    }
}
