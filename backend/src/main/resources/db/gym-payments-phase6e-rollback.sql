-- Pre-activation empty-data rollback only. Preserve settings, evidence and audit history.
DELIMITER $$
CREATE PROCEDURE tf_rollback_6e()
BEGIN
 IF (SELECT COUNT(*) FROM tf_gym_payment_owner)+(SELECT COUNT(*) FROM tf_gym_payment_method)
  +(SELECT COUNT(*) FROM tf_gym_payment_config_audit)+(SELECT COUNT(*) FROM tf_gym_payment_submission)>0 THEN
  SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Payment configuration/evidence exists; retain records and use forward repair';
 END IF;
 DROP TABLE tf_gym_payment_submission;
 DROP TABLE tf_gym_payment_config_audit;
 DROP TABLE tf_gym_payment_method;
 DROP TABLE tf_gym_payment_owner;
END$$
DELIMITER ;
CALL tf_rollback_6e();
DROP PROCEDURE tf_rollback_6e;
