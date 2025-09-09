# Security Configuration Guide

## 🔐 Critical Security Measures

### 1. Environment Variables Setup

**NEVER commit sensitive data to version control!**

#### For Development:
```bash
# Create a .env file (not tracked by git)
cp env.example .env

# Edit .env with your actual values
nano .env
```

#### For Production:
```bash
# Set environment variables in your deployment system
export DB_PASSWORD="your_secure_password"
export NIGHTFALL_API_KEY="your_api_key"
export WATCH_DIRECTORY_PATH="/secure/monitor/path"
```

### 2. Database Security

#### Create a dedicated database user:
```sql
-- Create a dedicated user (not root)
CREATE USER 'dataclass_user'@'localhost' IDENTIFIED BY 'strong_password_here';
GRANT SELECT, INSERT, UPDATE, DELETE ON data_classification.* TO 'dataclass_user'@'localhost';
FLUSH PRIVILEGES;
```

#### Use connection pooling and SSL:
```properties
# Add to application.properties for production
spring.datasource.hikari.maximum-pool-size=10
spring.datasource.hikari.minimum-idle=5
spring.datasource.hikari.connection-timeout=20000
spring.datasource.hikari.idle-timeout=300000
spring.datasource.hikari.max-lifetime=1200000
```

### 3. API Key Management

#### Nightfall API Key:
- Store in environment variables only
- Rotate keys regularly
- Use least privilege principle
- Monitor API usage

### 4. File System Security

#### Secure the monitoring directory:
```bash
# Set proper permissions
chmod 700 /path/to/monitor/directory
chown app_user:app_group /path/to/monitor/directory

# Ensure only the application can access
```

#### Key file security:
```bash
# Secure the keys directory
chmod 600 src/main/resources/keys/*
chown app_user:app_group src/main/resources/keys/*
```

### 5. Application Security

#### Enable HTTPS in production:
```properties
# Add to application-prod.properties
server.ssl.key-store=classpath:keystore.p12
server.ssl.key-store-password=${SSL_KEYSTORE_PASSWORD}
server.ssl.key-store-type=PKCS12
server.ssl.key-alias=tomcat
server.port=8443
```

#### Add security headers:
```java
@Configuration
public class SecurityConfig {
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
            .headers(headers -> headers
                .frameOptions().deny()
                .contentTypeOptions().and()
                .httpStrictTransportSecurity(hstsConfig -> hstsConfig
                    .maxAgeInSeconds(31536000)
                    .includeSubdomains(true)
                )
            )
            .build();
    }
}
```

### 6. Logging Security

#### Never log sensitive data:
```java
// ❌ BAD - Never do this
logger.info("Processing file with password: " + password);

// ✅ GOOD - Use this approach
logger.info("Processing file for user: {}", userId);
```

#### Secure log files:
```bash
# Set proper log file permissions
chmod 640 /path/to/logs/*.log
chown app_user:app_group /path/to/logs/*.log
```

### 7. Runtime Security

#### Run with minimal privileges:
```bash
# Create a dedicated user
sudo useradd -r -s /bin/false dataclass
sudo chown -R dataclass:dataclass /path/to/app
sudo -u dataclass java -jar app.jar
```

#### Use process isolation:
```bash
# Run in a container or chroot environment
docker run --user 1000:1000 -e DB_PASSWORD=$DB_PASSWORD your-app
```

## 🚨 Security Checklist

- [ ] All sensitive data moved to environment variables
- [ ] Database credentials secured
- [ ] API keys stored securely
- [ ] File permissions set correctly
- [ ] HTTPS enabled for production
- [ ] Security headers configured
- [ ] Logging sanitized
- [ ] Application runs with minimal privileges
- [ ] Regular security updates applied
- [ ] Monitoring and alerting configured

## 🔍 Security Monitoring

### Add security event logging:
```java
@Component
public class SecurityEventLogger {
    
    private static final Logger securityLogger = LoggerFactory.getLogger("SECURITY");
    
    public void logFileAccess(String fileName, String userId) {
        securityLogger.info("File access: {} by user: {}", fileName, userId);
    }
    
    public void logClassificationChange(String fileName, String oldLevel, String newLevel) {
        securityLogger.warn("Classification changed: {} from {} to {}", fileName, oldLevel, newLevel);
    }
}
```

### Monitor for suspicious activity:
- Unusual file access patterns
- Multiple failed classification attempts
- High encryption/decryption activity
- Unauthorized directory access

## 📞 Incident Response

If you suspect a security breach:

1. **Immediate Actions:**
   - Rotate all API keys and passwords
   - Review access logs
   - Check for unauthorized file modifications

2. **Investigation:**
   - Analyze security logs
   - Check system integrity
   - Review recent changes

3. **Recovery:**
   - Restore from clean backups
   - Update security measures
   - Notify stakeholders

## 🔄 Regular Security Tasks

- **Weekly:** Review access logs
- **Monthly:** Rotate API keys
- **Quarterly:** Security audit
- **Annually:** Penetration testing

Remember: Security is an ongoing process, not a one-time setup!
