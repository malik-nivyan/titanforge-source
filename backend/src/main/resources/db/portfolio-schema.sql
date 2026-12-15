-- TitanForge empty-database baseline. Schema only; no records, secrets or owner assignments.
-- Import once into a NEW EMPTY database, never over an existing installation.

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `check_in` (
  `checkin_id` int NOT NULL AUTO_INCREMENT,
  `checkin_time` datetime(6) NOT NULL,
  `gym_id` int NOT NULL,
  `member_id` int NOT NULL,
  `request_key` varchar(36) CHARACTER SET ascii COLLATE ascii_bin DEFAULT NULL,
  PRIMARY KEY (`checkin_id`),
  UNIQUE KEY `uq_checkin_request_key` (`request_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `favorite_gym` (
  `favorite_id` int NOT NULL AUTO_INCREMENT,
  `gym_id` int NOT NULL,
  `member_id` int NOT NULL,
  `saved_at` datetime(6) NOT NULL,
  PRIMARY KEY (`favorite_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `gym` (
  `gym_id` int NOT NULL AUTO_INCREMENT,
  `address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `city` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `cover_image_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `description` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `latitude` double DEFAULT NULL,
  `longitude` double DEFAULT NULL,
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `phone` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `timings` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`gym_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `login` (
  `id` int NOT NULL AUTO_INCREMENT,
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `role` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `username` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK3svxcq6q51yfdg253l6x3dget` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `member` (
  `Member_id` int NOT NULL,
  `first_name` varchar(255) NOT NULL,
  `last_name` varchar(255) NOT NULL,
  `gender` varchar(255) DEFAULT NULL,
  `Age` int DEFAULT NULL,
  `phone` varchar(255) DEFAULT NULL,
  `email` varchar(255) DEFAULT NULL,
  `Join_date` date DEFAULT NULL,
  `Trainer_id` int DEFAULT NULL,
  `status` varchar(255) DEFAULT NULL,
  `Membership_id` int DEFAULT NULL,
  `Gym_id` int DEFAULT NULL,
  PRIMARY KEY (`Member_id`),
  KEY `fk_member_trainer` (`Trainer_id`),
  KEY `fk_member_membership` (`Membership_id`),
  KEY `idx_member_firstname` (`first_name`),
  KEY `idx_member_lastname` (`last_name`),
  KEY `idx_member_email` (`email`),
  KEY `ix_member_gym_id` (`Gym_id`),
  CONSTRAINT `fk_member_gym` FOREIGN KEY (`Gym_id`) REFERENCES `gym` (`gym_id`) ON DELETE RESTRICT,
  CONSTRAINT `fk_member_membership` FOREIGN KEY (`Membership_id`) REFERENCES `membership` (`Membership_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_member_trainer` FOREIGN KEY (`Trainer_id`) REFERENCES `trainer` (`Trainer_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `member_subscription` (
  `subscription_id` int NOT NULL AUTO_INCREMENT,
  `end_date` date DEFAULT NULL,
  `member_id` int NOT NULL,
  `plan_id` int NOT NULL,
  `start_date` date NOT NULL,
  `status` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`subscription_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `membership` (
  `Membership_id` int NOT NULL,
  `name` varchar(255) NOT NULL,
  `Duration_months` int NOT NULL,
  `fee` decimal(19,2) DEFAULT NULL,
  `Gym_id` int DEFAULT NULL,
  PRIMARY KEY (`Membership_id`),
  KEY `ix_membership_gym_id` (`Gym_id`),
  CONSTRAINT `fk_membership_gym` FOREIGN KEY (`Gym_id`) REFERENCES `gym` (`gym_id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `payment` (
  `Payment_id` int NOT NULL AUTO_INCREMENT,
  `Member_id` int NOT NULL,
  `amount` decimal(19,2) DEFAULT NULL,
  `Payment_date` date DEFAULT NULL,
  `payment_method` varchar(255) DEFAULT NULL,
  `status` varchar(255) DEFAULT NULL,
  `deleted` bit(1) DEFAULT NULL,
  `request_key` varchar(36) CHARACTER SET ascii COLLATE ascii_bin DEFAULT NULL,
  `obligation_id` int DEFAULT NULL,
  `reference` varchar(36) CHARACTER SET ascii COLLATE ascii_bin DEFAULT NULL,
  `source` varchar(20) DEFAULT NULL,
  `recorded_by` varchar(255) DEFAULT NULL,
  `entry_mode` varchar(10) DEFAULT NULL,
  `expected_date` date DEFAULT NULL,
  PRIMARY KEY (`Payment_id`),
  UNIQUE KEY `uq_payment_request_key` (`request_key`),
  UNIQUE KEY `uq_payment_reference` (`reference`),
  KEY `fk_payment_member` (`Member_id`),
  KEY `idx_payment_status` (`status`),
  KEY `ix_payment_obligation` (`obligation_id`),
  CONSTRAINT `fk_payment_member` FOREIGN KEY (`Member_id`) REFERENCES `member` (`Member_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_payment_obligation` FOREIGN KEY (`obligation_id`) REFERENCES `payment_obligation` (`obligation_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `payment_audit` (
  `audit_id` bigint NOT NULL AUTO_INCREMENT,
  `obligation_id` int NOT NULL,
  `payment_id` int DEFAULT NULL,
  `event_type` varchar(40) NOT NULL,
  `actor` varchar(255) NOT NULL,
  `occurred_at` datetime(6) NOT NULL,
  `expected_date` date DEFAULT NULL,
  PRIMARY KEY (`audit_id`),
  KEY `ix_audit_obligation` (`obligation_id`,`audit_id`),
  KEY `fk_audit_receipt` (`payment_id`),
  CONSTRAINT `fk_audit_obligation` FOREIGN KEY (`obligation_id`) REFERENCES `payment_obligation` (`obligation_id`),
  CONSTRAINT `fk_audit_receipt` FOREIGN KEY (`payment_id`) REFERENCES `payment` (`Payment_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `payment_obligation` (
  `obligation_id` int NOT NULL AUTO_INCREMENT,
  `member_id` int NOT NULL,
  `membership_id` int NOT NULL,
  `member_name` varchar(255) NOT NULL,
  `package_name` varchar(255) NOT NULL,
  `duration_months` int NOT NULL,
  `agreed_amount` decimal(19,2) NOT NULL,
  `created_date` date NOT NULL,
  `expected_date` date DEFAULT NULL,
  `request_key` varchar(36) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `created_by` varchar(255) NOT NULL,
  PRIMARY KEY (`obligation_id`),
  UNIQUE KEY `uq_obligation_request` (`request_key`),
  KEY `ix_obligation_member_package` (`member_id`,`membership_id`),
  KEY `ix_obligation_due` (`expected_date`),
  KEY `fk_obligation_package` (`membership_id`),
  CONSTRAINT `fk_obligation_member` FOREIGN KEY (`member_id`) REFERENCES `member` (`Member_id`),
  CONSTRAINT `fk_obligation_package` FOREIGN KEY (`membership_id`) REFERENCES `membership` (`Membership_id`),
  CONSTRAINT `ck_obligation_duration` CHECK ((`duration_months` > 0)),
  CONSTRAINT `ck_obligation_price` CHECK ((`agreed_amount` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `platform_member` (
  `member_id` int NOT NULL AUTO_INCREMENT,
  `email` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `full_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `joined_date` date DEFAULT NULL,
  `password_hash` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `phone` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`member_id`),
  UNIQUE KEY `UKhf1x16xx5c5mxqh690q0n4s8` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `subscription_payment` (
  `payment_id` int NOT NULL AUTO_INCREMENT,
  `subscription_id` int NOT NULL,
  `member_id` int NOT NULL,
  `amount` decimal(19,2) NOT NULL,
  `status` varchar(20) NOT NULL,
  `receipt_reference` varchar(100) CHARACTER SET ascii COLLATE ascii_bin DEFAULT NULL,
  `payment_method` varchar(80) DEFAULT NULL,
  `payment_date` date DEFAULT NULL,
  `confirmed_by` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`payment_id`),
  UNIQUE KEY `uq_subscription_payment` (`subscription_id`),
  UNIQUE KEY `uq_subscription_receipt` (`receipt_reference`),
  KEY `ix_subscription_payment_member_status` (`member_id`,`status`),
  CONSTRAINT `fk_subscription_payment_member` FOREIGN KEY (`member_id`) REFERENCES `platform_member` (`member_id`),
  CONSTRAINT `fk_subscription_payment_subscription` FOREIGN KEY (`subscription_id`) REFERENCES `member_subscription` (`subscription_id`),
  CONSTRAINT `ck_subscription_payment_amount` CHECK ((`amount` >= 0)),
  CONSTRAINT `ck_subscription_payment_status` CHECK ((`status` in (_utf8mb4'Pending',_utf8mb4'Paid',_utf8mb4'Cancelled')))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `subscription_plan` (
  `plan_id` int NOT NULL AUTO_INCREMENT,
  `checkins_per_month` int DEFAULT NULL,
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `monthly_fee` decimal(19,2) NOT NULL,
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`plan_id`),
  CONSTRAINT `subscription_plan_chk_1` CHECK ((`monthly_fee` >= 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tf_auth_session` (
  `session_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `auth_context` varchar(6) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `subject_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `role_name` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `created_at` timestamp(3) NOT NULL,
  `expires_at` timestamp(3) NOT NULL,
  `revoked` tinyint(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (`session_id`),
  KEY `ix_tf_auth_session_expiry` (`expires_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tf_email_verification` (
  `platform_member_id` int NOT NULL,
  `email_digest` char(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `challenge_hash` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `state` varchar(12) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `issued_by` int NOT NULL,
  `issued_at` datetime(6) NOT NULL,
  `expires_at` datetime(6) NOT NULL,
  `attempts` int NOT NULL DEFAULT '0',
  `verified_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`platform_member_id`),
  KEY `fk_tf_email_admin` (`issued_by`),
  CONSTRAINT `fk_tf_email_account` FOREIGN KEY (`platform_member_id`) REFERENCES `platform_member` (`member_id`) ON DELETE RESTRICT,
  CONSTRAINT `fk_tf_email_admin` FOREIGN KEY (`issued_by`) REFERENCES `login` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tf_gym_payment_config_audit` (
  `audit_id` bigint NOT NULL AUTO_INCREMENT,
  `gym_id` int NOT NULL,
  `actor_id` int NOT NULL,
  `event_type` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL,
  `subject` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `before_hash` char(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `after_hash` char(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `occurred_at` datetime(6) NOT NULL,
  PRIMARY KEY (`audit_id`),
  KEY `ix_tf_payment_config_audit` (`gym_id`,`audit_id`),
  KEY `actor_id` (`actor_id`),
  CONSTRAINT `tf_gym_payment_config_audit_ibfk_1` FOREIGN KEY (`gym_id`) REFERENCES `gym` (`gym_id`) ON DELETE RESTRICT,
  CONSTRAINT `tf_gym_payment_config_audit_ibfk_2` FOREIGN KEY (`actor_id`) REFERENCES `login` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tf_gym_payment_method` (
  `gym_id` int NOT NULL,
  `method` varchar(24) COLLATE utf8mb4_unicode_ci NOT NULL,
  `enabled` tinyint(1) NOT NULL,
  `details_enc` text COLLATE utf8mb4_unicode_ci NOT NULL,
  `instructions` varchar(1000) COLLATE utf8mb4_unicode_ci NOT NULL,
  `version` bigint NOT NULL,
  `updated_by` int NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  PRIMARY KEY (`gym_id`,`method`),
  KEY `updated_by` (`updated_by`),
  CONSTRAINT `tf_gym_payment_method_ibfk_1` FOREIGN KEY (`gym_id`) REFERENCES `gym` (`gym_id`) ON DELETE RESTRICT,
  CONSTRAINT `tf_gym_payment_method_ibfk_2` FOREIGN KEY (`updated_by`) REFERENCES `login` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tf_gym_payment_owner` (
  `gym_id` int NOT NULL,
  `login_id` int NOT NULL,
  `granted_by` int NOT NULL,
  `granted_at` datetime(6) NOT NULL,
  PRIMARY KEY (`gym_id`,`login_id`),
  KEY `login_id` (`login_id`),
  KEY `granted_by` (`granted_by`),
  CONSTRAINT `tf_gym_payment_owner_ibfk_1` FOREIGN KEY (`gym_id`) REFERENCES `gym` (`gym_id`) ON DELETE RESTRICT,
  CONSTRAINT `tf_gym_payment_owner_ibfk_2` FOREIGN KEY (`login_id`) REFERENCES `login` (`id`) ON DELETE RESTRICT,
  CONSTRAINT `tf_gym_payment_owner_ibfk_3` FOREIGN KEY (`granted_by`) REFERENCES `login` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tf_gym_payment_submission` (
  `submission_id` bigint NOT NULL AUTO_INCREMENT,
  `gym_id` int NOT NULL,
  `platform_member_id` int NOT NULL,
  `member_id` int NOT NULL,
  `obligation_id` int NOT NULL,
  `request_id` bigint DEFAULT NULL,
  `method` varchar(24) COLLATE utf8mb4_unicode_ci NOT NULL,
  `reference_hash` char(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `reference_enc` text COLLATE utf8mb4_unicode_ci NOT NULL,
  `amount` decimal(19,2) NOT NULL,
  `status` varchar(16) COLLATE utf8mb4_unicode_ci NOT NULL,
  `submission_key` char(36) COLLATE utf8mb4_unicode_ci NOT NULL,
  `receipt_key` char(36) COLLATE utf8mb4_unicode_ci NOT NULL,
  `payment_id` int DEFAULT NULL,
  `submitted_at` datetime(6) NOT NULL,
  `reviewed_at` datetime(6) DEFAULT NULL,
  `reviewed_by` int DEFAULT NULL,
  PRIMARY KEY (`submission_id`),
  UNIQUE KEY `submission_key` (`submission_key`),
  UNIQUE KEY `receipt_key` (`receipt_key`),
  UNIQUE KEY `uq_tf_gym_reference` (`gym_id`,`method`,`reference_hash`),
  UNIQUE KEY `payment_id` (`payment_id`),
  KEY `ix_tf_gym_submission_queue` (`gym_id`,`status`,`submission_id`),
  KEY `ix_tf_member_submissions` (`platform_member_id`,`submission_id`),
  KEY `member_id` (`member_id`),
  KEY `obligation_id` (`obligation_id`),
  KEY `request_id` (`request_id`),
  KEY `reviewed_by` (`reviewed_by`),
  CONSTRAINT `tf_gym_payment_submission_ibfk_1` FOREIGN KEY (`gym_id`) REFERENCES `gym` (`gym_id`) ON DELETE RESTRICT,
  CONSTRAINT `tf_gym_payment_submission_ibfk_2` FOREIGN KEY (`platform_member_id`) REFERENCES `platform_member` (`member_id`) ON DELETE RESTRICT,
  CONSTRAINT `tf_gym_payment_submission_ibfk_3` FOREIGN KEY (`member_id`) REFERENCES `member` (`Member_id`) ON DELETE RESTRICT,
  CONSTRAINT `tf_gym_payment_submission_ibfk_4` FOREIGN KEY (`obligation_id`) REFERENCES `payment_obligation` (`obligation_id`) ON DELETE RESTRICT,
  CONSTRAINT `tf_gym_payment_submission_ibfk_5` FOREIGN KEY (`request_id`) REFERENCES `tf_membership_request` (`request_id`) ON DELETE RESTRICT,
  CONSTRAINT `tf_gym_payment_submission_ibfk_6` FOREIGN KEY (`payment_id`) REFERENCES `payment` (`Payment_id`) ON DELETE RESTRICT,
  CONSTRAINT `tf_gym_payment_submission_ibfk_7` FOREIGN KEY (`reviewed_by`) REFERENCES `login` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tf_gym_staff_scope` (
  `login_id` int NOT NULL,
  `gym_id` int NOT NULL,
  `granted_by` int NOT NULL,
  `granted_at` datetime(6) NOT NULL,
  PRIMARY KEY (`login_id`,`gym_id`),
  KEY `ix_tf_gym_staff_gym` (`gym_id`,`login_id`),
  KEY `fk_tf_gym_staff_grantor` (`granted_by`),
  CONSTRAINT `fk_tf_gym_staff_grantor` FOREIGN KEY (`granted_by`) REFERENCES `login` (`id`) ON DELETE RESTRICT,
  CONSTRAINT `fk_tf_gym_staff_gym` FOREIGN KEY (`gym_id`) REFERENCES `gym` (`gym_id`) ON DELETE RESTRICT,
  CONSTRAINT `fk_tf_gym_staff_login` FOREIGN KEY (`login_id`) REFERENCES `login` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tf_member_account_link` (
  `member_id` int NOT NULL,
  `platform_member_id` int NOT NULL,
  `gym_id` int NOT NULL,
  `linked_at` datetime(6) NOT NULL,
  `link_method` varchar(24) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`member_id`),
  UNIQUE KEY `uq_tf_member_link_gym_account` (`gym_id`,`platform_member_id`),
  KEY `ix_tf_member_link_account` (`platform_member_id`,`gym_id`),
  CONSTRAINT `fk_tf_member_link_account` FOREIGN KEY (`platform_member_id`) REFERENCES `platform_member` (`member_id`) ON DELETE RESTRICT,
  CONSTRAINT `fk_tf_member_link_gym` FOREIGN KEY (`gym_id`) REFERENCES `gym` (`gym_id`) ON DELETE RESTRICT,
  CONSTRAINT `fk_tf_member_link_record` FOREIGN KEY (`member_id`) REFERENCES `member` (`Member_id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tf_member_link_request` (
  `request_id` bigint NOT NULL AUTO_INCREMENT,
  `member_id` int NOT NULL,
  `gym_id` int NOT NULL,
  `email_digest` char(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `challenge_hash` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `status` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `requested_by` int NOT NULL,
  `requested_at` datetime(6) NOT NULL,
  `expires_at` datetime(6) NOT NULL,
  `attempts` tinyint unsigned NOT NULL DEFAULT '0',
  `decided_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`request_id`),
  KEY `ix_tf_link_target` (`email_digest`,`status`,`expires_at`),
  KEY `ix_tf_link_member` (`gym_id`,`member_id`,`status`),
  KEY `fk_tf_link_request_member` (`member_id`),
  KEY `fk_tf_link_request_staff` (`requested_by`),
  CONSTRAINT `fk_tf_link_request_gym` FOREIGN KEY (`gym_id`) REFERENCES `gym` (`gym_id`) ON DELETE RESTRICT,
  CONSTRAINT `fk_tf_link_request_member` FOREIGN KEY (`member_id`) REFERENCES `member` (`Member_id`) ON DELETE RESTRICT,
  CONSTRAINT `fk_tf_link_request_staff` FOREIGN KEY (`requested_by`) REFERENCES `login` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tf_membership_request` (
  `request_id` bigint NOT NULL AUTO_INCREMENT,
  `platform_member_id` int NOT NULL,
  `gym_id` int NOT NULL,
  `membership_id` int NOT NULL,
  `status` varchar(24) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `requested_at` datetime(6) NOT NULL,
  `reviewed_at` datetime(6) DEFAULT NULL,
  `reviewed_by` int DEFAULT NULL,
  `member_id` int DEFAULT NULL,
  PRIMARY KEY (`request_id`),
  KEY `ix_tf_request_account` (`platform_member_id`,`requested_at`),
  KEY `ix_tf_request_gym` (`gym_id`,`status`,`requested_at`),
  KEY `membership_id` (`membership_id`),
  KEY `reviewed_by` (`reviewed_by`),
  KEY `member_id` (`member_id`),
  CONSTRAINT `tf_membership_request_ibfk_1` FOREIGN KEY (`platform_member_id`) REFERENCES `platform_member` (`member_id`) ON DELETE RESTRICT,
  CONSTRAINT `tf_membership_request_ibfk_2` FOREIGN KEY (`gym_id`) REFERENCES `gym` (`gym_id`) ON DELETE RESTRICT,
  CONSTRAINT `tf_membership_request_ibfk_3` FOREIGN KEY (`membership_id`) REFERENCES `membership` (`Membership_id`) ON DELETE RESTRICT,
  CONSTRAINT `tf_membership_request_ibfk_4` FOREIGN KEY (`reviewed_by`) REFERENCES `login` (`id`) ON DELETE RESTRICT,
  CONSTRAINT `tf_membership_request_ibfk_5` FOREIGN KEY (`member_id`) REFERENCES `member` (`Member_id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tf_refresh_token` (
  `token_hash` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `session_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `created_at` timestamp(3) NOT NULL,
  `used_at` timestamp(3) NULL DEFAULT NULL,
  `replacement_hash` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`token_hash`),
  KEY `ix_tf_refresh_session` (`session_id`),
  CONSTRAINT `fk_tf_refresh_session` FOREIGN KEY (`session_id`) REFERENCES `tf_auth_session` (`session_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `trainer` (
  `Trainer_id` int NOT NULL,
  `first_name` varchar(255) NOT NULL,
  `last_name` varchar(255) NOT NULL,
  `gender` varchar(255) DEFAULT NULL,
  `Age` int DEFAULT NULL,
  `phone` varchar(255) DEFAULT NULL,
  `email` varchar(255) DEFAULT NULL,
  `specialization` varchar(255) DEFAULT NULL,
  `Hire_date` date DEFAULT NULL,
  `gym_id` int DEFAULT NULL,
  PRIMARY KEY (`Trainer_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

