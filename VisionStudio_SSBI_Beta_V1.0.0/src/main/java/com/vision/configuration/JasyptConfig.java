package com.vision.configuration;

import org.jasypt.encryption.StringEncryptor;
import org.jasypt.encryption.pbe.PooledPBEStringEncryptor;
import org.jasypt.encryption.pbe.config.SimpleStringPBEConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.context.event.EventListener;
import org.springframework.util.StringUtils;

@Configuration
@DependsOn("vaultClientService")
public class JasyptConfig {

	@Value("${encryptor.password}")
	private String defaultSecreatKey;

	private String secreatKey;
	
	@Value("${vision.vault.encryptor.key}")
	private String vaultSecreatKey;

	@Value("${vision.vault.flag}")
	private String visionVaultFlag;

	@Autowired
	private VaultClientConfig vaultClientConfig;

	@Bean("jasyptStringEncryptor")
	public StringEncryptor stringEncryptor() {
		populateFromVault();
		PooledPBEStringEncryptor encryptor = new PooledPBEStringEncryptor();
		SimpleStringPBEConfig config = new SimpleStringPBEConfig();
		config.setPassword(secreatKey);
		config.setAlgorithm("PBEWithSHA1AndDESede");
		config.setKeyObtentionIterations(1000);
		config.setPoolSize(1);
		config.setProviderName("SunJCE");
		config.setSaltGeneratorClassName("org.jasypt.salt.RandomSaltGenerator");
		config.setIvGeneratorClassName("org.jasypt.iv.NoIvGenerator");
		config.setStringOutputType("base64");
		encryptor.setConfig(config);
		return encryptor;
	}

	@EventListener(ApplicationReadyEvent.class)
	public void populateFromVault() {
		if ("Y".equalsIgnoreCase(visionVaultFlag)) {
			String vaultKey = vaultClientConfig.getVaultValue(vaultSecreatKey);
			this.secreatKey = (StringUtils.hasText(vaultKey)) ? vaultKey : defaultSecreatKey;
		} else {
			this.secreatKey = defaultSecreatKey;
		}
	}

}
