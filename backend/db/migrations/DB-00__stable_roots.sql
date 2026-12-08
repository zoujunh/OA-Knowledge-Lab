-- WP-07 §5.2, DB-00. Create only. Apply by ascending batch; no business writes.

CREATE TABLE `dataset_release` (
  `release_id` VARCHAR(128) NOT NULL,
  `release_name` VARCHAR(191) NOT NULL,
  `source_commit` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `manifest_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `status` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `created_at` DATETIME(6) NOT NULL,
  PRIMARY KEY (`release_id`),
  UNIQUE KEY uk_1 (`release_name`)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `logical_document` (
  `logical_document_id` VARCHAR(128) NOT NULL,
  `namespace` VARCHAR(128) NOT NULL,
  `stable_doc_key` VARCHAR(191) NOT NULL,
  `category` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `owner_domain` VARCHAR(128) NOT NULL,
  `source_mapping_version` BIGINT UNSIGNED NOT NULL DEFAULT 1,
  `source_mapping_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `guard_identity` VARCHAR(128) NOT NULL,
  `created_at` DATETIME(6) NOT NULL,
  PRIMARY KEY (`logical_document_id`),
  UNIQUE KEY uk_1 (`namespace`, `stable_doc_key`),
  KEY ix_1 (`source_mapping_version`, `logical_document_id`),
  CONSTRAINT ck_2_1 CHECK (guard_identity = logical_document_id),
  CONSTRAINT ck_2_2 CHECK (source_mapping_version <= 9007199254740991),
  CONSTRAINT ck_2_3 CHECK (source_mapping_version>0)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `access_scope` (
  `access_scope_id` VARCHAR(128) NOT NULL,
  `policy_domain_key` VARCHAR(128) NOT NULL,
  `role_mode` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `department_mode` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `metadata_visibility` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `body_visibility` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `policy_version` BIGINT UNSIGNED NOT NULL,
  PRIMARY KEY (`access_scope_id`),
  UNIQUE KEY uk_1 (`policy_domain_key`, `access_scope_id`),
  CONSTRAINT ck_8_1 CHECK (role_mode IN ('ALLOW_SET','UNRESTRICTED')),
  CONSTRAINT ck_8_2 CHECK (department_mode IN ('ALLOW_SET','UNRESTRICTED')),
  CONSTRAINT ck_8_3 CHECK (metadata_visibility IN ('ALLOW','DENY')),
  CONSTRAINT ck_8_4 CHECK (body_visibility IN ('ALLOW','DENY')),
  CONSTRAINT ck_8_5 CHECK (policy_version <= 9007199254740991),
  CONSTRAINT ck_8_6 CHECK (policy_version>0)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `access_scope_member` (
  `access_scope_id` VARCHAR(128) NOT NULL,
  `dimension` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `member_key` VARCHAR(128) NOT NULL,
  PRIMARY KEY (`access_scope_id`, `dimension`, `member_key`),
  CONSTRAINT ck_9_1 CHECK (dimension IN ('ROLE','DEPARTMENT'))
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `access_scope_binding` (
  `binding_id` VARCHAR(128) NOT NULL,
  `logical_document_id` VARCHAR(128) NOT NULL,
  `access_scope_id` VARCHAR(128) NOT NULL,
  `policy_domain_key` VARCHAR(128) NOT NULL,
  `binding_version` BIGINT UNSIGNED NOT NULL,
  `status` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `created_at` DATETIME(6) NOT NULL,
  `changed_at` DATETIME(6) NOT NULL,
  PRIMARY KEY (`binding_id`),
  UNIQUE KEY uk_1 (`binding_id`, `logical_document_id`, `policy_domain_key`, `access_scope_id`),
  KEY ix_1 (`logical_document_id`, `status`),
  KEY ix_2 (`policy_domain_key`, `logical_document_id`),
  CONSTRAINT ck_10_1 CHECK (status IN ('active','removed')),
  CONSTRAINT ck_10_2 CHECK (binding_version <= 9007199254740991),
  CONSTRAINT ck_10_3 CHECK (binding_version>0)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `acl_version` (
  `acl_version_id` VARCHAR(128) NOT NULL,
  `logical_document_id` VARCHAR(128) NOT NULL,
  `access_scope_id` VARCHAR(128) NOT NULL,
  `policy_domain_key` VARCHAR(128) NOT NULL,
  `acl_version` BIGINT UNSIGNED NOT NULL,
  `acl_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `acl_snapshot_jcs_bytes` MEDIUMBLOB NOT NULL,
  `policy_version` BIGINT UNSIGNED NOT NULL,
  `policy_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `created_at` DATETIME(6) NOT NULL,
  PRIMARY KEY (`acl_version_id`),
  UNIQUE KEY uk_1 (`logical_document_id`, `acl_version`),
  UNIQUE KEY uk_2 (`acl_version_id`, `logical_document_id`, `policy_domain_key`, `access_scope_id`, `policy_version`, `policy_hash`, `acl_hash`),
  CONSTRAINT ck_11_1 CHECK (acl_version <= 9007199254740991),
  CONSTRAINT ck_11_2 CHECK (acl_version>0),
  CONSTRAINT ck_11_3 CHECK (policy_version <= 9007199254740991),
  CONSTRAINT ck_11_4 CHECK (policy_version>0)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `policy_guard` (
  `policy_domain_key` VARCHAR(128) NOT NULL,
  `policy_version` BIGINT UNSIGNED NOT NULL,
  `policy_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `updated_at` DATETIME(6) NOT NULL,
  PRIMARY KEY (`policy_domain_key`),
  CONSTRAINT ck_12_1 CHECK (policy_version <= 9007199254740991),
  CONSTRAINT ck_12_2 CHECK (policy_version>0)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `policy_version` (
  `policy_domain_key` VARCHAR(128) NOT NULL,
  `policy_version` BIGINT UNSIGNED NOT NULL,
  `policy_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `created_at` DATETIME(6) NOT NULL,
  `created_by` VARCHAR(128) NOT NULL,
  PRIMARY KEY (`policy_domain_key`, `policy_version`),
  UNIQUE KEY uk_1 (`policy_domain_key`, `policy_version`, `policy_hash`),
  CONSTRAINT ck_13_1 CHECK (policy_version <= 9007199254740991),
  CONSTRAINT ck_13_2 CHECK (policy_version>0)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `policy_definition` (
  `policy_domain_key` VARCHAR(128) NOT NULL,
  `policy_version` BIGINT UNSIGNED NOT NULL,
  `schema_version` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `definition_jcs_bytes` MEDIUMBLOB NOT NULL,
  `policy_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  PRIMARY KEY (`policy_domain_key`, `policy_version`),
  UNIQUE KEY uk_1 (`policy_domain_key`, `policy_version`, `policy_hash`),
  CONSTRAINT ck_14_1 CHECK (policy_version <= 9007199254740991),
  CONSTRAINT ck_14_2 CHECK (policy_version>0)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `policy_binding` (
  `binding_id` VARCHAR(128) NOT NULL,
  `access_binding_id` VARCHAR(128) NOT NULL,
  `logical_document_id` VARCHAR(128) NOT NULL,
  `access_scope_id` VARCHAR(128) NOT NULL,
  `policy_domain_key` VARCHAR(128) NOT NULL,
  `acl_version_id` VARCHAR(128) NOT NULL,
  `policy_version` BIGINT UNSIGNED NOT NULL,
  `policy_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `acl_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `status` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  PRIMARY KEY (`binding_id`),
  KEY ix_1 (`policy_domain_key`, `logical_document_id`),
  KEY ix_2 (`logical_document_id`, `status`),
  CONSTRAINT ck_15_1 CHECK (status IN ('active','removed')),
  CONSTRAINT ck_15_2 CHECK (policy_version <= 9007199254740991),
  CONSTRAINT ck_15_3 CHECK (policy_version>0)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `principal_mapping_guard` (
  `principal_mapping_domain_key` VARCHAR(128) NOT NULL,
  `mapping_version` BIGINT UNSIGNED NOT NULL,
  `mapping_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `updated_at` DATETIME(6) NOT NULL,
  PRIMARY KEY (`principal_mapping_domain_key`),
  CONSTRAINT ck_16_1 CHECK (mapping_version <= 9007199254740991),
  CONSTRAINT ck_16_2 CHECK (mapping_version>0)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `principal_mapping_domain` (
  `principal_mapping_domain_key` VARCHAR(128) NOT NULL,
  `mapping_version` BIGINT UNSIGNED NOT NULL,
  `mapping_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `updated_at` DATETIME(6) NOT NULL,
  PRIMARY KEY (`principal_mapping_domain_key`),
  UNIQUE KEY uk_1 (`principal_mapping_domain_key`, `mapping_version`, `mapping_hash`),
  CONSTRAINT ck_17_1 CHECK (mapping_version <= 9007199254740991),
  CONSTRAINT ck_17_2 CHECK (mapping_version>0)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `experiment_principal` (
  `principal_id` VARCHAR(128) NOT NULL,
  `principal_key` VARCHAR(191) NOT NULL,
  `enabled` TINYINT UNSIGNED NOT NULL DEFAULT 0,
  `created_at` DATETIME(6) NOT NULL,
  `updated_at` DATETIME(6) NOT NULL,
  PRIMARY KEY (`principal_id`),
  UNIQUE KEY uk_1 (`principal_key`),
  CONSTRAINT ck_18_1 CHECK (enabled IN (0,1))
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `principal_membership` (
  `principal_id` VARCHAR(128) NOT NULL,
  `domain_key` VARCHAR(128) NOT NULL,
  `dimension` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `member_key` VARCHAR(128) NOT NULL,
  PRIMARY KEY (`principal_id`, `domain_key`, `dimension`, `member_key`),
  KEY ix_1 (`domain_key`, `principal_id`),
  CONSTRAINT ck_19_1 CHECK (dimension IN ('ROLE','DEPARTMENT'))
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `principal_mapping_dependency` (
  `principal_mapping_domain_key` VARCHAR(128) NOT NULL,
  `logical_document_id` VARCHAR(128) NOT NULL,
  `mapping_version` BIGINT UNSIGNED NOT NULL,
  `mapping_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `created_at` DATETIME(6) NOT NULL,
  `changed_at` DATETIME(6) NOT NULL,
  PRIMARY KEY (`principal_mapping_domain_key`, `logical_document_id`),
  KEY ix_1 (`logical_document_id`, `principal_mapping_domain_key`),
  CONSTRAINT ck_20_1 CHECK (mapping_version <= 9007199254740991),
  CONSTRAINT ck_20_2 CHECK (mapping_version>0)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `idempotency_record` (
  `idempotency_record_id` VARCHAR(128) NOT NULL,
  `principal_id` VARCHAR(128) NOT NULL,
  `operation` VARCHAR(128) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `idempotency_key` VARCHAR(191) NOT NULL,
  `request_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `status` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `current_attempt_id` VARCHAR(128) NULL DEFAULT NULL,
  `attempt_count` BIGINT UNSIGNED NOT NULL DEFAULT 0,
  `lease_expires_at` DATETIME(6) NULL DEFAULT NULL,
  `result_ref` VARCHAR(512) NULL DEFAULT NULL,
  `failure_code` VARCHAR(191) NULL DEFAULT NULL,
  `created_at` DATETIME(6) NOT NULL,
  `updated_at` DATETIME(6) NOT NULL,
  PRIMARY KEY (`idempotency_record_id`),
  UNIQUE KEY uk_1 (`principal_id`, `operation`, `idempotency_key`),
  KEY ix_1 (`status`, `lease_expires_at`),
  CONSTRAINT ck_52_1 CHECK (status IN ('processing','succeeded','retryable_failure','terminal_failure')),
  CONSTRAINT ck_52_2 CHECK ((status='succeeded') = (result_ref IS NOT NULL)),
  CONSTRAINT ck_52_3 CHECK ((status IN ('retryable_failure','terminal_failure')) = (failure_code IS NOT NULL)),
  CONSTRAINT ck_52_4 CHECK ((status='processing') = (lease_expires_at IS NOT NULL)),
  CONSTRAINT ck_52_5 CHECK ((current_attempt_id IS NULL) = (attempt_count=0)),
  CONSTRAINT ck_52_6 CHECK (current_attempt_id IS NOT NULL OR status='processing'),
  CONSTRAINT ck_52_7 CHECK (attempt_count <= 9007199254740991)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;
