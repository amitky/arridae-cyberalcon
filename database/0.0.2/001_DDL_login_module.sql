-- MySQL dump 10.13  Distrib 8.0.33, for Win64 (x86_64)
--
-- Host: localhost    Database: cyberalcon
-- ------------------------------------------------------
-- Server version	8.0.33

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
-- Table structure for table `user_account`
--

DROP TABLE IF EXISTS `user_account`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_account` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `username` varchar(255) NOT NULL,
  `email` varchar(255) DEFAULT NULL,
  `password_hash` varchar(255) NOT NULL,
  `roles` varchar(255) DEFAULT 'ADMIN',
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `is_locked` tinyint(1) NOT NULL DEFAULT '0',
  `last_login_at` datetime DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`),
  UNIQUE KEY `email` (`email`),
  KEY `idx_user_account_username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user_account`
--

LOCK TABLES `user_account` WRITE;
/*!40000 ALTER TABLE `user_account` DISABLE KEYS */;
INSERT INTO `user_account` VALUES (1,'kanha02','kanha@cyberalcon.com','$2a$10$pxXz12qD0akHI5HaXAsG9uQFAQAUcObjsvK2.2L9EbcvZxlJJlOqC','ADMIN',1,0,NULL,'2025-12-09 08:12:26','2025-12-09 08:15:10'),(2,'amit18','amit@cyberalcon.com','$2a$10$iMhisihVNpiC1ZlJh8UjfufVhW1DM4alV8.3llPbrTP5u3rD2KWMK','ADMIN',1,0,NULL,'2025-12-09 08:12:26','2025-12-09 08:15:55'),(3,'reshma85','reshma@cyberalcon.com','$2a$10$vH7EnoNfTTQniGMicRg1CuTQcqjjrga4Kt.vLm9hOrLsifZ4gMT86','USER',1,0,NULL,'2025-12-09 08:12:26','2025-12-09 08:17:05'),(4,'deepak2022','deepak@cyberalcon.com','$2a$10$TLk0yjp6/GmXIe0SrutyHeWw3BtIJc.Gm/fSzv0z06XMz4MTBj69u','USER',1,0,NULL,'2025-12-09 08:22:35','2025-12-09 08:30:41'),(5,'sanika52','sanika@cyberalcon.com','$2a$10$jGqM3VfnVArpaOFTOaGnPOVtNTauS70ozOoFdPSh046wZZq3TVGkS','ADMIN',1,0,NULL,'2025-12-09 08:22:35','2025-12-09 08:24:59'),(6,'raj208','raj@cyberalcon.com','$2a$10$JgdNmta1.KZMlOnfVI5c9.WEO5Vl04AWOZmU8J5H2BHzTgw5QHqcO','USER',1,0,NULL,'2025-12-09 08:22:35','2025-12-09 08:25:54');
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

-- Dump completed on 2025-12-09  8:46:56
