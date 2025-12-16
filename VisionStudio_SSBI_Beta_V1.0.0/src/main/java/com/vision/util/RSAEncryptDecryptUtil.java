package com.vision.util;

import java.net.URLDecoder;
import java.security.Key;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

import javax.crypto.Cipher;

public class RSAEncryptDecryptUtil {
	
	public static void main(String[] args) throws Exception {
        
		generatePublicAndPrivateKeyString();
    	
    	//String message = "Sunoida Vignesh !@#$^&%*";
    	
    	String message ="Hello World";
    	String publicKeyString = "MIIEvgIBADANBgkqhkiG9w0BAQEFAASCBKgwggSkAgEAAoIBAQCoCPNFwTFE2k3pk25gyvbICx84u564/+gcileQv/XLU6GgJ9PgBkD/ZGczuNSbKT055+o4d4bc2fyCiSJRCVvq5rvpoJ/sqLavi/RyNcPt7oP3Nq1CR6d4GvTzXDhHrCaezuIVylrRLsmlD2xMwJdcISs/3Sgpf27KPvPoGyRqbwIUCMkVB7LHO6eCoSoNn51avWihF/Vqwi7CabOByL1Mjsf4hG91A+Tl10V0V7rpN3/66dwatnVzwPX3g3g/hZEwYWRDb71D16efjcbfYzdfnOJG59sZsYe6wzWHiv8EL98djun0k0S3naYYVw4oWduTDGSgFVIh0dDwxbc0na21AgMBAAECggEBAIMecM4WgV6Lxk4kN/YZilXwr80yQhlzvug+XzPZRnABc1YoneDqoF9pNkqayHPGyzrbJ94mDrtY8fveDEQVvH7gyvLz3rbps5vp5rYUFC4edyU5qhrVFO3Ygxk+9b+fqoczQiHkw9cE3l4JWeXORo2iaEAuT3+KK6ZvVx3fyBuv+WZyfjC8zzP1uT3EIhyZK7Hgq3we5vOm34CNzfreSopspcJtxwl6P9LT5eb9jrJHG4cabSlxoH3KkkLbtcRiExkl/uzt2K4IFUHUlcclHP92G7AmcC/IncZmELdH2z0fVsOX254qKuzAiKs34hE3ka5QoDAOSpP9HeY+o1E8wcECgYEA9Iot9gcXw7Jh6Bmy6PFyeQOyN2n/ihOf8VKQIjaSqfSKbFjTuyU6sI8tHGhKE7bhn/vT9SPK3p/5vR1W0jsn/CWwUWkWqExt+hw2q9b/Ih7TgcCLmfcpLWeVAqEQLxDvpjF001d8aO4B6hHhG8+xTiRmUqwaxUJBjOS4HG0ztiUCgYEAr+jrJ9v83A9YKYyEJgYtwE+DTvyakGG45MoGmTmRoKniNM/qPt2O9WNdwCrthXoumWLhMrXeazaUovTdyVLa2BIMzCyRK7GzcHDS8Knk1zimwpNLjs+zLlo6yxMrjN7RkjLwLWaSBlvQs1I0BY2/nEaGPVyBf3X+ianIi2VxHFECgYBV0v1IgLrFcyDLjeFtwfe0Iyj0K96Evlh/IMP3TgHxZiMC3bYJ04oil010z+FXw/Kx7Hc6bQJxWeITjm1/QUXKSAv2tpQ+IvziL+68JqvKdNk0i7gzJDyuc9EnaBG/Awmo4WioF+dRCF9hoD7KPP10eG/1CfQnURaidU9soqLohQKBgBF+EuxKxvFHIVg4Xee+E4ydG4yeN+yFmzI9GLzh6aZVXmYsCronpBCoyejTG/168elU2NoHFdAJhGxT9z4O3C5CVT10bRcwO4zB22gNLPFt879DkG7qHoJMfK43AMyoV6S3JgUNvxWcybsbQIsQ1m3+4Vh2u3XmUOJ1nLin5MCRAoGBAPH1KqBBvHilPi2XNyeY6NycO2p2COFp5/xq6d3xmk4FK6gDJ8wr3AX7t25XeaGl7Z6kDyKZokr7Hm1YFc09R7u24aX5945T1qvrp7fqjbe1FqUsVTbTRsfUrYdyTjrXo7ZjnH2g7HhcH6n7oYDzvcWiLb8l4rQyHmMPnaHtAGVD";
    	
    	encryptUsingPublicKeyString(message, publicKeyString);
    	
    	String encryptedMessage = "Ojvp9W9cJwgQqOQJeFnsnRPs/maSfkqfOI7x8oxHTD8aCckwg73rm77EcqsfW7lG1P2+7xonjeli7NBjSvXdsQ==";
    	String privateKeyString = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAtybMeQXidcBkYuKGCjE6+un0ziu1j8ZT5r5cFbSuLI6hO2MgqfuknNn+CK+/tTt7aSUwJTgbQDuySrVwrjEGzGlUveEX59Dqag3UC2Zip3e5SdsO6qqGZloJIcVJotS7q8x6YjBqFN8UnrfaInffe2ANteCLUepuAOTfPSujdVP5reTk7FBVt77042Cp8iaA7buCZiTUNHVZbsdcR9HFSZl+/c8Xg/+9cZgAoxtKJoN65V/7uU2FaKZcOk0eLcHLcRwSpoAELqz7AO7+6o6Q54MCkMj/bmqQJr0I5hOrHfgrDsxJuL+QXJZP9AlAnajS9TazCxFUcJ8Dy2YlivoODQIDAQAB";
    	
    	decryptUsingPrivateKeyString(encryptedMessage, privateKeyString);
    }
    
    
    public static Map<String, String> generatePublicAndPrivateKeyString() throws Exception {
    	
    	Map<String, String> rsaKeyMap = new HashMap<String, String>();
    	
    	KeyPair keyPair = generateKeyPair();

        PublicKey publicKey = keyPair.getPublic();
        PrivateKey privateKey = keyPair.getPrivate();
        
        String publicKeyString = convertKeyToString(publicKey);
        String privateKeyString = convertKeyToString(privateKey);

        rsaKeyMap.put("Public", publicKeyString);
        rsaKeyMap.put("Private", privateKeyString);
        return rsaKeyMap;
    }
    
