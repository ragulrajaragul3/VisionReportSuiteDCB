package com.vision.wb;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

import com.vision.util.ValidationUtil;

import javapasswordsdk.PSDKPassword;
import javapasswordsdk.PSDKPasswordRequest;
import javapasswordsdk.exceptions.PSDKException;

@Service
public class CyberArkConnectionService {

	private static final Logger logger = LoggerFactory.getLogger(CyberArkConnectionService.class);
	private Map<String, Object> cachedVaultData = new ConcurrentHashMap<>();
	@Value("${vision.vault.dbUsername}")
	private String visionVaultUserName;

	@Value("${vision.vault.dbPassword}")
	private String visionVaultPassword;

	@Value("${vision.vault.appId}")
	private String appId;
	@Value("${vision.vault.safeId}")
	private String safeId;
	@Value("${vision.vault.objectStr}")
	private String objectStr;
	@Value("${vision.vault.type}")
	private String vaultType;
	@Value("${vision.vault.flag}")
	private String visionVaultFlag;

	@Retryable(include = { NullPointerException.class, PSDKException.class,
			Exception.class }, maxAttemptsExpression = "${spring.retry.max-attempts}", backoff = @Backoff(delayExpression = "${spring.retry.backoff-delay}"))
	public void loadVaultData() throws Exception {
		
		if(vaultType.equalsIgnoreCase("CYBERARK") && "Y".equalsIgnoreCase(visionVaultFlag)) {
			try {
				logger.info("CyberArk Started ..");
				logger.debug("CyberArk appId [{}] safeId [{}] objectStr [{}]", appId, safeId, objectStr);
				PSDKPasswordRequest passRequest = new PSDKPasswordRequest();
				if (ValidationUtil.isValid(appId)) {
					passRequest.setAppID(appId);
				} else {
					throw new NullPointerException("AppID for cyberArk is empty.");
				}
				if (ValidationUtil.isValid(safeId))
					passRequest.setQuery(safeId);
				if (ValidationUtil.isValid(objectStr))
					passRequest.setObject(objectStr);
				PSDKPassword passResult = javapasswordsdk.PasswordSDK.getPassword(passRequest);
				logger.info("CyberArk Response Recevied..");
				Object userNameObj = passResult.getUserName();
				logger.info("Username Object Recevied..");
				String userName = String.valueOf(userNameObj);
				logger.info("Username Recevied..");
				char[] passswordChar = passResult.getSecureContent();
				logger.info("Encrypted Pasword Recevied..");
				String password = new String(passswordChar);
				logger.info("plain Pasword Recevied..");
				cachedVaultData.put(visionVaultUserName, userName);
				cachedVaultData.put(visionVaultPassword, password);
			} catch (PSDKException pe) {
				logger.error("PE:" + pe.getMessage());
				throw pe;
			} catch (Exception e) {
				logger.error("E:" + e.getMessage());
				throw e;
			}
		}
		
	}

	public String getVaultValue(String key) {
		return cachedVaultData.getOrDefault(key, "").toString();
	}

}
