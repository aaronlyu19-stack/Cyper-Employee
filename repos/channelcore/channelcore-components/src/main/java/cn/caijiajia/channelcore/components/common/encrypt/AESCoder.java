package cn.caijiajia.channelcore.components.common.encrypt;

import java.io.UnsupportedEncodingException;
import java.security.GeneralSecurityException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Random;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * AESCoder
 */
public class AESCoder {
	private static Random RANDOM;

	static {
		try {
			RANDOM = SecureRandom.getInstance("SHA1PRNG");
		} catch (NoSuchAlgorithmException ex) {
		}
	}
	public static byte[] getRandomAESKey() {
		byte[] aesKey = new byte[16];
		RANDOM.nextBytes(aesKey);
		return aesKey;
	}

	/**
	 * randomKey
	 * @return String
	 */
	public static String randomKey() {
		SecureRandom random = new SecureRandom();
		long randomKey = random.nextLong();
		return String.valueOf(randomKey);
	}

	/**
	 * aesEncryptBytes
	 * @param contentBytes contentBytes
	 * @param keyBytes keyBytes
	 * @param iv iv
	 * @param transformation transformation
	 * @return byte[]
	 * @throws UnsupportedEncodingException UnsupportedEncodingException
	 * @throws GeneralSecurityException GeneralSecurityException
	 */
	public static byte[] aesEncryptBytes(byte[] contentBytes, byte[] keyBytes,byte[] iv, String transformation)
			throws UnsupportedEncodingException, GeneralSecurityException {
		return aes(contentBytes, keyBytes, iv, Cipher.ENCRYPT_MODE, transformation);
	}

	/**
	 * aesDecryptBytes
	 * @param contentBytes contentBytes
	 * @param keyBytes keyBytes
	 * @param iv iv
	 * @param transformation transformation
	 * @return byte[]
	 * @throws UnsupportedEncodingException UnsupportedEncodingException
	 * @throws GeneralSecurityException GeneralSecurityException
	 */
	public static byte[] aesDecryptBytes(byte[] contentBytes, byte[] keyBytes,byte[] iv, String transformation)
			throws UnsupportedEncodingException, GeneralSecurityException {
		return aes(contentBytes, keyBytes, iv, Cipher.DECRYPT_MODE, transformation);
	}

	/**
	 * aesEncryptBytes
	 * @param contentBytes contentBytes
	 * @param keyBytes keyBytes
	 * @param transformation transformation
	 * @return byte[]
	 * @throws UnsupportedEncodingException UnsupportedEncodingException
	 * @throws GeneralSecurityException GeneralSecurityException
	 */
	public static byte[] aesEncryptBytes(byte[] contentBytes, byte[] keyBytes, String transformation)
			throws UnsupportedEncodingException, GeneralSecurityException {
		return aes(contentBytes, keyBytes, Cipher.ENCRYPT_MODE, transformation);
	}

	/**
	 * aesDecryptBytes
	 * @param contentBytes contentBytes
	 * @param keyBytes keyBytes
	 * @param transformation transformation
	 * @return byte[]
	 * @throws UnsupportedEncodingException UnsupportedEncodingException
	 * @throws GeneralSecurityException GeneralSecurityException
	 */
	public static byte[] aesDecryptBytes(byte[] contentBytes, byte[] keyBytes, String transformation)
			throws UnsupportedEncodingException, GeneralSecurityException {
		return aes(contentBytes, keyBytes, Cipher.DECRYPT_MODE, transformation);
	}

	/**
	 * 使用AES加密或解密无编码的原始字节数组, 返回无编码的字节数组结果.
	 * 
	 * @param input 原始字节数组
	 * @param key   符合AES要求的密钥
	 * @param mode  Cipher.ENCRYPT_MODE 或 Cipher.DECRYPT_MODE
	 */
	private static byte[] aes(byte[] input, byte[] key, int mode, String transformation) throws GeneralSecurityException {
		Cipher cipher = Cipher.getInstance(transformation);
		SecretKey secretKey = new SecretKeySpec(key, "AES");
		cipher.init(mode, secretKey);
		return cipher.doFinal(input);
	}

	/**
	 * 使用AES加密或解密无编码的原始字节数组, 返回无编码的字节数组结果.
	 * 
	 * @param input 原始字节数组
	 * @param key   符合AES要求的密钥
	 * @param iv    初始向量
	 * @param mode  Cipher.ENCRYPT_MODE 或 Cipher.DECRYPT_MODE
	 */
	private static byte[] aes(byte[] input, byte[] key, byte[] iv, int mode, String transformation) throws GeneralSecurityException {
		SecretKey secretKey = new SecretKeySpec(key, "AES");
		IvParameterSpec ivSpec = new IvParameterSpec(iv);
		Cipher cipher = Cipher.getInstance(transformation);
		cipher.init(mode, secretKey, ivSpec);
		return cipher.doFinal(input);
	}
}
