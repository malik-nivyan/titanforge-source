-- Phase 6B: additive, OPTIONAL account-owned fitness storage.
-- Run only after explicit approval and a verified backup. NOT auto-loaded by Spring.
-- Requires platform_member(Member_id) INT primary key. Use UTC JDBC/session timezone.
-- MySQL DDL commits implicitly: execute each statement once; inspect partial success.
CREATE TABLE tf_fitness_profile (
 member_id INT NOT NULL PRIMARY KEY,
 profile_json VARCHAR(4096) NOT NULL,
 updated_at DATETIME(6) NOT NULL,
 CONSTRAINT fk_tf_fitness_profile_owner FOREIGN KEY (member_id) REFERENCES platform_member(Member_id) ON DELETE CASCADE
) ENGINE=InnoDB;
CREATE TABLE tf_workout_plan (
 plan_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
 member_id INT NOT NULL,
 name VARCHAR(80) NOT NULL,
 profile_json VARCHAR(4096) NOT NULL,
 plan_json LONGTEXT NOT NULL,
 variation INT NOT NULL,
 completed_keys_json VARCHAR(4096) NOT NULL,
 request_key CHAR(36) NOT NULL,
 body_hash CHAR(64) NOT NULL,
 created_at DATETIME(6) NOT NULL,
 updated_at DATETIME(6) NOT NULL,
 CONSTRAINT fk_tf_workout_plan_owner FOREIGN KEY (member_id) REFERENCES platform_member(Member_id) ON DELETE CASCADE,
 CONSTRAINT uq_tf_workout_plan_request UNIQUE (member_id,request_key)
) ENGINE=InnoDB;
CREATE INDEX ix_tf_workout_plan_owner ON tf_workout_plan(member_id,plan_id);
