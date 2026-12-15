-- Additive; explicit approval required before applying to a working database.
CREATE TABLE tf_membership_request (
 request_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
 platform_member_id INT NOT NULL,
 gym_id INT NOT NULL,
 membership_id INT NOT NULL,
 status VARCHAR(24) NOT NULL,
 requested_at DATETIME(6) NOT NULL,
 reviewed_at DATETIME(6) NULL,
 reviewed_by INT NULL,
 member_id INT NULL,
 INDEX ix_tf_request_account (platform_member_id,requested_at),
 INDEX ix_tf_request_gym (gym_id,status,requested_at),
 FOREIGN KEY(platform_member_id) REFERENCES platform_member(Member_id) ON DELETE RESTRICT,
 FOREIGN KEY(gym_id) REFERENCES gym(Gym_id) ON DELETE RESTRICT,
 FOREIGN KEY(membership_id) REFERENCES membership(Membership_id) ON DELETE RESTRICT,
 FOREIGN KEY(reviewed_by) REFERENCES login(id) ON DELETE RESTRICT,
 FOREIGN KEY(member_id) REFERENCES member(Member_id) ON DELETE RESTRICT
) ENGINE=InnoDB;
