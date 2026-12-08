-- Requires FK-02. All tables and parent PK/UK must already exist.

-- DocumentVersion, Review and Inventory
ALTER TABLE `document_version` ADD CONSTRAINT fk_3_4 FOREIGN KEY (`document_version_id`, `current_inventory_id`, `current_inventory_version`) REFERENCES `claim_inventory` (`document_version_id`, `inventory_id`, `inventory_version`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `document_version` ADD CONSTRAINT fk_3_5 FOREIGN KEY (`document_version_id`, `current_review_id`) REFERENCES `document_review` (`document_version_id`, `review_id`) ON DELETE RESTRICT ON UPDATE RESTRICT;

-- Inventory and Attestation
ALTER TABLE `claim_inventory` ADD CONSTRAINT fk_25_3 FOREIGN KEY (`inventory_id`, `current_attestation_id`, `attestation_version`) REFERENCES `claim_inventory_attestation` (`inventory_id`, `attestation_id`, `attestation_version`) ON DELETE RESTRICT ON UPDATE RESTRICT;

-- Relation, Scope and ScopeReview
ALTER TABLE `document_relation` ADD CONSTRAINT fk_4_5 FOREIGN KEY (`relation_id`, `current_scope_version_id`, `current_scope_version`) REFERENCES `amendment_scope` (`relation_id`, `scope_version_id`, `scope_version`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `document_relation` ADD CONSTRAINT fk_4_6 FOREIGN KEY (`relation_id`, `current_scope_version_id`, `current_scope_review_event_id`) REFERENCES `scope_review_event` (`relation_id`, `scope_version_id`, `scope_review_event_id`) ON DELETE RESTRICT ON UPDATE RESTRICT;

-- Wiki Build, Snapshot and candidate events
ALTER TABLE `wiki_build` ADD CONSTRAINT fk_34_5 FOREIGN KEY (`build_id`, `output_hash`, `build_source_snapshot_hash`, `current_validation_event_id`) REFERENCES `wiki_build_validation_event` (`build_id`, `output_hash`, `build_source_snapshot_hash`, `validation_event_id`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `wiki_build` ADD CONSTRAINT fk_34_6 FOREIGN KEY (`build_id`, `output_hash`, `current_validation_event_id`, `current_review_event_id`) REFERENCES `wiki_build_review_event` (`build_id`, `output_hash`, `validation_event_id`, `review_event_id`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `wiki_build` ADD CONSTRAINT fk_34_7 FOREIGN KEY (`candidate_index_generation_id`, `topic_key`, `build_id`, `candidate_index_hash`) REFERENCES `search_index_generation` (`index_generation_id`, `topic_key`, `build_id`, `index_content_hash`) ON DELETE RESTRICT ON UPDATE RESTRICT;

-- Wiki Page, TopicGeneration and Index
ALTER TABLE `topic_generation` ADD CONSTRAINT fk_39_1 FOREIGN KEY (`active_build_id`, `topic_key`) REFERENCES `wiki_build` (`build_id`, `topic_key`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `topic_generation` ADD CONSTRAINT fk_39_2 FOREIGN KEY (`active_index_generation_id`, `topic_key`, `active_build_id`, `source_epoch`, `publication_generation`) REFERENCES `search_index_generation` (`index_generation_id`, `topic_key`, `build_id`, `source_epoch`, `target_publication_generation`) ON DELETE RESTRICT ON UPDATE RESTRICT;

-- Record, Attempt and Outcome
ALTER TABLE `idempotency_record` ADD CONSTRAINT fk_52_2 FOREIGN KEY (`idempotency_record_id`, `current_attempt_id`) REFERENCES `idempotency_attempt` (`idempotency_record_id`, `attempt_id`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `idempotency_attempt` ADD CONSTRAINT fk_53_2 FOREIGN KEY (`outcome_audit_event_id`, `idempotency_record_id`, `attempt_id`) REFERENCES `audit_event` (`event_id`, `outcome_record_id`, `outcome_attempt_id`) ON DELETE RESTRICT ON UPDATE RESTRICT;
