# ShopNest – E-Commerce Backend Platform

A microservices-based e-commerce backend application built using **Java 17 and Spring Boot**, featuring secure authentication, product management, AI-powered search, payment processing, asynchronous notifications and distributed service communication.

## Overview

ShopNest is a backend platform designed to demonstrate real-world backend engineering concepts, including microservices architecture, REST API development, authentication and authorization, caching, event-driven communication, payment gateway integration and AI-powered capabilities.

The application is developed using Spring Boot and integrates multiple services to handle different business responsibilities independently.

## Architecture

The platform consists of the following services and components:

| Service / Component | Responsibility |
|---|---|
| UserAuthService | User registration, authentication, JWT generation and OAuth2 login |
| ProductCatalogService | Product and category management, product search and semantic search |
| PaymentService | Payment processing, webhook handling, reconciliation and refunds |
| NotificationService | Asynchronous user notifications and welcome emails |
| EurekaServer | Service registration and discovery |
| ApiGateway | Centralized request routing to registered services |
| Catalog MCP Server | Exposes product catalog functionality as AI-accessible tools |

### Architecture Highlights

- Microservices-based architecture with independently managed services.
- Netflix Eureka for service discovery.
- Spring Cloud API Gateway for centralized request routing.
- Apache Kafka for asynchronous event-driven communication.
- Redis for caching and duplicate-event prevention.

## Technology Stack

**Programming Language**
- Java 17

**Backend Frameworks**
- Spring Boot
- Spring Security
- Spring Data JPA
- Spring Cloud
- Hibernate

**Databases and Caching**
- MySQL
- Redis
- Flyway

**Messaging and Service Discovery**
- Apache Kafka
- Netflix Eureka
- Spring Cloud API Gateway

**Security**
- Spring Security
- JWT
- RSA-based token signing
- JWKS-based token validation
- Google OAuth2
- BCrypt password hashing
- Role-Based Access Control (RBAC)

**Payment Integrations**
- Razorpay
- Stripe

**AI Integrations**
- Google Gemini – Embeddings and semantic product search
- Groq – AI-generated product pitches
- Model Context Protocol (MCP) – Product catalog tools

**Testing and Code Quality**
- JUnit 5
- Mockito
- MockMvc
- JaCoCo

**DevOps and Deployment**
- Docker
- AWS Elastic Beanstalk
- Maven
- Git
- GitHub Actions

## Key Features

### 1. Product Catalog Management
- REST APIs for product and category management.
- Product pagination and optimized database fetching.
- Soft deletion and UUID v7 identifiers.
- MySQL FULLTEXT-based keyword search.
- External product data import.
- Category-based product operations.

### 2. Product Search and AI Integration
- Keyword-based product search.
- Semantic product search using Google Gemini embeddings.
- AI-generated product pitches using Groq.
- Circuit-breaker protection and fallback handling for external AI integrations.
- Standalone Java-based MCP server exposing product catalog operations as AI-accessible tools.

### 3. Authentication and Authorization
- Secure user registration and login.
- JWT-based authentication using RSA signing.
- JWKS-based token validation.
- Google OAuth2 login.
- BCrypt password hashing.
- Role-Based Access Control (RBAC).

### 4. Payment Processing
- Integrated Razorpay and Stripe payment gateways.
- Common payment gateway abstraction.
- Idempotency handling to prevent duplicate payment operations.
- Payment status synchronization and scheduled reconciliation.
- Secure webhook processing with signature verification.
- Duplicate webhook event detection and persistence.
- Partial and full refund processing with refund idempotency.

### 5. Asynchronous Notification Processing
- Apache Kafka-based user registration events.
- Dedicated NotificationService for welcome email processing.
- Redis-based duplicate-event prevention.
- Decoupled communication between user registration and notification processing.

### 6. Caching and Performance
- Redis-based product caching.
- Configurable cache expiration using TTL.
- Cache eviction mechanisms.
- Failure-tolerant caching to support application availability.

### 7. Automated Testing and Code Quality
- Unit and integration testing using JUnit and Mockito.
- Controller testing using MockMvc.
- Code coverage measurement using JaCoCo.
- GitHub Actions workflow for automated Maven verification of ProductCatalogService.

## Deployment and Containerization

- Deployed the Spring Boot application on AWS Elastic Beanstalk.
- Containerized the Eureka Server using a multi-stage Docker build.
- Used Maven and Eclipse Temurin Java 17 in the Docker build.
- Configured a non-root runtime user for improved container security.

## Running the Project

### Prerequisites

- Java 17
- Maven
- MySQL
- Redis
- Apache Kafka
- Docker (for running the containerized Eureka Server)

### Configuration

Before starting the services:

1. Configure database connection properties.
2. Configure Redis connection details.
3. Configure Kafka bootstrap server details.
4. Provide the required JWT signing and validation configuration.
5. Configure Razorpay and Stripe credentials and webhook settings.
6. Configure Google Gemini and Groq API credentials.
7. Configure Google OAuth2 credentials and email settings where applicable.

**Important:** Keep credentials and API keys in environment variables or local configuration files. Never commit secrets to GitHub.

### Starting the Application

1. Start the required infrastructure dependencies, including MySQL, Redis and Kafka.
2. Start EurekaServer.
3. Start UserAuthService and ProductCatalogService.
4. Start ApiGateway.
5. Start PaymentService and NotificationService with their required configurations.
6. Start the standalone Catalog MCP Server.

Refer to the individual service configurations for their respective ports, dependencies and startup settings.

## Learning Outcomes

This project demonstrates practical implementation of:

- Microservices architecture and service discovery.
- REST API design and development.
- Authentication, authorization and application security.
- Database design, ORM and query optimization.
- Caching and distributed messaging.
- Payment gateway integrations and webhook processing.
- AI integrations and semantic search.
- Automated testing and CI/CD.
- Cloud deployment and Docker containerization.

## Author

**Javid Fareed**

Java Backend Developer | Spring Boot | Microservices

GitHub: [github.com/javidfareed](https://github.com/javidfareed)

