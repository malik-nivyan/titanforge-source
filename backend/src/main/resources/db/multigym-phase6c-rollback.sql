-- Refuses rollback once any tenancy assignments, links or requests exist.
-- This protects data created after activation. Back up first even when empty.
DELIMITER //
CREATE PROCEDURE titanforge_phase6c_safe_rollback()
BEGIN
  IF (SELECT COUNT(*) FROM tf_gym_staff_scope)>0
     OR (SELECT COUNT(*) FROM tf_member_account_link)>0
     OR (SELECT COUNT(*) FROM tf_member_link_request)>0
     OR (SELECT COUNT(*) FROM tf_email_verification)>0
     OR (SELECT COUNT(*) FROM member WHERE Gym_id IS NOT NULL)>0
     OR (SELECT COUNT(*) FROM membership WHERE Gym_id IS NOT NULL)>0 THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Phase 6C rollback refused: tenancy data exists; use reviewed recovery.';
  END IF;
  DROP TABLE tf_email_verification;
  DROP TABLE tf_member_link_request;
  DROP TABLE tf_member_account_link;
  DROP TABLE tf_gym_staff_scope;
  ALTER TABLE membership DROP FOREIGN KEY fk_membership_gym, DROP INDEX ix_membership_gym_id, DROP COLUMN Gym_id;
  ALTER TABLE member DROP FOREIGN KEY fk_member_gym, DROP INDEX ix_member_gym_id, DROP COLUMN Gym_id;
END//
CALL titanforge_phase6c_safe_rollback()//
DROP PROCEDURE titanforge_phase6c_safe_rollback//
DELIMITER ;
