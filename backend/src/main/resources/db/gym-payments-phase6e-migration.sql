-- Reviewed additive Phase 6E. No existing account, balance or receipt is updated.
CREATE TABLE tf_gym_payment_owner (
 gym_id INT NOT NULL, login_id INT NOT NULL, granted_by INT NOT NULL, granted_at DATETIME(6) NOT NULL,
 PRIMARY KEY(gym_id,login_id),
 FOREIGN KEY(gym_id) REFERENCES gym(Gym_id) ON DELETE RESTRICT,
 FOREIGN KEY(login_id) REFERENCES login(id) ON DELETE RESTRICT,
 FOREIGN KEY(granted_by) REFERENCES login(id) ON DELETE RESTRICT
) ENGINE=InnoDB;
CREATE TABLE tf_gym_payment_method (
 gym_id INT NOT NULL, method VARCHAR(24) NOT NULL, enabled BOOLEAN NOT NULL,
 details_enc TEXT NOT NULL, instructions VARCHAR(1000) NOT NULL, version BIGINT NOT NULL,
 updated_by INT NOT NULL, updated_at DATETIME(6) NOT NULL,
 PRIMARY KEY(gym_id,method), FOREIGN KEY(gym_id) REFERENCES gym(Gym_id) ON DELETE RESTRICT,
 FOREIGN KEY(updated_by) REFERENCES login(id) ON DELETE RESTRICT
) ENGINE=InnoDB;
CREATE TABLE tf_gym_payment_config_audit (
 audit_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY, gym_id INT NOT NULL, actor_id INT NOT NULL,
 event_type VARCHAR(32) NOT NULL, subject VARCHAR(64) NOT NULL, before_hash CHAR(64) NOT NULL,
 after_hash CHAR(64) NOT NULL, occurred_at DATETIME(6) NOT NULL,
 INDEX ix_tf_payment_config_audit(gym_id,audit_id),
 FOREIGN KEY(gym_id) REFERENCES gym(Gym_id) ON DELETE RESTRICT,
 FOREIGN KEY(actor_id) REFERENCES login(id) ON DELETE RESTRICT
) ENGINE=InnoDB;
CREATE TABLE tf_gym_payment_submission (
 submission_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY, gym_id INT NOT NULL,
 platform_member_id INT NOT NULL, member_id INT NOT NULL, obligation_id INT NOT NULL,
 request_id BIGINT NULL, method VARCHAR(24) NOT NULL, reference_hash CHAR(64) NOT NULL,
 reference_enc TEXT NOT NULL, amount DECIMAL(19,2) NOT NULL, status VARCHAR(16) NOT NULL,
 submission_key CHAR(36) NOT NULL UNIQUE, receipt_key CHAR(36) NOT NULL UNIQUE,
 payment_id INT NULL UNIQUE, submitted_at DATETIME(6) NOT NULL, reviewed_at DATETIME(6) NULL,
 reviewed_by INT NULL,
 UNIQUE KEY uq_tf_gym_reference(gym_id,method,reference_hash),
 INDEX ix_tf_gym_submission_queue(gym_id,status,submission_id),
 INDEX ix_tf_member_submissions(platform_member_id,submission_id),
 FOREIGN KEY(gym_id) REFERENCES gym(Gym_id) ON DELETE RESTRICT,
 FOREIGN KEY(platform_member_id) REFERENCES platform_member(Member_id) ON DELETE RESTRICT,
 FOREIGN KEY(member_id) REFERENCES member(Member_id) ON DELETE RESTRICT,
 FOREIGN KEY(obligation_id) REFERENCES payment_obligation(obligation_id) ON DELETE RESTRICT,
 FOREIGN KEY(request_id) REFERENCES tf_membership_request(request_id) ON DELETE RESTRICT,
 FOREIGN KEY(payment_id) REFERENCES payment(Payment_id) ON DELETE RESTRICT,
 FOREIGN KEY(reviewed_by) REFERENCES login(id) ON DELETE RESTRICT
) ENGINE=InnoDB;
