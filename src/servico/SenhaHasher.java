package servico;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class SenhaHasher {
    private static final int ITERACOES = 120_000;
    private static final int TAMANHO_SALT = 16;
    private static final int TAMANHO_HASH_BITS = 256;
    private final SecureRandom aleatorio = new SecureRandom();

    public SenhaProtegida proteger(String senha) {
        byte[] salt = new byte[TAMANHO_SALT];
        aleatorio.nextBytes(salt);
        return new SenhaProtegida(salt, derivar(senha, salt));
    }

    public boolean verificar(String senha, byte[] salt, byte[] hashEsperado) {
        return MessageDigest.isEqual(derivar(senha, salt), hashEsperado);
    }

    private byte[] derivar(String senha, byte[] salt) {
        char[] caracteres = senha.toCharArray();
        PBEKeySpec especificacao = new PBEKeySpec(caracteres, salt, ITERACOES, TAMANHO_HASH_BITS);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(especificacao)
                    .getEncoded();
        } catch (GeneralSecurityException erro) {
            throw new IllegalStateException("Não foi possível proteger a senha neste ambiente.", erro);
        } finally {
            especificacao.clearPassword();
            Arrays.fill(caracteres, '\0');
        }
    }
}
