-- WP-07 §5.2, DB-02. Create only. Apply by ascending batch; no business writes.

CREATE TABLE `topic_mapping_manifest` (
  `topic_key` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `topic_mapping_version` BIGINT UNSIGNED NOT NULL DEFAULT 0,
  `topic_mapping_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `updated_at` DATETIME(6) NOT NULL,
  PRIMARY KEY (`topic_key`),
  CONSTRAINT ck_22_1 CHECK (CHAR_LENGTH(topic_key) BETWEEN 1 AND 64),
  CONSTRAINT ck_22_2 CHECK (topic_mapping_version <= 9007199254740991)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `source_topic_mapping` (
  `mapping_id` VARCHAR(128) NOT NULL,
  `topic_key` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `logical_document_id` VARCHAR(128) NOT NULL,
  `document_version_id` VARCHAR(128) NOT NULL,
  `mapping_version` BIGINT UNSIGNED NOT NULL,
  `member_state` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL DEFAULT 'active',
  `created_at` DATETIME(6) NOT NULL,
  `changed_at` DATETIME(6) NOT NULL,
  `active_document_version_id` VARCHAR(128) GENERATED ALWAYS AS (CASE WHEN member_state='active' THEN document_version_id ELSE NULL END) STORED,
  PRIMARY KEY (`mapping_id`),
  UNIQUE KEY uk_1 (`topic_key`, `active_document_version_id`),
  UNIQUE KEY uk_2 (`topic_key`, `mapping_id`),
  CONSTRAINT ck_23_1 CHECK (member_state IN ('active','removed')),
  CONSTRAINT ck_23_2 CHECK (CHAR_LENGTH(topic_key) BETWEEN 1 AND 64),
  CONSTRAINT ck_23_3 CHECK (mapping_version <= 9007199254740991),
  CONSTRAINT ck_23_4 CHECK (mapping_version>0)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `topic_mapping_manifest_snapshot` (
  `topic_key` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `topic_mapping_version` BIGINT UNSIGNED NOT NULL,
  `schema_version` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `topic_mapping_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `manifest_jcs_bytes` MEDIUMBLOB NOT NULL,
  `created_at` DATETIME(6) NOT NULL,
  PRIMARY KEY (`topic_key`, `topic_mapping_version`),
  UNIQUE KEY uk_1 (`topic_key`, `topic_mapping_version`, `topic_mapping_hash`),
  CONSTRAINT ck_24_1 CHECK (CHAR_LENGTH(topic_key) BETWEEN 1 AND 64),
  CONSTRAINT ck_24_2 CHECK (topic_mapping_version <= 9007199254740991)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `claim_inventory` (
  `inventory_id` VARCHAR(128) NOT NULL,
  `document_version_id` VARCHAR(128) NOT NULL,
  `inventory_version` BIGINT UNSIGNED NOT NULL,
  `schema_version` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `inventory_creator_principal_id` VARCHAR(128) NOT NULL,
  `canonical_text_sha256` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `normalization_version` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `section_count` BIGINT UNSIGNED NOT NULL,
  `claim_count` BIGINT UNSIGNED NOT NULL,
  `inventory_manifest_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `inventory_manifest_jcs_bytes` MEDIUMBLOB NOT NULL,
  `attestation_version` BIGINT UNSIGNED NOT NULL DEFAULT 0,
  `current_attestation_id` VARCHAR(128) NULL DEFAULT NULL,
  `created_at` DATETIME(6) NOT NULL,
  PRIMARY KEY (`inventory_id`),
  UNIQUE KEY uk_1 (`document_version_id`, `inventory_version`),
  UNIQUE KEY uk_2 (`document_version_id`, `inventory_id`, `inventory_version`),
  UNIQUE KEY uk_3 (`inventory_id`, `inventory_version`, `inventory_manifest_hash`),
  UNIQUE KEY uk_4 (`inventory_id`, `document_version_id`),
  CONSTRAINT ck_25_1 CHECK (schema_version='claim-inventory-jcs-v2'),
  CONSTRAINT ck_25_2 CHECK ((current_attestation_id IS NULL AND attestation_version=0) OR (current_attestation_id IS NOT NULL AND attestation_version>0)),
  CONSTRAINT ck_25_3 CHECK (inventory_version <= 9007199254740991),
  CONSTRAINT ck_25_4 CHECK (inventory_version>0),
  CONSTRAINT ck_25_5 CHECK (section_count <= 9007199254740991),
  CONSTRAINT ck_25_6 CHECK (claim_count <= 9007199254740991),
  CONSTRAINT ck_25_7 CHECK (attestation_version <= 9007199254740991)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `claim_inventory_section` (
  `inventory_id` VARCHAR(128) NOT NULL,
  `document_version_id` VARCHAR(128) NOT NULL,
  `section_version_id` VARCHAR(128) NOT NULL,
  `canonical_text_sha256` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `start_cp` BIGINT UNSIGNED NOT NULL,
  `end_cp` BIGINT UNSIGNED NOT NULL,
  `claim_count` BIGINT UNSIGNED NOT NULL,
  PRIMARY KEY (`inventory_id`, `section_version_id`),
  UNIQUE KEY uk_1 (`inventory_id`, `section_version_id`, `document_version_id`),
  CONSTRAINT ck_26_1 CHECK (start_cp <= 9007199254740991),
  CONSTRAINT ck_26_2 CHECK (end_cp <= 9007199254740991),
  CONSTRAINT ck_26_3 CHECK (claim_count <= 9007199254740991),
  CONSTRAINT ck_26_4 CHECK (start_cp < end_cp)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `claim_inventory_claim` (
  `inventory_id` VARCHAR(128) NOT NULL,
  `section_version_id` VARCHAR(128) NOT NULL,
  `document_version_id` VARCHAR(128) NOT NULL,
  `claim_key` VARCHAR(128) NOT NULL,
  `start_cp` BIGINT UNSIGNED NOT NULL,
  `end_cp` BIGINT UNSIGNED NOT NULL,
  `claim_text_sha256` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `evidence_anchor_id` VARCHAR(128) NOT NULL,
  PRIMARY KEY (`inventory_id`, `section_version_id`, `claim_key`),
  UNIQUE KEY uk_1 (`inventory_id`, `section_version_id`, `claim_key`, `claim_text_sha256`, `document_version_id`),
  CONSTRAINT ck_27_1 CHECK (start_cp <= 9007199254740991),
  CONSTRAINT ck_27_2 CHECK (end_cp <= 9007199254740991),
  CONSTRAINT ck_27_3 CHECK (start_cp < end_cp)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `claim_inventory_attestation` (
  `attestation_id` VARCHAR(128) NOT NULL,
  `inventory_id` VARCHAR(128) NOT NULL,
  `inventory_version` BIGINT UNSIGNED NOT NULL,
  `inventory_manifest_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `attestation_version` BIGINT UNSIGNED NOT NULL,
  `reviewer_principal_id` VARCHAR(128) NOT NULL,
  `attested_at` DATETIME(6) NOT NULL,
  `result` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `review_note_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  PRIMARY KEY (`attestation_id`),
  UNIQUE KEY uk_1 (`inventory_id`, `attestation_version`),
  UNIQUE KEY uk_2 (`inventory_id`, `attestation_id`, `attestation_version`),
  UNIQUE KEY uk_3 (`inventory_id`, `inventory_version`, `inventory_manifest_hash`, `attestation_id`),
  CONSTRAINT ck_28_1 CHECK (result IN ('complete','incomplete','rejected')),
  CONSTRAINT ck_28_2 CHECK (inventory_version <= 9007199254740991),
  CONSTRAINT ck_28_3 CHECK (inventory_version>0),
  CONSTRAINT ck_28_4 CHECK (attestation_version <= 9007199254740991),
  CONSTRAINT ck_28_5 CHECK (attestation_version>0)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `amendment_scope` (
  `scope_version_id` VARCHAR(128) NOT NULL,
  `scope_id` VARCHAR(128) NOT NULL,
  `relation_id` VARCHAR(128) NOT NULL,
  `scope_version` BIGINT UNSIGNED NOT NULL,
  `schema_version` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `source_claim_inventory_id` VARCHAR(128) NOT NULL,
  `source_inventory_version` BIGINT UNSIGNED NOT NULL,
  `source_claim_inventory_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `source_inventory_attestation_id` VARCHAR(128) NOT NULL,
  `target_claim_inventory_id` VARCHAR(128) NOT NULL,
  `target_inventory_version` BIGINT UNSIGNED NOT NULL,
  `target_claim_inventory_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `target_inventory_attestation_id` VARCHAR(128) NOT NULL,
  `source_claim_count` BIGINT UNSIGNED NOT NULL,
  `target_claim_count` BIGINT UNSIGNED NOT NULL,
  `scope_manifest_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `scope_manifest_jcs_bytes` MEDIUMBLOB NOT NULL,
  `created_by` VARCHAR(128) NOT NULL,
  `created_at` DATETIME(6) NOT NULL,
  PRIMARY KEY (`scope_version_id`),
  UNIQUE KEY uk_1 (`relation_id`, `scope_version`),
  UNIQUE KEY uk_2 (`relation_id`, `scope_version_id`, `scope_version`),
  UNIQUE KEY uk_3 (`relation_id`, `scope_version_id`, `scope_manifest_hash`),
  UNIQUE KEY uk_4 (`scope_version_id`, `source_claim_inventory_id`, `target_claim_inventory_id`),
  KEY ix_1 (`source_claim_inventory_id`, `relation_id`),
  KEY ix_2 (`target_claim_inventory_id`, `relation_id`),
  CONSTRAINT ck_29_1 CHECK (schema_version='amendment-scope-manifest-jcs-v2'),
  CONSTRAINT ck_29_2 CHECK (scope_version <= 9007199254740991),
  CONSTRAINT ck_29_3 CHECK (scope_version>0),
  CONSTRAINT ck_29_4 CHECK (source_inventory_version <= 9007199254740991),
  CONSTRAINT ck_29_5 CHECK (target_inventory_version <= 9007199254740991),
  CONSTRAINT ck_29_6 CHECK (source_claim_count <= 9007199254740991),
  CONSTRAINT ck_29_7 CHECK (target_claim_count <= 9007199254740991)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `amendment_scope_entry` (
  `scope_entry_id` VARCHAR(128) NOT NULL,
  `scope_version_id` VARCHAR(128) NOT NULL,
  `relation_id` VARCHAR(128) NOT NULL,
  `disposition` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `source_inventory_id` VARCHAR(128) NULL DEFAULT NULL,
  `source_document_version_id` VARCHAR(128) NULL DEFAULT NULL,
  `source_section_version_id` VARCHAR(128) NULL DEFAULT NULL,
  `source_claim_key` VARCHAR(128) NULL DEFAULT NULL,
  `source_claim_text_sha256` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NULL DEFAULT NULL,
  `target_inventory_id` VARCHAR(128) NULL DEFAULT NULL,
  `target_document_version_id` VARCHAR(128) NULL DEFAULT NULL,
  `target_section_version_id` VARCHAR(128) NULL DEFAULT NULL,
  `target_claim_key` VARCHAR(128) NULL DEFAULT NULL,
  `target_claim_text_sha256` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NULL DEFAULT NULL,
  `reason_code` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NULL DEFAULT NULL,
  `validation_status` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  PRIMARY KEY (`scope_entry_id`),
  UNIQUE KEY uk_1 (`scope_version_id`, `source_inventory_id`, `source_section_version_id`, `source_claim_key`),
  UNIQUE KEY uk_2 (`scope_version_id`, `target_inventory_id`, `target_section_version_id`, `target_claim_key`),
  CONSTRAINT ck_30_1 CHECK (disposition IN ('mapped','carried_forward','unchanged','removed','added')),
  CONSTRAINT ck_30_2 CHECK (((disposition='added') AND source_inventory_id IS NULL AND source_document_version_id IS NULL AND source_section_version_id IS NULL AND source_claim_key IS NULL AND source_claim_text_sha256 IS NULL) OR ((disposition<>'added') AND source_inventory_id IS NOT NULL AND source_document_version_id IS NOT NULL AND source_section_version_id IS NOT NULL AND source_claim_key IS NOT NULL AND source_claim_text_sha256 IS NOT NULL)),
  CONSTRAINT ck_30_3 CHECK ((disposition IN ('unchanged','removed') AND target_inventory_id IS NULL AND target_document_version_id IS NULL AND target_section_version_id IS NULL AND target_claim_key IS NULL AND target_claim_text_sha256 IS NULL) OR (disposition IN ('mapped','carried_forward','added') AND target_inventory_id IS NOT NULL AND target_document_version_id IS NOT NULL AND target_section_version_id IS NOT NULL AND target_claim_key IS NOT NULL AND target_claim_text_sha256 IS NOT NULL)),
  CONSTRAINT ck_30_4 CHECK (disposition<>'carried_forward' OR source_claim_text_sha256=target_claim_text_sha256)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `amendment_scope_evidence_ref` (
  `scope_entry_id` VARCHAR(128) NOT NULL,
  `evidence_id` VARCHAR(128) NOT NULL,
  PRIMARY KEY (`scope_entry_id`, `evidence_id`)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `scope_review_event` (
  `scope_review_event_id` VARCHAR(128) NOT NULL,
  `relation_id` VARCHAR(128) NOT NULL,
  `scope_version_id` VARCHAR(128) NOT NULL,
  `reviewer_principal_id` VARCHAR(128) NOT NULL,
  `reviewed_at` DATETIME(6) NOT NULL,
  `source_claim_inventory_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `target_claim_inventory_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `source_inventory_attestation_id` VARCHAR(128) NOT NULL,
  `target_inventory_attestation_id` VARCHAR(128) NOT NULL,
  `scope_manifest_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `decision` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `review_note_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  PRIMARY KEY (`scope_review_event_id`),
  UNIQUE KEY uk_1 (`scope_version_id`),
  UNIQUE KEY uk_2 (`relation_id`, `scope_version_id`, `scope_review_event_id`),
  CONSTRAINT ck_32_1 CHECK (decision IN ('approved','rejected'))
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `source_topic_mapping_version` (
  `mapping_id` VARCHAR(128) NOT NULL,
  `mapping_version` BIGINT UNSIGNED NOT NULL,
  `topic_key` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `logical_document_id` VARCHAR(128) NOT NULL,
  `document_version_id` VARCHAR(128) NOT NULL,
  `recorded_at` DATETIME(6) NOT NULL,
  PRIMARY KEY (`mapping_id`, `mapping_version`),
  UNIQUE KEY uk_1 (`mapping_id`, `mapping_version`, `topic_key`, `logical_document_id`, `document_version_id`),
  CONSTRAINT ck_58_1 CHECK (mapping_version <= 9007199254740991),
  CONSTRAINT ck_58_2 CHECK (mapping_version>0),
  CONSTRAINT ck_58_3 CHECK (CHAR_LENGTH(topic_key) BETWEEN 1 AND 64)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;
