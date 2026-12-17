package br.com.entregaja.security;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.HexFormat;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.util.Base64;

public final class SenhaUtil {
    public static final int ITERACOES_PADRAO = 120_000;
    private static final int TAMANHO_CHAVE = 256;
    private SenhaUtil() { }

    public static boolean verificar(char[] senha, String saltBase64, String hashHex, int iteracoes) {
        if (senha == null || saltBase64 == null || hashHex == null) return false;
        byte[] salt = Base64.getDecoder().decode(saltBase64);
        byte[] esperado = HexFormat.of().parseHex(hashHex);
        byte[] calculado = derivar(senha, salt, iteracoes > 0 ? iteracoes : ITERACOES_PADRAO);
        return MessageDigest.isEqual(esperado, calculado);
    }

    private static byte[] derivar(char[] senha, byte[] salt, int iteracoes) {
        PBEKeySpec spec = new PBEKeySpec(senha, salt, iteracoes, TAMANHO_CHAVE);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Nao foi possivel validar a senha.", ex);
        } finally {
            spec.clearPassword();
        }
    }
}
