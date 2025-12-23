-- MySQL dump 10.13  Distrib 8.0.38, for Win64 (x86_64)
--
-- Host: localhost    Database: cyberalcon
-- ------------------------------------------------------
-- Server version	9.0.0

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `client`
--

DROP TABLE IF EXISTS `client`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `client` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `client_name` varchar(255) NOT NULL,
  `client_type` varchar(255) NOT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `client`
--

LOCK TABLES `client` WRITE;
/*!40000 ALTER TABLE `client` DISABLE KEYS */;
INSERT INTO `client` VALUES (1,'DUMMY_CLIENT','EXTERNAL',1,'2025-12-23 19:23:34');
/*!40000 ALTER TABLE `client` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `login_audit`
--

DROP TABLE IF EXISTS `login_audit`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `login_audit` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint unsigned NOT NULL,
  `login_dtime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `status` varchar(20) NOT NULL,
  `client_ip` varchar(45) DEFAULT NULL,
  `client_device` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_login_audit_user_id` (`user_id`),
  KEY `idx_login_audit_login_dtime` (`login_dtime`),
  KEY `idx_login_audit_status` (`status`),
  CONSTRAINT `fk_login_audit_user` FOREIGN KEY (`user_id`) REFERENCES `user_account` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `login_audit`
--

LOCK TABLES `login_audit` WRITE;
/*!40000 ALTER TABLE `login_audit` DISABLE KEYS */;
/*!40000 ALTER TABLE `login_audit` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user_account`
--

DROP TABLE IF EXISTS `user_account`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_account` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `username` varchar(255) NOT NULL,
  `email` varchar(255) DEFAULT NULL,
  `first_name` varchar(100) NOT NULL,
  `last_name` varchar(100) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `roles` varchar(255) DEFAULT 'ADMIN',
  `user_type` varchar(20) NOT NULL,
  `client_id` bigint unsigned DEFAULT NULL,
  `created_by` bigint unsigned NOT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `is_locked` tinyint(1) NOT NULL DEFAULT '0',
  `last_login_at` datetime DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`),
  UNIQUE KEY `email` (`email`),
  KEY `idx_user_account_username` (`username`),
  KEY `fk_user_account_client` (`client_id`),
  CONSTRAINT `fk_user_account_client` FOREIGN KEY (`client_id`) REFERENCES `client` (`id`),
  CONSTRAINT `chk_user_type_client` CHECK ((((`user_type` = _utf8mb4'INTERNAL') and (`client_id` is null)) or ((`user_type` = _utf8mb4'CLIENT') and (`client_id` is not null))))
) ENGINE=InnoDB AUTO_INCREMENT=20 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user_account`
--

LOCK TABLES `user_account` WRITE;
/*!40000 ALTER TABLE `user_account` DISABLE KEYS */;
INSERT INTO `user_account` VALUES (1,'kanha02','kanha@cyberalcon.com','','','$2a$10$pxXz12qD0akHI5HaXAsG9uQFAQAUcObjsvK2.2L9EbcvZxlJJlOqC','ADMIN','INTERNAL',NULL,0,1,0,NULL,'2025-12-09 08:12:26','2025-12-23 19:14:21'),(2,'amit18','amit@cyberalcon.com','','','$2a$10$iMhisihVNpiC1ZlJh8UjfufVhW1DM4alV8.3llPbrTP5u3rD2KWMK','ADMIN','INTERNAL',NULL,0,1,0,NULL,'2025-12-09 08:12:26','2025-12-23 19:14:21'),(3,'reshma85','reshma@cyberalcon.com','','','$2a$10$vH7EnoNfTTQniGMicRg1CuTQcqjjrga4Kt.vLm9hOrLsifZ4gMT86','USER','INTERNAL',NULL,0,1,0,NULL,'2025-12-09 08:12:26','2025-12-23 19:14:21'),(4,'deepak2022','deepak@cyberalcon.com','','','$2a$10$TLk0yjp6/GmXIe0SrutyHeWw3BtIJc.Gm/fSzv0z06XMz4MTBj69u','USER','INTERNAL',NULL,0,1,0,NULL,'2025-12-09 08:22:35','2025-12-23 19:14:21'),(5,'sanika52','sanika@cyberalcon.com','','','$2a$10$jGqM3VfnVArpaOFTOaGnPOVtNTauS70ozOoFdPSh046wZZq3TVGkS','ADMIN','INTERNAL',NULL,0,1,0,NULL,'2025-12-09 08:22:35','2025-12-23 19:14:21'),(6,'raj208','raj@cyberalcon.com','','','$2a$10$JgdNmta1.KZMlOnfVI5c9.WEO5Vl04AWOZmU8J5H2BHzTgw5QHqcO','USER','INTERNAL',NULL,0,1,0,NULL,'2025-12-09 08:22:35','2025-12-23 19:14:21'),(7,'admin','admin@system.com','','','$2a$10$WBF2dqTaFr93wahuy3IOdebSxpkOFFd5.wmNW/PGZ5zEvBgpxIJyG','ADMIN','INTERNAL',NULL,0,1,0,NULL,'2025-12-09 10:29:36','2025-12-23 19:14:21'),(8,'admin3','admin3@system.com','','','$2a$10$i.Yy.BeaExDsz5GoZNqtNOKh4axPZy2gk6TtfSp1vnIrdfjNCppoK','ADMIN3','INTERNAL',NULL,0,1,0,NULL,'2025-12-10 13:17:31','2025-12-23 19:14:21'),(9,'admin2','admin2@system.com','','','$2a$10$sKFUa8QM.00Qkj9KLpuxheKQRbF76IO0UVAGusEaAHDLmVA.N3zi2','ADMIN','INTERNAL',NULL,0,1,0,NULL,'2025-12-10 14:21:22','2025-12-23 19:14:21'),(10,'internal_admin1','internal_admin1@test.com','Internal','Admin1','$2a$10$abcdefghijklmnopqrstuv','ADMIN','INTERNAL',NULL,7,1,0,NULL,'2025-12-23 19:26:55','2025-12-23 19:26:55'),(11,'security_user1','security1@test.com','Security','User1','$2a$10$abcdefghijklmnopqrstuv','ADMIN','INTERNAL',NULL,7,1,0,NULL,'2025-12-23 19:26:55','2025-12-23 19:26:55'),(12,'it_support1','itsupport1@test.com','IT','Support','$2a$10$abcdefghijklmnopqrstuv','ADMIN','INTERNAL',NULL,7,1,0,NULL,'2025-12-23 19:26:55','2025-12-23 19:26:55'),(13,'ops_user1','ops1@test.com','Ops','User1','$2a$10$abcdefghijklmnopqrstuv','ADMIN','INTERNAL',NULL,7,1,0,NULL,'2025-12-23 19:26:55','2025-12-23 19:26:55'),(14,'audit_user1','audit1@test.com','Audit','User1','$2a$10$abcdefghijklmnopqrstuv','ADMIN','INTERNAL',NULL,7,1,0,NULL,'2025-12-23 19:26:55','2025-12-23 19:26:55'),(15,'client_admin1','client_admin1@test.com','Client','Admin1','$2a$10$abcdefghijklmnopqrstuv','ADMIN','CLIENT',1,7,1,0,NULL,'2025-12-23 19:26:55','2025-12-23 19:26:55'),(16,'client_user1','client_user1@test.com','Client','User1','$2a$10$abcdefghijklmnopqrstuv','ADMIN','CLIENT',1,7,1,0,NULL,'2025-12-23 19:26:55','2025-12-23 19:26:55'),(17,'client_user2','client_user2@test.com','Client','User2','$2a$10$abcdefghijklmnopqrstuv','ADMIN','CLIENT',1,7,1,0,NULL,'2025-12-23 19:26:55','2025-12-23 19:26:55'),(18,'client_user3','client_user3@test.com','Client','User3','$2a$10$abcdefghijklmnopqrstuv','ADMIN','CLIENT',1,7,1,0,NULL,'2025-12-23 19:26:55','2025-12-23 19:26:55'),(19,'client_audit1','client_audit1@test.com','Client','Audit1','$2a$10$abcdefghijklmnopqrstuv','ADMIN','CLIENT',1,7,1,0,NULL,'2025-12-23 19:26:55','2025-12-23 19:26:55');
/*!40000 ALTER TABLE `user_account` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2025-12-23 19:32:19
