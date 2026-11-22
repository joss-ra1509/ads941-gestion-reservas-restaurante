-- MySQL dump 10.13  Distrib 8.0.45, for Win64 (x86_64)
--
-- Host: 127.0.0.1    Database: restaurante
-- ------------------------------------------------------
-- Server version	8.0.45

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

--
-- Current Database: `restaurante`
--

/*!40000 DROP DATABASE IF EXISTS `restaurante`*/;

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `restaurante` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `restaurante`;

--
-- Table structure for table `bitacora`
--

DROP TABLE IF EXISTS `bitacora`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `bitacora` (
  `id_bitacora` int NOT NULL AUTO_INCREMENT,
  `id_usuario` int DEFAULT NULL,
  `accion` varchar(100) DEFAULT NULL,
  `tabla_afectada` varchar(40) DEFAULT NULL,
  `fecha_hora` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_bitacora`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `bitacora`
--

LOCK TABLES `bitacora` WRITE;
/*!40000 ALTER TABLE `bitacora` DISABLE KEYS */;
/*!40000 ALTER TABLE `bitacora` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `cliente`
--

DROP TABLE IF EXISTS `cliente`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cliente` (
  `id_persona` int NOT NULL,
  `fecha_registro` date NOT NULL,
  `restricciones_alimentarias` varchar(200) DEFAULT NULL,
  `preferencias` varchar(200) DEFAULT NULL,
  PRIMARY KEY (`id_persona`),
  CONSTRAINT `cliente_ibfk_1` FOREIGN KEY (`id_persona`) REFERENCES `persona` (`id_persona`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cliente`
--

LOCK TABLES `cliente` WRITE;
/*!40000 ALTER TABLE `cliente` DISABLE KEYS */;
INSERT INTO `cliente` VALUES (4,'2026-11-12','Sin gluten',NULL),(5,'2026-11-12','Sin gluten',NULL),(6,'2026-11-12','Sin gluten',NULL),(7,'2026-11-12','Sin gluten',NULL),(8,'2026-11-12','Sin gluten',NULL),(9,'2026-11-12','Alergia a mariscos',NULL),(10,'2026-11-12',NULL,NULL),(11,'2026-11-12','Alergia a mariscos',NULL),(12,'2026-11-12','Vegetariano',NULL),(13,'2026-11-12','Sin gluten',NULL),(14,'2026-11-12','Sin gluten',NULL),(15,'2026-11-12',NULL,NULL),(16,'2026-11-12','Sin gluten',NULL),(17,'2026-11-12',NULL,NULL),(18,'2026-11-12',NULL,NULL);
/*!40000 ALTER TABLE `cliente` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `detalle_reserva`
--

DROP TABLE IF EXISTS `detalle_reserva`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `detalle_reserva` (
  `id_reserva` int NOT NULL,
  `id_mesa` int NOT NULL,
  PRIMARY KEY (`id_reserva`,`id_mesa`),
  KEY `id_mesa` (`id_mesa`),
  CONSTRAINT `detalle_reserva_ibfk_1` FOREIGN KEY (`id_reserva`) REFERENCES `reserva` (`id_reserva`),
  CONSTRAINT `detalle_reserva_ibfk_2` FOREIGN KEY (`id_mesa`) REFERENCES `mesa` (`id_mesa`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `detalle_reserva`
--

LOCK TABLES `detalle_reserva` WRITE;
/*!40000 ALTER TABLE `detalle_reserva` DISABLE KEYS */;
INSERT INTO `detalle_reserva` VALUES (1,2),(6,2),(10,2),(12,2),(2,3),(5,3),(18,3),(14,4),(11,6),(15,6),(7,7),(3,8),(13,8),(20,10),(9,12),(19,12),(16,13),(4,14),(8,14),(17,14);
/*!40000 ALTER TABLE `detalle_reserva` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `lista_espera`
--

DROP TABLE IF EXISTS `lista_espera`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `lista_espera` (
  `id_espera` int NOT NULL AUTO_INCREMENT,
  `id_cliente` int NOT NULL,
  `fecha` date NOT NULL,
  `hora` time NOT NULL,
  `num_personas` int NOT NULL,
  `estado` enum('Activa','Atendida','Vencida') NOT NULL DEFAULT 'Activa',
  PRIMARY KEY (`id_espera`),
  KEY `id_cliente` (`id_cliente`),
  CONSTRAINT `lista_espera_ibfk_1` FOREIGN KEY (`id_cliente`) REFERENCES `cliente` (`id_persona`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `lista_espera`
--

LOCK TABLES `lista_espera` WRITE;
/*!40000 ALTER TABLE `lista_espera` DISABLE KEYS */;
INSERT INTO `lista_espera` VALUES (1,4,'2026-11-13','19:00:00',4,'Activa'),(2,5,'2026-11-14','19:00:00',4,'Activa'),(3,6,'2026-11-15','19:00:00',4,'Activa');
/*!40000 ALTER TABLE `lista_espera` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `mesa`
--

DROP TABLE IF EXISTS `mesa`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `mesa` (
  `id_mesa` int NOT NULL AUTO_INCREMENT,
  `numero` int NOT NULL,
  `capacidad` int NOT NULL,
  `id_zona` int NOT NULL,
  `estado` enum('Disponible','Reservada','Ocupada','Mantenimiento') DEFAULT 'Disponible',
  PRIMARY KEY (`id_mesa`),
  UNIQUE KEY `numero` (`numero`),
  KEY `id_zona` (`id_zona`),
  CONSTRAINT `mesa_ibfk_1` FOREIGN KEY (`id_zona`) REFERENCES `zona` (`id_zona`),
  CONSTRAINT `mesa_chk_1` CHECK ((`capacidad` > 0))
) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `mesa`
--

LOCK TABLES `mesa` WRITE;
/*!40000 ALTER TABLE `mesa` DISABLE KEYS */;
INSERT INTO `mesa` VALUES (1,1,2,1,'Disponible'),(2,2,2,1,'Disponible'),(3,3,2,1,'Disponible'),(4,4,4,1,'Disponible'),(5,5,4,1,'Disponible'),(6,6,4,2,'Disponible'),(7,7,4,2,'Disponible'),(8,8,4,2,'Disponible'),(9,9,6,2,'Disponible'),(10,10,6,2,'Disponible'),(11,11,6,2,'Disponible'),(12,12,8,2,'Disponible'),(13,13,8,3,'Disponible'),(14,14,10,3,'Disponible'),(15,15,12,3,'Mantenimiento');
/*!40000 ALTER TABLE `mesa` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `notificacion`
--

DROP TABLE IF EXISTS `notificacion`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `notificacion` (
  `id_notificacion` int NOT NULL AUTO_INCREMENT,
  `id_reserva` int NOT NULL,
  `tipo` enum('Comprobante','Recordatorio','Modificacion','Cancelacion') NOT NULL,
  `canal` enum('Correo','SMS','WhatsApp') NOT NULL DEFAULT 'Correo',
  `fecha_envio` datetime DEFAULT CURRENT_TIMESTAMP,
  `estado` enum('Pendiente','Enviada','Fallida') NOT NULL DEFAULT 'Enviada',
  PRIMARY KEY (`id_notificacion`),
  KEY `id_reserva` (`id_reserva`),
  CONSTRAINT `notificacion_ibfk_1` FOREIGN KEY (`id_reserva`) REFERENCES `reserva` (`id_reserva`)
) ENGINE=InnoDB AUTO_INCREMENT=22 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `notificacion`
--

LOCK TABLES `notificacion` WRITE;
/*!40000 ALTER TABLE `notificacion` DISABLE KEYS */;
INSERT INTO `notificacion` VALUES (1,1,'Comprobante','Correo','2026-11-12 19:46:30','Enviada'),(2,18,'Comprobante','Correo','2026-11-12 19:46:30','Enviada'),(3,13,'Comprobante','Correo','2026-11-12 19:46:30','Enviada'),(4,7,'Comprobante','Correo','2026-11-12 19:46:30','Enviada'),(5,8,'Comprobante','Correo','2026-11-12 19:46:30','Enviada'),(6,19,'Comprobante','Correo','2026-11-12 19:46:30','Enviada'),(7,16,'Comprobante','Correo','2026-11-12 19:46:30','Enviada'),(8,5,'Comprobante','Correo','2026-11-12 19:46:30','Enviada'),(9,11,'Comprobante','Correo','2026-11-12 19:46:30','Enviada'),(10,10,'Comprobante','Correo','2026-11-12 19:46:30','Enviada'),(11,12,'Comprobante','Correo','2026-11-12 19:46:30','Enviada'),(12,17,'Comprobante','Correo','2026-11-12 19:46:30','Enviada'),(13,14,'Comprobante','Correo','2026-11-12 19:46:30','Enviada'),(14,15,'Comprobante','Correo','2026-11-12 19:46:30','Enviada'),(15,20,'Comprobante','Correo','2026-11-12 19:46:30','Enviada'),(16,4,'Comprobante','Correo','2026-11-12 19:46:30','Enviada'),(17,6,'Comprobante','Correo','2026-11-12 19:46:30','Enviada'),(18,3,'Comprobante','Correo','2026-11-12 19:46:30','Enviada'),(19,2,'Comprobante','Correo','2026-11-12 19:46:30','Enviada'),(20,9,'Comprobante','Correo','2026-11-12 19:46:30','Enviada'),(21,17,'Recordatorio','Correo','2026-11-12 19:58:06','Enviada');
/*!40000 ALTER TABLE `notificacion` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `persona`
--

DROP TABLE IF EXISTS `persona`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `persona` (
  `id_persona` int NOT NULL AUTO_INCREMENT,
  `nombre` varchar(60) NOT NULL,
  `apellido` varchar(60) NOT NULL,
  `telefono` varchar(15) NOT NULL,
  `correo` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`id_persona`),
  UNIQUE KEY `correo` (`correo`)
) ENGINE=InnoDB AUTO_INCREMENT=19 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `persona`
--

LOCK TABLES `persona` WRITE;
/*!40000 ALTER TABLE `persona` DISABLE KEYS */;
INSERT INTO `persona` VALUES (1,'Ana','Admin','70000000','admin@rest.com'),(2,'Rosa','Recepción','70000001','recepcion@rest.com'),(3,'Mario','Mesero','70000002','mesero@rest.com'),(4,'Carlos','Méndez','72164236','cliente1@correo.com'),(5,'María','López','71829485','cliente2@correo.com'),(6,'José','Hernández','74989380','cliente3@correo.com'),(7,'Sofía','Ramírez','77887968','cliente4@correo.com'),(8,'Luis','Martínez','71798850','cliente5@correo.com'),(9,'Karla','Flores','74731200','cliente6@correo.com'),(10,'Diego','Castillo','74278708','cliente7@correo.com'),(11,'Paola','Guzmán','72174495','cliente8@correo.com'),(12,'Jorge','Alvarado','73712961','cliente9@correo.com'),(13,'Daniela','Pérez','73471307','cliente10@correo.com'),(14,'Miguel','Rivas','72857842','cliente11@correo.com'),(15,'Fernanda','Cruz','76258883','cliente12@correo.com'),(16,'Andrés','Molina','71798718','cliente13@correo.com'),(17,'Valeria','Ortiz','78705239','cliente14@correo.com'),(18,'Ricardo','Segura','73366576','cliente15@correo.com');
/*!40000 ALTER TABLE `persona` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `reserva`
--

DROP TABLE IF EXISTS `reserva`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `reserva` (
  `id_reserva` int NOT NULL AUTO_INCREMENT,
  `id_cliente` int NOT NULL,
  `id_usuario` int DEFAULT NULL,
  `fecha` date NOT NULL,
  `hora_inicio` time NOT NULL,
  `hora_fin` time NOT NULL,
  `num_personas` int NOT NULL,
  `estado` enum('Confirmada','Modificada','Cancelada','Cumplida','No-show') DEFAULT 'Confirmada',
  `nota_especial` varchar(250) DEFAULT NULL,
  `token` varchar(36) NOT NULL DEFAULT (uuid()),
  `asistencia` enum('Pendiente','Confirma','Cancela') NOT NULL DEFAULT 'Pendiente',
  `fecha_creacion` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_reserva`),
  KEY `id_cliente` (`id_cliente`),
  KEY `id_usuario` (`id_usuario`),
  CONSTRAINT `reserva_ibfk_1` FOREIGN KEY (`id_cliente`) REFERENCES `cliente` (`id_persona`),
  CONSTRAINT `reserva_ibfk_2` FOREIGN KEY (`id_usuario`) REFERENCES `usuario` (`id_persona`),
  CONSTRAINT `reserva_chk_1` CHECK ((`num_personas` > 0))
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `reserva`
--

LOCK TABLES `reserva` WRITE;
/*!40000 ALTER TABLE `reserva` DISABLE KEYS */;
INSERT INTO `reserva` VALUES (1,4,2,'2026-11-13','19:00:00','20:30:00',2,'Cancelada',NULL,'09d7154b-df04-11f1-8452-085bd6f6fe36','Pendiente','2026-11-12 19:46:26'),(2,18,2,'2026-11-15','13:30:00','15:00:00',2,'Confirmada',NULL,'0a01df6f-df04-11f1-8452-085bd6f6fe36','Pendiente','2026-11-12 19:46:26'),(3,17,2,'2026-11-10','20:30:00','22:00:00',2,'Cumplida',NULL,'0a2cb8e1-df04-11f1-8452-085bd6f6fe36','Pendiente','2026-11-12 19:46:26'),(4,16,2,'2026-11-14','12:00:00','13:30:00',7,'Confirmada',NULL,'0a496075-df04-11f1-8452-085bd6f6fe36','Pendiente','2026-11-12 19:46:27'),(5,8,2,'2026-11-15','12:00:00','13:30:00',2,'Confirmada',NULL,'0a75cd85-df04-11f1-8452-085bd6f6fe36','Pendiente','2026-11-12 19:46:27'),(6,16,2,'2026-11-16','13:30:00','15:00:00',1,'Confirmada',NULL,'0aa1d541-df04-11f1-8452-085bd6f6fe36','Pendiente','2026-11-12 19:46:27'),(7,6,2,'2026-11-17','20:30:00','22:00:00',3,'Confirmada',NULL,'0ac463af-df04-11f1-8452-085bd6f6fe36','Pendiente','2026-11-12 19:46:27'),(8,6,2,'2026-11-17','12:00:00','13:30:00',10,'Confirmada',NULL,'0ae4d60d-df04-11f1-8452-085bd6f6fe36','Pendiente','2026-11-12 19:46:28'),(9,18,2,'2026-11-14','12:00:00','13:30:00',1,'Confirmada',NULL,'0b06d155-df04-11f1-8452-085bd6f6fe36','Pendiente','2026-11-12 19:46:28'),(10,12,2,'2026-11-17','19:00:00','20:30:00',2,'Cancelada',NULL,'0b28a259-df04-11f1-8452-085bd6f6fe36','Pendiente','2026-11-12 19:46:28'),(11,11,2,'2026-11-12','13:30:00','15:00:00',2,'Confirmada',NULL,'0b419cef-df04-11f1-8452-085bd6f6fe36','Pendiente','2026-11-12 19:46:28'),(12,12,2,'2026-11-10','20:30:00','22:00:00',1,'Cumplida',NULL,'0b61a078-df04-11f1-8452-085bd6f6fe36','Pendiente','2026-11-12 19:46:28'),(13,5,2,'2026-11-12','19:00:00','20:30:00',1,'Confirmada',NULL,'0b791e3e-df04-11f1-8452-085bd6f6fe36','Pendiente','2026-11-12 19:46:29'),(14,14,2,'2026-11-12','13:30:00','15:00:00',1,'Confirmada',NULL,'0bb098dc-df04-11f1-8452-085bd6f6fe36','Pendiente','2026-11-12 19:46:29'),(15,14,2,'2026-11-15','20:30:00','22:00:00',4,'Confirmada',NULL,'0bdbf86e-df04-11f1-8452-085bd6f6fe36','Pendiente','2026-11-12 19:46:29'),(16,7,2,'2026-11-12','13:30:00','15:00:00',6,'Confirmada',NULL,'0c03528a-df04-11f1-8452-085bd6f6fe36','Pendiente','2026-11-12 19:46:29'),(17,12,2,'2026-11-12','20:30:00','22:00:00',5,'Confirmada',NULL,'0c24d6dc-df04-11f1-8452-085bd6f6fe36','Pendiente','2026-11-12 19:46:30'),(18,4,2,'2026-11-13','20:30:00','22:00:00',1,'Confirmada',NULL,'0c4302a5-df04-11f1-8452-085bd6f6fe36','Pendiente','2026-11-12 19:46:30'),(19,6,2,'2026-11-12','12:00:00','13:30:00',7,'Cancelada',NULL,'0c5e4c21-df04-11f1-8452-085bd6f6fe36','Pendiente','2026-11-12 19:46:30'),(20,15,2,'2026-11-17','13:30:00','15:00:00',2,'Confirmada',NULL,'0c7ca1d5-df04-11f1-8452-085bd6f6fe36','Pendiente','2026-11-12 19:46:30');
/*!40000 ALTER TABLE `reserva` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `rol`
--

DROP TABLE IF EXISTS `rol`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `rol` (
  `id_rol` int NOT NULL AUTO_INCREMENT,
  `nombre_rol` varchar(30) NOT NULL,
  PRIMARY KEY (`id_rol`),
  UNIQUE KEY `nombre_rol` (`nombre_rol`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `rol`
--

LOCK TABLES `rol` WRITE;
/*!40000 ALTER TABLE `rol` DISABLE KEYS */;
INSERT INTO `rol` VALUES (1,'Administrador'),(3,'Mesero'),(2,'Recepcionista');
/*!40000 ALTER TABLE `rol` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `usuario`
--

DROP TABLE IF EXISTS `usuario`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `usuario` (
  `id_persona` int NOT NULL,
  `id_rol` int NOT NULL,
  `clave_hash` varchar(255) NOT NULL,
  `estado` enum('Activo','Inactivo') DEFAULT 'Activo',
  PRIMARY KEY (`id_persona`),
  KEY `id_rol` (`id_rol`),
  CONSTRAINT `usuario_ibfk_1` FOREIGN KEY (`id_persona`) REFERENCES `persona` (`id_persona`),
  CONSTRAINT `usuario_ibfk_2` FOREIGN KEY (`id_rol`) REFERENCES `rol` (`id_rol`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `usuario`
--

LOCK TABLES `usuario` WRITE;
/*!40000 ALTER TABLE `usuario` DISABLE KEYS */;
INSERT INTO `usuario` VALUES (1,1,'$2a$10$lDK.S8YsV63CT8Ix1RBXc.8vu7VWtfPZY2EjLLml0FVPHhO9x8NoO','Activo'),(2,2,'$2a$10$lDK.S8YsV63CT8Ix1RBXc.8vu7VWtfPZY2EjLLml0FVPHhO9x8NoO','Activo'),(3,3,'$2a$10$lDK.S8YsV63CT8Ix1RBXc.8vu7VWtfPZY2EjLLml0FVPHhO9x8NoO','Activo');
/*!40000 ALTER TABLE `usuario` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `zona`
--

DROP TABLE IF EXISTS `zona`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `zona` (
  `id_zona` int NOT NULL AUTO_INCREMENT,
  `nombre_zona` varchar(40) NOT NULL,
  PRIMARY KEY (`id_zona`),
  UNIQUE KEY `nombre_zona` (`nombre_zona`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `zona`
--

LOCK TABLES `zona` WRITE;
/*!40000 ALTER TABLE `zona` DISABLE KEYS */;
INSERT INTO `zona` VALUES (2,'Interior'),(3,'Salón privado'),(1,'Terraza');
/*!40000 ALTER TABLE `zona` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping routines for database 'restaurante'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-11-12 20:09:22
