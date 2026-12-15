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
