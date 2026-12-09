-- WP-07 §5.2, DB-04. Create only. Apply by ascending batch; no business writes.

CREATE TABLE `chunk_record` (
  `chunk_id` VARCHAR(128) NOT NULL,
  `source_type` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `source_version_ref` VARCHAR(128) NOT NULL,
  `document_version_id` VARCHAR(128) NULL DEFAULT NULL,
  `wiki_build_id` VARCHAR(128) NULL DEFAULT NULL,
  `section_version_id` VARCHAR(128) NULL DEFAULT NULL,
  `start_cp` BIGINT UNSIGNED NOT NULL,
  `end_cp` BIGINT UNSIGNED NOT NULL,
  `canonical_text_sha256` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `chunker_version` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `token_count` BIGINT UNSIGNED NOT NULL,
  `chunk_content_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  PRIMARY KEY (`chunk_id`),
  KEY ix_1 (`document_version_id`, `section_version_id`, `start_cp`),
  KEY ix_2 (`wiki_build_id`, `chunker_version`),
  CONSTRAINT ck_41_1 CHECK ((source_type='raw' AND document_version_id IS NOT NULL AND wiki_build_id IS NULL AND section_version_id IS NOT NULL AND source_version_ref=document_version_id) OR (source_type='wiki' AND wiki_build_id IS NOT NULL AND document_version_id IS NULL AND section_version_id IS NULL AND source_version_ref=wiki_build_id)),
  CONSTRAINT ck_41_2 CHECK (start_cp <= 9007199254740991),
  CONSTRAINT ck_41_3 CHECK (end_cp <= 9007199254740991),
  CONSTRAINT ck_41_4 CHECK (token_count <= 9007199254740991),
  CONSTRAINT ck_41_5 CHECK (start_cp < end_cp)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `model_artifact` (
  `model_ref` VARCHAR(128) NOT NULL,
  `provider` VARCHAR(191) NOT NULL,
  `model_name` VARCHAR(191) NOT NULL,
  `digest` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `weights_digest` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NULL DEFAULT NULL,
  `quantization` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NULL DEFAULT NULL,
  `dimension` BIGINT UNSIGNED NOT NULL,
  `tokenizer` VARCHAR(191) NOT NULL,
  `query_prefix` MEDIUMTEXT NOT NULL,
  `document_prefix` MEDIUMTEXT NOT NULL,
  `pooling` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `normalization` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  PRIMARY KEY (`model_ref`),
  UNIQUE KEY uk_1 (`digest`),
  CONSTRAINT ck_42_1 CHECK (dimension <= 9007199254740991),
  CONSTRAINT ck_42_2 CHECK (dimension>0)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `embedding_record` (
  `embedding_id` VARCHAR(128) NOT NULL,
  `chunk_id` VARCHAR(128) NOT NULL,
  `model_ref` VARCHAR(128) NOT NULL,
  `dimension` BIGINT UNSIGNED NOT NULL,
  `vector_format` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `normalization` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `vector_bytes` LONGBLOB NOT NULL,
  `content_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `vector_sha256` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  PRIMARY KEY (`embedding_id`),
  UNIQUE KEY uk_1 (`model_ref`, `chunk_id`),
  KEY ix_1 (`chunk_id`),
  CONSTRAINT ck_43_1 CHECK (dimension <= 9007199254740991),
  CONSTRAINT ck_43_2 CHECK (dimension>0)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `experiment_config_version` (
  `config_version_id` VARCHAR(128) NOT NULL,
  `config_key` VARCHAR(128) NOT NULL,
  `version` BIGINT UNSIGNED NOT NULL,
  `experiment_as_of` DATETIME(6) NOT NULL,
  `config_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `config_jcs_bytes` MEDIUMBLOB NOT NULL,
  `created_at` DATETIME(6) NOT NULL,
  PRIMARY KEY (`config_version_id`),
  UNIQUE KEY uk_1 (`config_key`, `version`),
  CONSTRAINT ck_44_1 CHECK (version <= 9007199254740991),
  CONSTRAINT ck_44_2 CHECK (version>0)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `approved_scenario` (
  `scenario_version_id` VARCHAR(128) NOT NULL,
  `scenario_id` VARCHAR(128) NOT NULL,
  `version` BIGINT UNSIGNED NOT NULL,
  `approved_by` VARCHAR(128) NOT NULL,
  `approved_at` DATETIME(6) NOT NULL,
  `as_of` DATETIME(6) NOT NULL,
  `purpose` VARCHAR(512) NOT NULL,
  `allowed_evaluator_ids_jcs` MEDIUMBLOB NOT NULL,
  `config_version_id` VARCHAR(128) NOT NULL,
  `config_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  PRIMARY KEY (`scenario_version_id`),
  UNIQUE KEY uk_1 (`scenario_id`, `version`),
  CONSTRAINT ck_45_1 CHECK (version <= 9007199254740991),
  CONSTRAINT ck_45_2 CHECK (version>0)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `approved_scenario_revocation_event` (
  `revocation_event_id` VARCHAR(128) NOT NULL,
  `scenario_version_id` VARCHAR(128) NOT NULL,
  `revoked_by` VARCHAR(128) NOT NULL,
  `revoked_at` DATETIME(6) NOT NULL,
  `reason_code` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  PRIMARY KEY (`revocation_event_id`),
  UNIQUE KEY uk_1 (`scenario_version_id`)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `query_input_reference` (
  `query_input_ref_id` VARCHAR(128) NOT NULL,
  `input_domain` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `dataset_release_id` VARCHAR(128) NULL DEFAULT NULL,
  `question_id` VARCHAR(128) NULL DEFAULT NULL,
  `question_version_id` VARCHAR(128) NULL DEFAULT NULL,
  `external_opaque_ref` VARCHAR(512) NULL DEFAULT NULL,
  `payload_sha256` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `query_canonicalization_version` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `access_policy_ref` VARCHAR(128) NOT NULL,
  `created_at` DATETIME(6) NOT NULL,
  PRIMARY KEY (`query_input_ref_id`),
  CONSTRAINT ck_47_1 CHECK (query_canonicalization_version='exact-utf8-v1'),
  CONSTRAINT ck_47_2 CHECK ((input_domain='shared_development_dataset' AND dataset_release_id IS NOT NULL AND question_id IS NOT NULL AND question_version_id IS NOT NULL AND external_opaque_ref IS NULL) OR (input_domain='restricted_external_vault' AND dataset_release_id IS NULL AND question_id IS NULL AND question_version_id IS NULL AND external_opaque_ref IS NOT NULL))
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `experiment_run` (
  `run_id` VARCHAR(128) NOT NULL,
  `experiment_group` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `dataset_release_id` VARCHAR(128) NOT NULL,
  `code_commit` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `config_version_id` VARCHAR(128) NOT NULL,
  `config_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `model_ref` VARCHAR(128) NULL DEFAULT NULL,
  `prompt_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NULL DEFAULT NULL,
  `as_of` DATETIME(6) NOT NULL,
  `principal_id` VARCHAR(128) NOT NULL,
  `principal_mapping_version` BIGINT UNSIGNED NOT NULL,
  `started_at` DATETIME(6) NOT NULL,
  `completed_at` DATETIME(6) NULL DEFAULT NULL,
  `status` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  PRIMARY KEY (`run_id`),
  KEY ix_1 (`dataset_release_id`, `experiment_group`, `started_at`),
  CONSTRAINT ck_48_1 CHECK (principal_mapping_version <= 9007199254740991),
  CONSTRAINT ck_48_2 CHECK (principal_mapping_version>0)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `query_run` (
  `query_run_id` VARCHAR(128) NOT NULL,
  `run_id` VARCHAR(128) NOT NULL,
  `query_input_ref_id` VARCHAR(128) NOT NULL,
  `config_version_id` VARCHAR(128) NOT NULL,
  `scenario_version_id` VARCHAR(128) NULL DEFAULT NULL,
  `query_mode` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `as_of` DATETIME(6) NOT NULL,
  `as_of_source` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `principal_id` VARCHAR(128) NOT NULL,
  `principal_mapping_version` BIGINT UNSIGNED NOT NULL,
  `generation_snapshots_jcs` MEDIUMBLOB NOT NULL,
  `final_revalidation_result` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NULL DEFAULT NULL,
  `final_revalidated_at` DATETIME(6) NULL DEFAULT NULL,
  `result_class` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NULL DEFAULT NULL,
  `failure_code` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NULL DEFAULT NULL,
  `query_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NULL DEFAULT NULL,
  `query_canonicalization_version` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `resolved_payload_sha256` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NULL DEFAULT NULL,
  `replayability` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `dereference_result` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NULL DEFAULT NULL,
  `dereferenced_at` DATETIME(6) NULL DEFAULT NULL,
  `started_at` DATETIME(6) NOT NULL,
  `completed_at` DATETIME(6) NULL DEFAULT NULL,
  `latency_ms` BIGINT UNSIGNED NULL DEFAULT NULL,
  `input_tokens` BIGINT UNSIGNED NULL DEFAULT NULL,
  `output_tokens` BIGINT UNSIGNED NULL DEFAULT NULL,
  `cost_decimal` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NULL DEFAULT NULL,
  `output_opaque_ref` VARCHAR(512) NULL DEFAULT NULL,
  PRIMARY KEY (`query_run_id`),
  KEY ix_1 (`run_id`, `started_at`),
  KEY ix_2 (`query_input_ref_id`),
  CONSTRAINT ck_49_1 CHECK (query_canonicalization_version='exact-utf8-v1'),
  CONSTRAINT ck_49_2 CHECK ((resolved_payload_sha256 IS NULL) = (query_hash IS NULL)),
  CONSTRAINT ck_49_3 CHECK (query_hash IS NULL OR query_hash=resolved_payload_sha256),
  CONSTRAINT ck_49_4 CHECK (replayability IN ('replayable','restricted','not_replayable','unavailable')),
  CONSTRAINT ck_49_5 CHECK (principal_mapping_version <= 9007199254740991),
  CONSTRAINT ck_49_6 CHECK (latency_ms <= 9007199254740991),
  CONSTRAINT ck_49_7 CHECK (input_tokens <= 9007199254740991),
  CONSTRAINT ck_49_8 CHECK (output_tokens <= 9007199254740991),
  CONSTRAINT ck_49_9 CHECK (principal_mapping_version>0)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `retrieval_candidate` (
  `candidate_id` VARCHAR(128) NOT NULL,
  `query_run_id` VARCHAR(128) NOT NULL,
  `chunk_id` VARCHAR(128) NOT NULL,
  `rank` BIGINT UNSIGNED NOT NULL,
  `source_type` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `score` DOUBLE NOT NULL,
  `generation` BIGINT UNSIGNED NULL DEFAULT NULL,
  `selected` TINYINT UNSIGNED NOT NULL DEFAULT 0,
  PRIMARY KEY (`candidate_id`),
  UNIQUE KEY uk_1 (`query_run_id`, `rank`),
  KEY ix_1 (`chunk_id`),
  CONSTRAINT ck_50_1 CHECK (`rank` <= 9007199254740991),
  CONSTRAINT ck_50_2 CHECK (`rank`>0),
  CONSTRAINT ck_50_3 CHECK (generation <= 9007199254740991),
  CONSTRAINT ck_50_4 CHECK (selected IN (0,1))
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE `evidence_use` (
  `evidence_use_id` VARCHAR(128) NOT NULL,
  `query_run_id` VARCHAR(128) NOT NULL,
  `evidence_id` VARCHAR(128) NOT NULL,
  `wiki_evidence_id` VARCHAR(128) NULL DEFAULT NULL,
  `included_in_prompt` TINYINT UNSIGNED NOT NULL DEFAULT 0,
  `citation_emitted` TINYINT UNSIGNED NOT NULL DEFAULT 0,
  `validation_status` VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  PRIMARY KEY (`evidence_use_id`),
  KEY ix_1 (`query_run_id`, `evidence_id`),
  CONSTRAINT ck_51_1 CHECK (included_in_prompt IN (0,1)),
  CONSTRAINT ck_51_2 CHECK (citation_emitted IN (0,1))
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_bin;
