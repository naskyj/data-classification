# Data Classification & Security System

A comprehensive Spring Boot application that provides automated file classification, content scanning, and encryption capabilities for data security and compliance management.

## 🚀 Features

### Core Functionality
- **Automated File Classification**: Uses Drools rules engine to classify files based on content, size, usage patterns, and confidentiality levels
- **Content Scanning**: Integrates with Nightfall API to detect sensitive data (PII, credit cards, SSNs, API keys, etc.)
- **File Monitoring**: Real-time directory watching with file system event detection
- **Encryption/Decryption**: Multiple encryption algorithms (AES, RSA, XOR) with performance metrics tracking
- **Usage Analytics**: Tracks file access patterns and generates performance charts

### Security Features
- **Multi-level Classification**: Public, Confidential, Top Secret classifications
- **Content-based Detection**: Identifies sensitive information using AI-powered scanning
- **Encryption at Rest**: Automatic encryption based on classification level
- **Performance Monitoring**: Tracks encryption/decryption metrics and system resource usage

## 🏗️ Architecture

### Technology Stack
- **Backend**: Spring Boot 3.1.4, Java 17
- **Database**: MySQL with JPA/Hibernate
- **Rules Engine**: Drools 7.49.0
- **Content Scanning**: Nightfall API
- **File Monitoring**: Directory Watcher
- **Charts**: JFreeChart
- **Build Tool**: Maven

### Key Components

```
src/main/java/com/nasky/dataclassification/
├── config/                 # Configuration classes
│   ├── AppConfig.java      # Application startup and key management
│   └── DroolsConfig.java   # Rules engine configuration
├── entity/                 # Data models
│   ├── FileUsage.java      # File usage tracking entity
│   ├── FileRules.java      # Classification rules model
│   └── NightfallResponse.java # API response model
├── service/                # Business logic
│   ├── FileClassificationService.java  # Drools-based classification
│   ├── FileMonitoringService.java      # Directory watching
│   ├── FileUsageService.java           # Usage tracking
│   ├── FileService.java                # File operations
│   └── NightfallService.java           # Content scanning
├── util/                   # Utilities
│   ├── CryptoUtil.java     # Encryption/decryption utilities
│   ├── FileUtils.java      # File operations
│   ├── ConfidentialityLevel.java # Classification levels
│   └── NightfallUtils.java # Content scanning utilities
└── metric/                 # Performance monitoring
    ├── MetricService.java  # Chart generation
    └── SystemMonitor.java  # System metrics
```

## 🔧 Setup & Installation

### Prerequisites
- Java 17+
- Maven 3.6+
- MySQL 8.0+
- Nightfall API key

### Configuration

1. **Security Setup (CRITICAL)**
   ```bash
   # Run the security setup script
   ./setup-security.sh
   
   # Edit the generated .env file with your actual values
   nano .env
   ```

2. **Database Setup**
   ```sql
   CREATE DATABASE data_classification;
   CREATE USER 'dataclass_user'@'localhost' IDENTIFIED BY 'your_secure_password';
   GRANT SELECT, INSERT, UPDATE, DELETE ON data_classification.* TO 'dataclass_user'@'localhost';
   FLUSH PRIVILEGES;
   ```

3. **Environment Variables**
   ```bash
   # Copy the example file
   cp env.example .env
   
   # Edit with your actual values
   DB_PASSWORD=your_secure_password
   NIGHTFALL_API_KEY=your_api_key
   WATCH_DIRECTORY_PATH=/path/to/monitor
   ```

4. **Nightfall API**
   - Sign up at [Nightfall](https://nightfall.ai)
   - Configure API key in .env file

### Running the Application

```bash
# Clone the repository
git clone <repository-url>
cd dataclassification

# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

## 📊 Classification Rules

The system uses Drools rules engine with the following classification logic:

### Confidentiality Levels
- **Top Secret**: Contains credit cards, SSNs, API keys, cryptographic keys
- **Confidential**: Contains phone numbers, names, IP addresses, MAC addresses
- **Public**: No sensitive data detected

### File Type Classification
- **Text Files**: Scanned for sensitive content
- **Image Files**: Classified as Public by default
- **Video Files**: Supported for future expansion

### Usage-based Classification
- **High Usage**: 100+ accesses
- **Medium Usage**: 50-99 accesses
- **Low Usage**: <50 accesses

### Size-based Classification
- **Large**: >1MB
- **Medium**: 500KB-1MB
- **Small**: <500KB

## 🔐 Security & Encryption

### Security Features
- **Environment-based Configuration**: All sensitive data stored in environment variables
- **Secure Key Management**: Encryption keys stored securely with proper permissions
- **Input Validation**: Comprehensive validation of all inputs
- **Audit Logging**: Security events and file access logging
- **Access Control**: File system permissions and user isolation

### Supported Encryption Algorithms
1. **AES Encryption**: Symmetric encryption for general files
2. **RSA Encryption**: Asymmetric encryption for high-security files
3. **RSA+AES Hybrid**: Combines both for optimal security and performance
4. **XOR Encryption**: Simple encryption for images

### Performance Tracking
- Encryption/decryption time
- CPU usage during operations
- Memory consumption
- System resource monitoring

### Security Best Practices
- Never commit sensitive data to version control
- Use strong, unique passwords
- Rotate API keys regularly
- Run with minimal privileges
- Monitor logs for suspicious activity

## 📈 Monitoring & Analytics

### Metrics Collected
- File access patterns
- Encryption performance
- System resource usage
- Classification accuracy

### Generated Reports
- Encryption time charts
- System metrics over time
- File usage statistics
- Performance comparisons

## 🛠️ API Integration

### Nightfall Content Scanning
Detects the following sensitive data types:
- Credit card numbers
- US Social Security numbers
- Phone numbers
- Person names
- IP addresses
- MAC addresses
- API keys
- Cryptographic keys

## 🔄 File Monitoring

### Real-time Monitoring
- Directory watching for file creation/modification
- Automatic classification on file events
- Usage tracking and analytics
- Encryption based on classification

### Event Types
- **CREATE**: New file detection and classification
- **MODIFY**: File access monitoring
- **DELETE**: File removal tracking

## 📁 Project Structure

```
dataclassification/
├── src/main/java/          # Source code
├── src/main/resources/     # Configuration and rules
│   ├── application.properties
│   ├── fileClassificationRules.drl
│   └── keys/              # Encryption keys
├── src/test/java/         # Test code
├── target/                # Compiled classes
├── pom.xml               # Maven configuration
└── README.md             # This file
```

## 🚀 Future Enhancements

### Planned Features
- Web-based dashboard for file management
- REST API for external integrations
- Machine learning-based classification
- Cloud storage integration
- Advanced reporting and analytics
- Multi-tenant support
- Audit logging and compliance reporting

### Technical Improvements
- Microservices architecture
- Container deployment (Docker/Kubernetes)
- Message queue integration
- Caching layer implementation
- Performance optimization
- Enhanced security features

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 👨‍💻 Author

**Nasky** - *Data Classification & Security System*

## 🔒 Security

**IMPORTANT**: This application handles sensitive data and requires proper security configuration.

- See [SECURITY.md](SECURITY.md) for detailed security setup and best practices
- Run `./setup-security.sh` to configure secure environment
- Never commit sensitive data to version control
- Use environment variables for all configuration

## 📞 Contact

For questions or support, please contact [your-email@domain.com]

---

*This system demonstrates advanced Java development skills, including Spring Boot, security implementations, API integrations, and enterprise-level architecture patterns.*
