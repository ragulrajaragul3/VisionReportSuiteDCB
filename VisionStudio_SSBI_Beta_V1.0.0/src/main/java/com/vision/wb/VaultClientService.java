package com.vision.wb;

import java.net.URLEncoder;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class VaultClientService {
	
    private final RestTemplate restTemplate;
    private Map<String, Object> cachedVaultData = new ConcurrentHashMap<>();
    
    @Value("${vision.vaultUrl}")
    private String vaultUrl;
    
    @Value("${vision.preSharedKey}")
    private String visionPSK;
    
    @Value("${vision.reqIdentifier}")
    private String reqIdentifier;
    
    @Value("${vision.vault.type}")
	private String vaultType;

    
	@Value("${vision.vault.flag}")
	private String visionVaultFlag;
    public VaultClientService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }
    
	@Retryable(include = Exception.class, maxAttemptsExpression = "${spring.retry.max-attempts}", backoff = @Backoff(delayExpression = "${spring.retry.backoff-delay}"))
	public void loadVaultData() throws Exception {
		if(vaultType.equalsIgnoreCase("HashicropCentral") && "Y".equalsIgnoreCase(visionVaultFlag)) {
			try {
				HttpHeaders headers = new HttpHeaders();
				headers.set("X-PSK", visionPSK); // Ensure VaultService validates this
				HttpEntity<String> entity = new HttpEntity<>(headers);
				// ResponseEntity<Map> response = restTemplate.exchange(vaultUrl,
				// HttpMethod.GET, entity, Map.class);
				String urlWithParam = vaultUrl + "?reqIdentifier=" + URLEncoder.encode(reqIdentifier, "UTF-8");
				ResponseEntity<Map> response = restTemplate.exchange(urlWithParam, HttpMethod.GET, entity, Map.class);
				if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
					cachedVaultData = response.getBody();
					System.out.println("Fetched Vault Data: " + cachedVaultData);
				} else {
					throw new Exception();
				}
			} catch (Exception e) {
				throw e;
			}
		}
	}

    public String getVaultValue(String key) {
        return cachedVaultData.getOrDefault(key, "").toString();
    }
    
}
