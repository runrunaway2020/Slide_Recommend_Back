# PROJECT_GENERATOR_BACK  

## Overview  
PROJECT_GENERATOR_BACK is a backend service built with Spring Boot.  
It provides APIs for user management, background task execution, and debugging.  
The system is organized into controllers, task managers, and custom exceptions,  
making it suitable for document or slide generation scenarios.  

## Key Features  
- 👤 User APIs for registration, login, and profile access  
- 🔄 PWA-style task scheduling and execution  
- 🛠 Debug endpoints for development and testing  
- ⚠️ Unified exception handling for service stability  

## Getting Started  
Clone the repository, build with Maven, and run the packaged jar:  

```bash
git clone https://github.com/xxx/project-generator-back.git
cd project-generator-back
mvn clean package
java -jar target/project-generator-back-*.jar
