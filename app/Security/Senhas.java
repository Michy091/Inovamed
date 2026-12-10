package Security;

import java.security.MessageDigest;
import java.security.SecureRandom;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Hash de senhas com PBKDF2 (HMAC-SHA256), salt aleatório por senha e várias iterações.
 * Formato guardado no banco: pbkdf2$iteracoes$saltHex$hashHex
 */
public class Senhas {

	private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
	private static final int ITERACOES = 120000;
	private static final int BITS_HASH = 256;
	private static final int BYTES_SALT = 16;
	private static final SecureRandom RANDOM = new SecureRandom();

	public static String gerar(String senhaPura) {
		byte[] salt = new byte[BYTES_SALT];
		RANDOM.nextBytes(salt);
		byte[] hash = pbkdf2(senhaPura, salt, ITERACOES);
		return "pbkdf2$" + ITERACOES + "$" + paraHex(salt) + "$" + paraHex(hash);
	}

	public static boolean conferir(String senhaPura, String armazenado) {
		if (senhaPura == null || armazenado == null) {
			return false;
		}
		String[] partes = armazenado.split("\\$");
		if (partes.length != 4 || !"pbkdf2".equals(partes[0])) {
			return false;
		}
		try {
			int iteracoes = Integer.parseInt(partes[1]);
			byte[] salt = deHex(partes[2]);
			byte[] esperado = deHex(partes[3]);
			byte[] calculado = pbkdf2(senhaPura, salt, iteracoes);
			return MessageDigest.isEqual(esperado, calculado);
		} catch (RuntimeException e) {
			return false;
		}
	}

	private static byte[] pbkdf2(String senhaPura, byte[] salt, int iteracoes) {
		try {
			PBEKeySpec spec = new PBEKeySpec(senhaPura.toCharArray(), salt, iteracoes, BITS_HASH);
			return SecretKeyFactory.getInstance(ALGORITMO).generateSecret(spec).getEncoded();
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	private static String paraHex(byte[] bytes) {
		StringBuilder sb = new StringBuilder();
		for (byte b : bytes) {
			sb.append(String.format("%02x", b));
		}
		return sb.toString();
	}

	private static byte[] deHex(String hex) {
		if (hex.length() % 2 != 0) {
			throw new IllegalArgumentException("hex inválido");
		}
		byte[] out = new byte[hex.length() / 2];
		for (int i = 0; i < out.length; i++) {
			out[i] = (byte) Integer.parseInt(hex.substring(2 * i, 2 * i + 2), 16);
		}
		return out;
	}
}