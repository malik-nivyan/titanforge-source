-- Titan Forge Phase 6C: additive multi-gym tenancy and member-account linking.
-- NOT auto-run by Spring. Apply only after owner approval, verified backup and
-- a separate-database restore/migration drill. MySQL DDL implicitly commits.
-- Existing member/package rows deliberately remain Gym_id NULL for admin mapping.
ALTER TABLE member
  ADD COLUMN Gym_id INT NULL,
  ADD INDEX ix_member_gym_id (Gym_id),
  ADD CONSTRAINT fk_member_gym FOREIGN KEY (Gym_id) REFERENCES gym(Gym_id) ON DELETE RESTRICT;

ALTER TABLE membership
  ADD COLUMN Gym_id INT NULL,
  ADD INDEX ix_membership_gym_id (Gym_id),
  ADD CONSTRAINT fk_membership_gym FOREIGN KEY (Gym_id) REFERENCES gym(Gym_id) ON DELETE RESTRICT;

CREATE TABLE tf_gym_staff_scope (
  login_id INT NOT NULL,
  gym_id INT NOT NULL,
  granted_by INT NOT NULL,
  granted_at DATETIME(6) NOT NULL,
  PRIMARY KEY(login_id,gym_id),
  INDEX ix_tf_gym_staff_gym (gym_id,login_id),
  CONSTRAINT fk_tf_gym_staff_login FOREIGN KEY(login_id) REFERENCES login(id) ON DELETE RESTRICT,
  CONSTRAINT fk_tf_gym_staff_gym FOREIGN KEY(gym_id) REFERENCES gym(Gym_id) ON DELETE RESTRICT,
  CONSTRAINT fk_tf_gym_staff_grantor FOREIGN KEY(granted_by) REFERENCES login(id) ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE tf_member_account_link (
  member_id INT NOT NULL PRIMARY KEY,
  platform_member_id INT NOT NULL,
  gym_id INT NOT NULL,
  linked_at DATETIME(6) NOT NULL,
  link_method VARCHAR(24) NOT NULL,
  INDEX ix_tf_member_link_account (platform_member_id,gym_id),
  UNIQUE KEY uq_tf_member_link_gym_account (gym_id,platform_member_id),
  CONSTRAINT fk_tf_member_link_record FOREIGN KEY(member_id) REFERENCES member(Member_id) ON DELETE RESTRICT,
  CONSTRAINT fk_tf_member_link_account FOREIGN KEY(platform_member_id) REFERENCES platform_member(Member_id) ON DELETE RESTRICT,
  CONSTRAINT fk_tf_member_link_gym FOREIGN KEY(gym_id) REFERENCES gym(Gym_id) ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE tf_member_link_request (
  request_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  member_id INT NOT NULL,
  gym_id INT NOT NULL,
  email_digest CHAR(64) NOT NULL,
  challenge_hash VARCHAR(100) NOT NULL,
  status VARCHAR(16) NOT NULL,
  requested_by INT NOT NULL,
  requested_at DATETIME(6) NOT NULL,
  expires_at DATETIME(6) NOT NULL,
  attempts TINYINT UNSIGNED NOT NULL DEFAULT 0,
  decided_at DATETIME(6) NULL,
  INDEX ix_tf_link_target (email_digest,status,expires_at),
  INDEX ix_tf_link_member (gym_id,member_id,status),
  CONSTRAINT fk_tf_link_request_member FOREIGN KEY(member_id) REFERENCES member(Member_id) ON DELETE RESTRICT,
  CONSTRAINT fk_tf_link_request_gym FOREIGN KEY(gym_id) REFERENCES gym(Gym_id) ON DELETE RESTRICT,
  CONSTRAINT fk_tf_link_request_staff FOREIGN KEY(requested_by) REFERENCES login(id) ON DELETE RESTRICT
) ENGINE=InnoDB;

-- Additional mailbox proof; included in the consolidated Phase 6C migration.
CREATE TABLE tf_email_verification (
 platform_member_id INT NOT NULL PRIMARY KEY,
 email_digest CHAR(64) NOT NULL,
 challenge_hash VARCHAR(100) NULL,
 state VARCHAR(12) NOT NULL,
 issued_by INT NOT NULL,
 issued_at DATETIME(6) NOT NULL,
 expires_at DATETIME(6) NOT NULL,
 attempts INT NOT NULL DEFAULT 0,
 verified_at DATETIME(6) NULL,
 CONSTRAINT fk_tf_email_account FOREIGN KEY(platform_member_id) REFERENCES platform_member(Member_id) ON DELETE RESTRICT,
 CONSTRAINT fk_tf_email_admin FOREIGN KEY(issued_by) REFERENCES login(id) ON DELETE RESTRICT
) ENGINE=InnoDB;
