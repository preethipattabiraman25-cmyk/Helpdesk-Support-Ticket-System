-- MySQL dump 10.13  Distrib 8.0.46, for Win64 (x86_64)
--
-- Host: localhost    Database: helpdesk_db
-- ------------------------------------------------------
-- Server version	8.0.46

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
-- Table structure for table `sla_policies`
--

DROP TABLE IF EXISTS `sla_policies`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sla_policies` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `is_active` bit(1) DEFAULT NULL,
  `priority` varchar(255) NOT NULL,
  `resolution_time` int DEFAULT NULL,
  `response_time` int DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sla_policies`
--

LOCK TABLES `sla_policies` WRITE;
/*!40000 ALTER TABLE `sla_policies` DISABLE KEYS */;
INSERT INTO `sla_policies` VALUES (1,_binary '','HIGH',8,1);
/*!40000 ALTER TABLE `sla_policies` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ticket_activities`
--

DROP TABLE IF EXISTS `ticket_activities`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ticket_activities` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `activity_type` varchar(255) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `description` varchar(1000) DEFAULT NULL,
  `performed_by` bigint DEFAULT NULL,
  `ticket_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK9mvugp2rfe8xnvb7bff02ea8w` (`performed_by`),
  KEY `FKdhij2mdyeye32j67hwfe6wytu` (`ticket_id`),
  CONSTRAINT `FK9mvugp2rfe8xnvb7bff02ea8w` FOREIGN KEY (`performed_by`) REFERENCES `users` (`id`),
  CONSTRAINT `FKdhij2mdyeye32j67hwfe6wytu` FOREIGN KEY (`ticket_id`) REFERENCES `tickets` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ticket_activities`
--

LOCK TABLES `ticket_activities` WRITE;
/*!40000 ALTER TABLE `ticket_activities` DISABLE KEYS */;
INSERT INTO `ticket_activities` VALUES (1,'STATUS_CHANGED','2026-12-17 08:51:51.709618','Ticket status changed from ESCALATED to RESOLVED',4,1),(2,'RESOLVED','2026-12-17 08:51:51.772581','Ticket resolved successfully',4,1),(3,'CREATED','2026-12-17 16:20:59.890203','Ticket created: Login Issue',1,2),(4,'ASSIGNED','2026-12-17 16:22:39.542662','Ticket assigned to agent: Helpdesk Agent',3,2),(5,'STATUS_CHANGED','2026-12-17 16:23:29.676843','Ticket status changed from NEW to IN_PROGRESS',3,2),(6,'ASSIGNED','2026-12-17 16:51:39.953832','Ticket assigned to agent: Helpdesk Agent',3,2),(7,'CREATED','2026-12-17 16:57:28.766710','Ticket created: access denied of account',1,3),(8,'AUTO_ESCALATED','2026-12-17 17:22:01.278403','Automatically escalated to Helpdesk Agent 2. Reason: SLA response deadline exceeded',NULL,2);
/*!40000 ALTER TABLE `ticket_activities` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ticket_attachments`
--

DROP TABLE IF EXISTS `ticket_attachments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ticket_attachments` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `file_name` varchar(255) DEFAULT NULL,
  `file_path` varchar(255) DEFAULT NULL,
  `uploaded_at` datetime(6) DEFAULT NULL,
  `ticket_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FKddsdoqdixn4l34ssq1ndvk4wb` (`ticket_id`),
  CONSTRAINT `FKddsdoqdixn4l34ssq1ndvk4wb` FOREIGN KEY (`ticket_id`) REFERENCES `tickets` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ticket_attachments`
--

LOCK TABLES `ticket_attachments` WRITE;
/*!40000 ALTER TABLE `ticket_attachments` DISABLE KEYS */;
/*!40000 ALTER TABLE `ticket_attachments` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ticket_comments`
--

DROP TABLE IF EXISTS `ticket_comments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ticket_comments` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `comment` text NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `ticket_id` bigint NOT NULL,
  `user_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKdoce3fj1osdn71h25dhfs160v` (`ticket_id`),
  KEY `FKqstmdduoeqr1bm2lj8r5tmhl2` (`user_id`),
  CONSTRAINT `FKdoce3fj1osdn71h25dhfs160v` FOREIGN KEY (`ticket_id`) REFERENCES `tickets` (`id`),
  CONSTRAINT `FKqstmdduoeqr1bm2lj8r5tmhl2` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ticket_comments`
--

LOCK TABLES `ticket_comments` WRITE;
/*!40000 ALTER TABLE `ticket_comments` DISABLE KEYS */;
INSERT INTO `ticket_comments` VALUES (1,'I need help with the issue','2026-12-16 06:23:31.785359',1,1),(2,'pls solve this problem sir','2026-12-17 16:24:41.324710',2,1),(3,'urgent','2026-12-17 16:58:02.289204',3,1);
/*!40000 ALTER TABLE `ticket_comments` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ticket_escalations`
--

DROP TABLE IF EXISTS `ticket_escalations`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ticket_escalations` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `escalated_at` datetime(6) DEFAULT NULL,
  `reason` text NOT NULL,
  `escalated_from` bigint DEFAULT NULL,
  `escalated_to` bigint DEFAULT NULL,
  `ticket_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKfvpxhqn3c69mvhs7192eu3qv1` (`escalated_from`),
  KEY `FKnkb9o8due8h8aok9p4rmdax5l` (`escalated_to`),
  KEY `FK2ttpwtllbsufdd5o3yj1dcx79` (`ticket_id`),
  CONSTRAINT `FK2ttpwtllbsufdd5o3yj1dcx79` FOREIGN KEY (`ticket_id`) REFERENCES `tickets` (`id`),
  CONSTRAINT `FKfvpxhqn3c69mvhs7192eu3qv1` FOREIGN KEY (`escalated_from`) REFERENCES `users` (`id`),
  CONSTRAINT `FKnkb9o8due8h8aok9p4rmdax5l` FOREIGN KEY (`escalated_to`) REFERENCES `users` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ticket_escalations`
--

LOCK TABLES `ticket_escalations` WRITE;
/*!40000 ALTER TABLE `ticket_escalations` DISABLE KEYS */;
INSERT INTO `ticket_escalations` VALUES (1,'2026-12-16 09:01:17.500990','Urgent issue',3,4,1),(2,'2026-12-17 17:22:01.274403','SLA response deadline exceeded',3,4,2);
/*!40000 ALTER TABLE `ticket_escalations` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ticket_metrics`
--

DROP TABLE IF EXISTS `ticket_metrics`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ticket_metrics` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `first_response_time` datetime(6) DEFAULT NULL,
  `resolution_time` datetime(6) DEFAULT NULL,
  `satisfaction_score` int DEFAULT NULL,
  `ticket_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKtdvco4ehccgjqux1r92ip4xnw` (`ticket_id`),
  CONSTRAINT `FK181wdcf3fmbhy3lyr6b1cv4ia` FOREIGN KEY (`ticket_id`) REFERENCES `tickets` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ticket_metrics`
--

LOCK TABLES `ticket_metrics` WRITE;
/*!40000 ALTER TABLE `ticket_metrics` DISABLE KEYS */;
INSERT INTO `ticket_metrics` VALUES (1,NULL,'2026-12-17 08:51:51.757367',NULL,1);
/*!40000 ALTER TABLE `ticket_metrics` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tickets`
--

DROP TABLE IF EXISTS `tickets`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tickets` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `category` varchar(255) DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `description` text,
  `priority` varchar(255) DEFAULT NULL,
  `status` varchar(255) DEFAULT NULL,
  `title` varchar(255) NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `assigned_to` bigint DEFAULT NULL,
  `created_by` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FKmwsov8q6vll6krbx1co2ifp6t` (`assigned_to`),
  KEY `FKsytxppnwol0ckyehli7bqqbcr` (`created_by`),
  CONSTRAINT `FKmwsov8q6vll6krbx1co2ifp6t` FOREIGN KEY (`assigned_to`) REFERENCES `users` (`id`),
  CONSTRAINT `FKsytxppnwol0ckyehli7bqqbcr` FOREIGN KEY (`created_by`) REFERENCES `users` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tickets`
--

LOCK TABLES `tickets` WRITE;
/*!40000 ALTER TABLE `tickets` DISABLE KEYS */;
INSERT INTO `tickets` VALUES (1,'Account','2026-12-15 13:42:44.568792','I cant able to log into my account please help me','HIGH','RESOLVED','Unable to access account','2026-12-17 08:51:51.642045',4,1),(2,'Technical','2026-12-17 16:20:59.843677','Unable to log into my account\r\n','HIGH','ESCALATED','Login Issue','2026-12-17 17:22:01.279403',4,1),(3,'Account','2026-12-17 16:57:28.757496','i cant able to access my account','URGENT','NEW','access denied of account','2026-12-17 16:57:28.757496',NULL,1);
/*!40000 ALTER TABLE `tickets` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) DEFAULT NULL,
  `department` varchar(255) DEFAULT NULL,
  `email` varchar(255) NOT NULL,
  `name` varchar(255) NOT NULL,
  `password` varchar(255) NOT NULL,
  `role` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK6dotkott2kjsp8vw4d0m25fb7` (`email`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (1,'2026-12-15 13:07:39.762754','CSE','testcustomer@example.com','Test Customer','$2a$10$KFUpLBr46IT/G7.cDMoVxOhEfDYNUJuQG/C/Vc9OLPqe1wVkIkxcC','CUSTOMER'),(2,'2026-12-16 07:45:40.543017','Administration','admin123@gmail.com','System Admin','$2a$10$a0NtfDZOjmPbo.Dzd0/tpOnPrRiNzc6M0UG7hXb/YZC3NDXQb3j5G','ADMIN'),(3,'2026-12-16 07:56:14.767059','Technical Support','agent@example.com','Helpdesk Agent','$2a$10$Ov7sZGSs5JK6BhoWXlgyluEmOU7yxPEuyebnAXLehH6m/sLLBnq7e','AGENT'),(4,'2026-12-16 08:03:56.349629','Technical Support','helpdeskagent@gmail.com','Helpdesk Agent 2','$2a$10$weIWSEqxeDKtYF0rg8bF2e0Pk3B3yRohav4J.Ma.XomnDlAaD3IJm','AGENT');
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping routines for database 'helpdesk_db'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-17 17:34:20
