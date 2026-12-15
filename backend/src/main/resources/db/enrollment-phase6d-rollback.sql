-- Empty pre-activation rollback only. Never discard requests or customer history.
DELIMITER $$
CREATE PROCEDURE tf_rollback_6d()
BEGIN
 IF (SELECT COUNT(*) FROM tf_membership_request)>0 THEN
  SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Requests exist; retain history and use forward repair';
 END IF;
 DROP TABLE tf_membership_request;
END$$
DELIMITER ;
CALL tf_rollback_6d();
DROP PROCEDURE tf_rollback_6d;
