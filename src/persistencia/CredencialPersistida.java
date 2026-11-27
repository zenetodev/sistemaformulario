package persistencia;

import model.Usuario;

public record CredencialPersistida(Usuario usuario, byte[] salt, byte[] hash) {
    public CredencialPersistida {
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
