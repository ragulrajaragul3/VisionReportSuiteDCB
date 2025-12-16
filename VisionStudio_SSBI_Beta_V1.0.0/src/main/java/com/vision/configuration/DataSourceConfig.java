package com.vision.configuration;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.sql.DataSource;

import org.apache.commons.dbcp2.BasicDataSource;
import org.jasypt.encryption.StringEncryptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;

import com.vision.util.ValidationUtil;

@Configuration
public class DataSourceConfig {

	@Value("${spring.datasource.url}")
	private String url;

	@Value("${spring.datasource.username}")
	private String defaultUsername;

	@Value("${spring.datasource.password}")
	private String defaultPassword;

	private String username;
	private String password;
	
	@Value("${vision.vault.dbUsername}")
	private String visionVaultUserName;
	
	@Value("${vision.vault.dbPassword}")
	private String visionVaultPassword;
	
	@Value("${vision.vault.flag}")
	private String visionVaultFlag;

	@Value("${spring.datasource.driver-class-name}")
	private String driverClassName;
	
	@Value("${vision.vault.type}")
	private String vaultType;
	
	private int initialSize;
	private int maxTotal;
	private int maxIdle;
	private int minIdle;

	@Autowired
	@Qualifier("jasyptStringEncryptor")
	private StringEncryptor jasyptEncryptor;

	@Autowired
	private VaultClientConfig vaultClientConfig;
	
	@EventListener(ApplicationReadyEvent.class)
	public void populateFromVault() {
		System.out.println("-------------------DataSource-populateFromVault-------------------");
		Pattern pattern = Pattern.compile("ENC\\((.*?)\\)");
		if ("Y".equalsIgnoreCase(visionVaultFlag)) {
			String vaultUsername = vaultClientConfig.getVaultValue(visionVaultUserName);
			String vaultPassword = vaultClientConfig.getVaultValue(visionVaultPassword);
			this.username = ValidationUtil.isValid(vaultUsername) ? vaultUsername : defaultUsername;
			this.password = ValidationUtil.isValid(vaultPassword) ? vaultPassword : defaultPassword;
		} else {
			this.username = defaultUsername;
			this.password = defaultPassword;
		}
		Matcher matcher = pattern.matcher(this.password);
		if (matcher.find()) {
			this.password = jasyptEncryptor.decrypt(matcher.group(1));
		}
	}

	
	@Bean
	public DataSource dataSource() throws Exception {
//		vaultInit();
		BasicDataSource dataSource = new BasicDataSource();
		System.out.println("*************DataSource-Bean******************");
			populateFromVault();
		dataSource.setUrl(url);
		dataSource.setUsername(username);
		dataSource.setPassword(password);
		dataSource.setDriverClassName(driverClassName);
		// Additional configuration (optional)
		dataSource.setInitialSize(initialSize); // Initial connection pool size
		dataSource.setMaxTotal(maxTotal); // Maximum connections in the pool
		dataSource.setMaxIdle(maxIdle); // Maximum idle connections
		dataSource.setMinIdle(minIdle); // Minimum idle connections

		return dataSource;
	}

	@Value("${spring.datasource.dbcp2.initial-size}")
	public void setInitialSize(String initialSize) {
		this.initialSize = Integer.parseInt(initialSize);
	}

	@Value("${spring.datasource.dbcp2.max-total}")
	public void setMaxTotal(String maxTotal) {
		this.maxTotal = Integer.parseInt(maxTotal);
	}

	@Value("${spring.datasource.dbcp2.max-idle}")
	public void setMaxIdle(String maxIdle) {
		this.maxIdle = Integer.parseInt(maxIdle);
	}

	@Value("${spring.datasource.dbcp2.min-idle}")
	public void setMinIdle(String minIdle) {
		this.minIdle = Integer.parseInt(minIdle);
	}

}