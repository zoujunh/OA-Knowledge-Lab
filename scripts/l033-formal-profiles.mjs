// Byte-local rules from P01-02 V0.2.4–V0.2.7 and WP-05 §6.1.
import { createHash } from 'node:crypto';

export function verifyRelationships(profile, tree, canonicalize, require) {
  const unique = (rows, identity) => new Set(rows.map(identity)).size === rows.length;
  const hash = value => createHash('sha256').update(canonicalize(value), 'utf8').digest('hex');
  switch (profile) {
    case 'claim-inventory-jcs-v2': {
      const sections = new Map(tree.section_inventory.map(row => [row.section_version_id, row]));
      const claimsPerSection = new Map();
      for (const row of sections.values()) require(row.start_cp <= row.end_cp);
      for (const claim of tree.claims) {
        const id = claim.section_version_id;
        const section = sections.get(id);
        require(section && section.start_cp <= claim.start_cp && claim.start_cp < claim.end_cp
          && claim.end_cp <= section.end_cp);
        claimsPerSection.set(id, (claimsPerSection.get(id) ?? 0) + 1);
      }
      require(tree.claim_count === tree.claims.length && tree.section_count === sections.size);
      for (const [id, row] of sections) require(row.claim_count === (claimsPerSection.get(id) ?? 0));
      break;
    }
    case 'amendment-scope-manifest-jcs-v2': {
      const refs = { source: new Set(), target: new Set() };
      for (const row of tree.entries) {
        require(row.relation_id === tree.relation_id);
        const target = ['added', 'mapped', 'carried_forward'].includes(row.disposition);
        for (const [side, applies] of [['source', row.disposition !== 'added'], ['target', target]]) {
          const [document, section, key, digest] = ['document_version_id', 'section_version_id', 'claim_key',
            'claim_text_sha256'].map(field => row[side + '_' + field]);
          if (applies) {
            require([document, section, key, digest].every(v => v !== null));
            const id = JSON.stringify([document, section, key]);
            require(!refs[side].has(id));
            refs[side].add(id);
          } else require([document, section, key, digest].every(v => v === null));
        }
        require(!target || row.evidence_anchor_refs.length !== 0);
        require(row.disposition !== 'carried_forward' || row.source_claim_text_sha256 === row.target_claim_text_sha256);
      }
      require(refs.source.size === tree.source_claim_count && refs.target.size === tree.target_claim_count);
      break;
    }
    case 'source-mapping-manifest-jcs-v3': {
      const document = tree.logical_document_id;
      for (const rows of [tree.document_versions, tree.access_scope_bindings, tree.policy_bindings]) {
        require(rows.every(row => row.logical_document_id === document));
      }
      const scopes = new Map();
      for (const relation of tree.relations) {
        require(relation.relation_type === 'related' || relation.effective_at !== null);
        if (relation.relation_type === 'partial_amends' && relation.validation_status === 'validated') {
          require(relation.scope_manifest_hash !== null);
          scopes.set(relation.relation_id, relation.scope_manifest_hash);
        }
      }
      for (const scope of tree.amendment_scope_refs) {
        if (scope.scope_validation_status !== 'validated') continue;
        require(Object.values(scope).every(value => value !== null));
        require(scopes.get(scope.relation_id) === scope.scope_manifest_hash);
        scopes.delete(scope.relation_id);
      }
      require(scopes.size === 0);
      break;
    }
    case 'topic-mapping-manifest-jcs-v1':
      require(unique(tree.source_topic_mappings, row => row.document_version_id));
      break;
    case 'build-source-snapshot-jcs-v3': {
      require(tree.topic_key === tree.topic_mapping_snapshot.topic_key);
      const used = new Set(tree.sources.map(row => row.logical_document_id));
      require(used.size > 0 && used.size === tree.source_mapping_snapshots.length);
      require(tree.source_mapping_snapshots.every(row => used.has(row.logical_document_id)));
      require(unique(tree.sources, row => row.mapping_id));
      for (const row of tree.sources) {
        const { snapshot_entry_hash, ...projection } = row;
        require(row.mapping_id === row.source_entry_key && hash(projection) === snapshot_entry_hash);
      }
      break;
    }
    case 'model-runtime-identity-jcs-v2': {
      const model = tree.model_repository + '@' + tree.model_revision;
      require(!tree.model_repository.includes('@') && !tree.model_revision.includes('@') && [...model].length <= 191);
      const { mode, algorithm, precision, implementation, implementation_version } = tree.backend_normalization;
      if (mode === 'none') {
        require([algorithm, precision, implementation, implementation_version].every(v => v === null));
      } else {
        require(algorithm !== null && implementation !== null && implementation_version !== null);
        const keys = ['input', 'accumulation', 'output'];
        require(precision !== null && typeof precision === 'object' && Object.keys(precision).length === keys.length
          && keys.every(key => typeof precision[key] === 'string' && precision[key].length > 0));
      }
      break;
    }
    default:
      throw new Error('Unknown formal profile ' + profile);
  }
}
