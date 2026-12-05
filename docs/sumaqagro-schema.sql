-- SumaqAgro MySQL schema
-- Exported from a fresh MySQL database initialized by Hibernate at commit bd2b058.
-- Select an empty schema before importing this file.
-- Example: mysql --user=YOUR_USER --password YOUR_SCHEMA < docs/sumaqagro-schema.sql
-- Includes table definitions, indexes and constraints. Application startup seeds roles and plans.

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
CREATE TABLE `agroclimatic_alerts` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `description` text NOT NULL,
  `issued_at` datetime(6) NOT NULL,
  `region` text NOT NULL,
  `severity` enum('CRITICAL','HIGH','LOW','MEDIUM') NOT NULL,
  `source` text NOT NULL,
  `title` text NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `agronomist_assignment_histories` (
  `agronomist_assignment_id` bigint NOT NULL,
  `agronomist_user_id` bigint NOT NULL,
  `assigned_at` datetime(6) NOT NULL,
  `ended_at` datetime(6) NOT NULL,
  KEY `FK37hurvobgt3rbfgm53yg82acg` (`agronomist_assignment_id`),
  CONSTRAINT `FK37hurvobgt3rbfgm53yg82acg` FOREIGN KEY (`agronomist_assignment_id`) REFERENCES `agronomist_assignments` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `agronomist_assignments` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `active` bit(1) NOT NULL,
  `agronomist_user_id` bigint NOT NULL,
  `assigned_at` datetime(6) NOT NULL,
  `cooperative_id` bigint NOT NULL,
  `plot_id` bigint NOT NULL,
  `producer_user_id` bigint NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `agronomist_invitations` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `agronomist_user_id` bigint DEFAULT NULL,
  `email` varchar(150) NOT NULL,
  `invitation_token` varchar(255) NOT NULL,
  `sent_at` datetime(6) NOT NULL,
  `status` enum('ACCEPTED','EXPIRED','PENDING') NOT NULL,
  `cooperative_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_agronomist_invitations_token` (`invitation_token`),
  KEY `FKli537r64trpsp6mht04d5qw05` (`cooperative_id`),
  CONSTRAINT `FKli537r64trpsp6mht04d5qw05` FOREIGN KEY (`cooperative_id`) REFERENCES `cooperatives` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `campaign_ledgers` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `actual_yield` decimal(12,2) DEFAULT NULL,
  `crop_campaign_id` bigint NOT NULL,
  `currency` varchar(3) NOT NULL,
  `expected_yield` decimal(12,2) DEFAULT NULL,
  `frozen` bit(1) NOT NULL,
  `yield_unit` enum('QUINTAL','SACK') NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKow1cr2w4j9xy3aclv3wcxb577` (`crop_campaign_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `climate_forecasts` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `forecast_date` datetime(6) NOT NULL,
  `rain_chance` double NOT NULL,
  `region` text NOT NULL,
  `source` text NOT NULL,
  `temperature_celsius` double NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cooperative_members` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `active` bit(1) NOT NULL,
  `community` varchar(100) NOT NULL,
  `dni` varchar(8) NOT NULL,
  `joined_at` date NOT NULL,
  `first_name` varchar(100) NOT NULL,
  `last_name` varchar(100) NOT NULL,
  `user_id` bigint DEFAULT NULL,
  `cooperative_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_cooperative_members_cooperative_id_dni` (`cooperative_id`,`dni`),
  CONSTRAINT `FKkyh81syb2lth5ritp7v2giq6c` FOREIGN KEY (`cooperative_id`) REFERENCES `cooperatives` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cooperatives` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `business_name` varchar(150) NOT NULL,
  `headquarters_address` varchar(255) DEFAULT NULL,
  `institutional_email` varchar(150) DEFAULT NULL,
  `legal_representative` varchar(150) DEFAULT NULL,
  `manager_user_id` bigint NOT NULL,
  `region` varchar(100) NOT NULL,
  `ruc` varchar(11) NOT NULL,
  `switchboard_phone` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_cooperatives_ruc` (`ruc`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `crop_campaigns` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `crop_type` enum('ANDEAN_POTATO','SPECIALTY_COFFEE') NOT NULL,
  `plot_id` bigint NOT NULL,
  `season` varchar(10) NOT NULL,
  `seed_variety` varchar(60) NOT NULL,
  `seed_variety_custom` bit(1) NOT NULL,
  `sowing_date` date DEFAULT NULL,
  `status` enum('FINISHED','IN_PROGRESS') NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `expense_entries` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `category` enum('FREIGHT','INPUTS','LABOR') NOT NULL,
  `client_sync_id` varchar(64) DEFAULT NULL,
  `description` varchar(120) NOT NULL,
  `expense_date` date NOT NULL,
  `notes` varchar(255) DEFAULT NULL,
  `quantity` decimal(12,2) NOT NULL,
  `unit_price` decimal(12,2) NOT NULL,
  `unit_price_currency` varchar(3) NOT NULL,
  `campaign_ledger_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK9jlt3g2rvj4jwa28hamc8hrt` (`campaign_ledger_id`),
  CONSTRAINT `FK9jlt3g2rvj4jwa28hamc8hrt` FOREIGN KEY (`campaign_ledger_id`) REFERENCES `campaign_ledgers` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `field_inspections` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `agronomist_id` bigint NOT NULL,
  `completed_at` datetime(6) DEFAULT NULL,
  `findings` text,
  `pest_report_id` bigint NOT NULL,
  `plot_id` bigint NOT NULL,
  `scheduled_at` datetime(6) NOT NULL,
  `status` enum('COMPLETED','SCHEDULED') NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK8jfhr504gpjvorkj5sa6owyyt` (`pest_report_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `field_plots` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `agro_monitoring_polygon_id` varchar(255) DEFAULT NULL,
  `area_hectares` decimal(10,2) NOT NULL,
  `boundary` text,
  `cooperative_id` bigint DEFAULT NULL,
  `cooperative_member_id` bigint DEFAULT NULL,
  `name` varchar(100) NOT NULL,
  `owner_user_id` bigint NOT NULL,
  `region` varchar(150) NOT NULL,
  `soil_organic_matter_percentage` decimal(5,2) DEFAULT NULL,
  `soil_ph` decimal(4,2) DEFAULT NULL,
  `soil_recorded_at` date DEFAULT NULL,
  `soil_texture` enum('CLAY','CLAY_LOAM','LOAMY','SANDY','SANDY_LOAM','SILTY') DEFAULT NULL,
  `status` enum('ACTIVE_MONITORING','WITHOUT_POLYGON') NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_owner_user_id_name` (`owner_user_id`,`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `harvest_batches` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `batch_code` varchar(40) NOT NULL,
  `coffee_cupping_score` decimal(5,2) DEFAULT NULL,
  `coffee_ferment_defect` bit(1) NOT NULL,
  `cooperative_id` bigint NOT NULL,
  `crop_type` enum('ANDEAN_POTATO','SPECIALTY_COFFEE') NOT NULL,
  `first_caliber_percentage` decimal(5,2) DEFAULT NULL,
  `harvested_on` date NOT NULL,
  `member_id` bigint NOT NULL,
  `net_weight_kg` decimal(12,3) DEFAULT NULL,
  `pest_damage_percentage` decimal(5,2) DEFAULT NULL,
  `plot_id` bigint NOT NULL,
  `quality_category` enum('B_GRADE_REQUIRES_SORTING','COMMERCIAL_COFFEE','PREMIUM_GOLD','SPECIALTY_COFFEE','STANDARD') DEFAULT NULL,
  `quality_score` decimal(5,2) DEFAULT NULL,
  `registered_at` datetime(6) NOT NULL,
  `sample_identifier` varchar(40) DEFAULT NULL,
  `sample_weight_kg` decimal(12,3) DEFAULT NULL,
  `second_caliber_percentage` decimal(5,2) DEFAULT NULL,
  `status` enum('CERTIFIED','GRADED','PENDING') NOT NULL,
  `third_caliber_percentage` decimal(5,2) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_harvest_batches_batch_code` (`batch_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `password_reset_tokens` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `consumed_at` datetime(6) DEFAULT NULL,
  `expires_at` datetime(6) NOT NULL,
  `token_hash` varchar(64) NOT NULL,
  `user_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKajre85ybxavf1tt4omkrs5p6g` (`token_hash`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `payments` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `amount` decimal(10,2) NOT NULL,
  `attempted_at` datetime(6) NOT NULL,
  `billing_cycle` enum('ANNUAL','MONTHLY') NOT NULL,
  `plan_code` enum('COOPERATIVE_PRO','SEED','TECHNICAL_ADVISOR') NOT NULL,
  `provider_payment_id` varchar(40) DEFAULT NULL,
  `reference` varchar(50) NOT NULL,
  `status` varchar(20) NOT NULL,
  `subscription_id` bigint DEFAULT NULL,
  `user_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKxqxnoljqu6mkrkwwcnfisx38` (`reference`),
  CONSTRAINT `payments_chk_1` CHECK ((`status` in (_utf8mb4'PENDING',_utf8mb4'COMPLETED',_utf8mb4'REJECTED')))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pest_reports` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `description` text NOT NULL,
  `plot_id` bigint NOT NULL,
  `reporter_id` bigint NOT NULL,
  `severity` enum('HIGH','LOW','MEDIUM','SEVERE') NOT NULL,
  `status` enum('INSPECTED','PENDING','RESOLVED') NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `plans` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `annual_price` decimal(10,2) NOT NULL,
  `code` enum('COOPERATIVE_PRO','SEED','TECHNICAL_ADVISOR') NOT NULL,
  `monthly_price` decimal(10,2) NOT NULL,
  `producer_limit` int NOT NULL,
  `registered_plot_limit` int NOT NULL,
  `supervised_plot_limit` int NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKbsiq2g7uq9l49v27bsijicsys` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `profiles` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `dni` varchar(8) DEFAULT NULL,
  `first_name` varchar(100) NOT NULL,
  `last_name` varchar(100) NOT NULL,
  `phone_number` varchar(20) DEFAULT NULL,
  `photo_url` varchar(255) DEFAULT NULL,
  `preferred_language` enum('EN','ES') NOT NULL,
  `sector` varchar(100) DEFAULT NULL,
  `user_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_profiles_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `quality_certificates` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `certificate_hash` varchar(64) NOT NULL,
  `certificate_number` varchar(40) NOT NULL,
  `harvest_batch_id` bigint NOT NULL,
  `issued_at` datetime(6) NOT NULL,
  `issued_by_user_id` bigint NOT NULL,
  `quality_category` enum('B_GRADE_REQUIRES_SORTING','COMMERCIAL_COFFEE','PREMIUM_GOLD','SPECIALTY_COFFEE','STANDARD') NOT NULL,
  `status` enum('ACTIVE','REVOKED') NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_quality_certificates_certificate_number` (`certificate_number`),
  UNIQUE KEY `uk_quality_certificates_harvest_batch_id` (`harvest_batch_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `regional_bulletins` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `agronomist_id` bigint NOT NULL,
  `content` text NOT NULL,
  `published_at` datetime(6) NOT NULL,
  `region` text NOT NULL,
  `title` text NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `roles` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `name` enum('ROLE_AGRONOMIST','ROLE_COOPERATIVE_DIRECTOR','ROLE_FARMER') NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKofx66keruapi6vyqpv6f2or37` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `satellite_observations` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `captured_at` datetime(6) NOT NULL,
  `cloud_coverage_percent` double NOT NULL,
  `import_key` varchar(32) DEFAULT NULL,
  `ndvi_mean` double DEFAULT NULL,
  `ndwi_mean` double DEFAULT NULL,
  `plot_id` bigint NOT NULL,
  `source` text NOT NULL,
  `surface_temp_kelvin` double DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_satellite_observations_import_key` (`import_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `subscriptions` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `billing_cycle` enum('ANNUAL','MONTHLY') NOT NULL,
  `end_date` date NOT NULL,
  `plan_code` enum('COOPERATIVE_PRO','SEED','TECHNICAL_ADVISOR') NOT NULL,
  `start_date` date NOT NULL,
  `status` enum('ACTIVE','CANCELLED') NOT NULL,
  `user_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKl3ommhd1n0tu0k2va0cbp87qe` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `technical_prescriptions` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `agronomist_id` bigint NOT NULL,
  `application_date` date NOT NULL,
  `applied_at` datetime(6) DEFAULT NULL,
  `dosage` text NOT NULL,
  `instructions` text NOT NULL,
  `pest_report_id` bigint NOT NULL,
  `plot_id` bigint NOT NULL,
  `product` text NOT NULL,
  `status` enum('APPLIED','ISSUED') NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKfkk0gkqx9ndq4qlgtrm4421c0` (`pest_report_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_roles` (
  `user_id` bigint NOT NULL,
  `role_id` bigint NOT NULL,
  PRIMARY KEY (`user_id`,`role_id`),
  KEY `FKh8ciramu9cc9q3qcqiv4ue8a6` (`role_id`),
  CONSTRAINT `FKh8ciramu9cc9q3qcqiv4ue8a6` FOREIGN KEY (`role_id`) REFERENCES `roles` (`id`),
  CONSTRAINT `FKhfh9dx7w3ubf1co1vdev94g3f` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `email` varchar(254) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK6dotkott2kjsp8vw4d0m25fb7` (`email`)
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
