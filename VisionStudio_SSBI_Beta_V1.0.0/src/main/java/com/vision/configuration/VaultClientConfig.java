package com.vision.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import com.vision.wb.CyberArkConnectionService;
import com.vision.wb.VaultClientService;

@Configuration
public class VaultClientConfig {

	private VaultClientService vaultClientService;
	private CyberArkConnectionService cyberArkConnectionService;

	@Value("${vision.vault.type}")
	private String vaultType;

	public VaultClientConfig(VaultClientService vaultClientService, CyberArkConnectionService cyberArkConnectionService)
			throws Exception {
		
		this.vaultClientService = vaultClientService;
		this.cyberArkConnectionService = cyberArkConnectionService;
		vaultClientService.loadVaultData();
		cyberArkConnectionService.loadVaultData();
	}

	public String getVaultValue(String key) {
		// return vaultClientService.getVaultValue(key);
		String Value = "";
		if (vaultType.equalsIgnoreCase("HashicropCentral")) {
			Value = vaultClientService.getVaultValue(key);
		} else if (vaultType.equalsIgnoreCase("Cyberark")) {
			Value = cyberArkConnectionService.getVaultValue(key);
		}
		return Value;
	}

}
