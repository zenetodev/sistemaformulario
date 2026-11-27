package servico;

public record SenhaProtegida(byte[] salt, byte[] hash) {
    public SenhaProtegida {
        salt = salt.clone();
        hash = hash.clone();
    }

    @Override
    public byte[] salt() {
        return salt.clone();
    }

    @Override
    public byte[] hash() {
        return hash.clone();
    }
}
