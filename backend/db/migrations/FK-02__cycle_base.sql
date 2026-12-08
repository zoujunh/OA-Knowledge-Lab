-- Requires FK-01. All tables and parent PK/UK must already exist.

-- DocumentVersion, Review and Inventory
ALTER TABLE `document_review` ADD CONSTRAINT fk_5_1 FOREIGN KEY (`document_version_id`) REFERENCES `document_version` (`document_version_id`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `claim_inventory` ADD CONSTRAINT fk_25_1 FOREIGN KEY (`document_version_id`, `canonical_text_sha256`, `normalization_version`) REFERENCES `document_version` (`document_version_id`, `canonical_text_sha256`, `normalization_version`) ON DELETE RESTRICT ON UPDATE RESTRICT;

-- Inventory and Attestation
ALTER TABLE `claim_inventory_attestation` ADD CONSTRAINT fk_28_1 FOREIGN KEY (`inventory_id`, `inventory_version`, `inventory_manifest_hash`) REFERENCES `claim_inventory` (`inventory_id`, `inventory_version`, `inventory_manifest_hash`) ON DELETE RESTRICT ON UPDATE RESTRICT;

-- Relation, Scope and ScopeReview
ALTER TABLE `amendment_scope` ADD CONSTRAINT fk_29_1 FOREIGN KEY (`relation_id`) REFERENCES `document_relation` (`relation_id`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `scope_review_event` ADD CONSTRAINT fk_32_1 FOREIGN KEY (`relation_id`, `scope_version_id`, `scope_manifest_hash`) REFERENCES `amendment_scope` (`relation_id`, `scope_version_id`, `scope_manifest_hash`) ON DELETE RESTRICT ON UPDATE RESTRICT;

-- Wiki Build, Snapshot and candidate events
ALTER TABLE `build_source_snapshot` ADD CONSTRAINT fk_35_1 FOREIGN KEY (`build_id`, `topic_key`, `build_source_snapshot_hash`) REFERENCES `wiki_build` (`build_id`, `topic_key`, `build_source_snapshot_hash`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `wiki_build_validation_event` ADD CONSTRAINT fk_60_1 FOREIGN KEY (`build_id`, `output_hash`, `build_source_snapshot_hash`) REFERENCES `wiki_build` (`build_id`, `output_hash`, `build_source_snapshot_hash`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `wiki_build_validation_event` ADD CONSTRAINT fk_60_3 FOREIGN KEY (`build_id`, `build_source_snapshot_hash`) REFERENCES `build_source_snapshot` (`build_id`, `build_source_snapshot_hash`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `wiki_build_review_event` ADD CONSTRAINT fk_61_1 FOREIGN KEY (`build_id`, `output_hash`, `validation_event_id`) REFERENCES `wiki_build_validation_event` (`build_id`, `output_hash`, `validation_event_id`) ON DELETE RESTRICT ON UPDATE RESTRICT;

-- Wiki Page, TopicGeneration and Index
ALTER TABLE `wiki_page` ADD CONSTRAINT fk_33_1 FOREIGN KEY (`topic_key`) REFERENCES `topic_generation` (`topic_key`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `wiki_build` ADD CONSTRAINT fk_34_1 FOREIGN KEY (`wiki_page_id`, `topic_key`) REFERENCES `wiki_page` (`wiki_page_id`, `topic_key`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `wiki_build` ADD CONSTRAINT fk_34_2 FOREIGN KEY (`topic_key`) REFERENCES `topic_generation` (`topic_key`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `search_index_generation` ADD CONSTRAINT fk_40_1 FOREIGN KEY (`build_id`, `topic_key`) REFERENCES `wiki_build` (`build_id`, `topic_key`) ON DELETE RESTRICT ON UPDATE RESTRICT;

-- Record, Attempt and Outcome
ALTER TABLE `idempotency_attempt` ADD CONSTRAINT fk_53_1 FOREIGN KEY (`idempotency_record_id`) REFERENCES `idempotency_record` (`idempotency_record_id`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `audit_event` ADD CONSTRAINT fk_55_2 FOREIGN KEY (`idempotency_record_id`, `attempt_id`) REFERENCES `idempotency_attempt` (`idempotency_record_id`, `attempt_id`) ON DELETE RESTRICT ON UPDATE RESTRICT;
