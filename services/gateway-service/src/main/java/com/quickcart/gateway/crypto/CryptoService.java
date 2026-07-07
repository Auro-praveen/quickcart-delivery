package com.quickcart.gateway.crypto;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class CryptoService {
  private static final int IV_BYTES = 12;
  private static final int TAG_BITS = 128;

  private final SecureRandom secureRandom = new SecureRandom();
  private final SecretKeySpec key;

  public CryptoService(@Value("${security.payload-encryption.key}") String secret) {
    this.key = new SecretKeySpec(sha256(secret), "AES");
  }

  /*
   * STUDY NOTE - AES-GCM payload format:
   * Both frontend and backend derive an AES key from PAYLOAD_ENCRYPTION_KEY.
   * Each message gets a fresh 12-byte IV. The transmitted payload is
   * base64(iv + ciphertext + authentication-tag).
   */
  public String encryptToPayload(byte[] plainBytes) {
    try {
      byte[] iv = new byte[IV_BYTES];
      secureRandom.nextBytes(iv);
      Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
      cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, iv));
      byte[] cipherBytes = cipher.doFinal(plainBytes);
      ByteBuffer buffer = ByteBuffer.allocate(iv.length + cipherBytes.length);
      buffer.put(iv).put(cipherBytes);
      return Base64.getEncoder().encodeToString(buffer.array());
    } catch (Exception ex) {
      throw new IllegalArgumentException("Unable to encrypt payload", ex);
    }
  }

  public byte[] decryptPayload(String payload) {
    try {
      byte[] combined = Base64.getDecoder().decode(payload);
      ByteBuffer buffer = ByteBuffer.wrap(combined);
      byte[] iv = new byte[IV_BYTES];
      buffer.get(iv);
      byte[] cipherBytes = new byte[buffer.remaining()];
      buffer.get(cipherBytes);
      Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
      cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, iv));
      return cipher.doFinal(cipherBytes);
    } catch (Exception ex) {
      throw new IllegalArgumentException("Unable to decrypt payload", ex);
    }
  }

  public String decryptToString(String payload) {
    return new String(decryptPayload(payload), StandardCharsets.UTF_8);
  }

  private byte[] sha256(String value) {
    try {
      return MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
    } catch (Exception ex) {
      throw new IllegalStateException("Unable to prepare encryption key", ex);
    }
  }
}