    public static String encryptUsingPublicKeyString(String message, String publicKeyString) throws Exception {
        String encryptedMessage = encrypt(message, publicKeyString);
        return encryptedMessage;
    }
    
    public static String decryptUsingPrivateKeyString(String encryptedMessage, String privateKeyString) throws Exception {
    	String urlDecodedToken = URLDecoder.decode(encryptedMessage, "UTF-8");
        String decryptedMessage = decrypt(urlDecodedToken, privateKeyString);
        return decryptedMessage;
    }

    public static KeyPair generateKeyPair() throws Exception {
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
        keyPairGenerator.initialize(2048);
        return keyPairGenerator.generateKeyPair();
    }

    public static String convertKeyToString(Key key) {
        byte[] keyBytes = key.getEncoded();
        return Base64.getEncoder().encodeToString(keyBytes);
    }

    public static String encrypt(String message, String publicKeyString) throws Exception {
        PublicKey publicKey = convertStringToPublicKey(publicKeyString);
        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.ENCRYPT_MODE, publicKey);
        byte[] encryptedBytes = cipher.doFinal(message.getBytes());
        return Base64.getEncoder().encodeToString(encryptedBytes);
    }

    public static String decrypt(String encryptedMessage, String privateKeyString) throws Exception {
        PrivateKey privateKey = convertStringToPrivateKey(privateKeyString);
        byte[] encryptedBytes = Base64.getDecoder().decode(encryptedMessage);
        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.DECRYPT_MODE, privateKey);
        byte[] decryptedBytes = cipher.doFinal(encryptedBytes);
        return new String(decryptedBytes);
    }

    public static PublicKey convertStringToPublicKey(String publicKeyString) throws Exception {
        byte[] publicKeyBytes = Base64.getDecoder().decode(publicKeyString);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        X509EncodedKeySpec publicKeySpec = new X509EncodedKeySpec(publicKeyBytes);
        return keyFactory.generatePublic(publicKeySpec);
    }

    public static PrivateKey convertStringToPrivateKey(String privateKeyString) throws Exception {
        byte[] privateKeyBytes = Base64.getDecoder().decode(privateKeyString);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        PKCS8EncodedKeySpec privateKeySpec = new PKCS8EncodedKeySpec(privateKeyBytes);
        return keyFactory.generatePrivate(privateKeySpec);
    }
}
