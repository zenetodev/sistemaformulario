package persistencia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Locale;
import java.util.Optional;

import exception.ContaDuplicadaException;
import model.Usuario;
import servico.SenhaProtegida;

public class UsuarioRepository {
    private final Database database;

    public UsuarioRepository(Database database) {
        this.database = database;
    }

    public Usuario criar(Usuario usuario, SenhaProtegida senhaProtegida) {
        String sql = """
                INSERT INTO usuarios (nome_completo, cpf, email, senha_salt, senha_hash)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (Connection conexao = database.abrirConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setString(1, usuario.getNomeCompleto());
            comando.setString(2, usuario.getCpf());
            comando.setString(3, usuario.getEmail());
            comando.setBytes(4, senhaProtegida.salt());
            comando.setBytes(5, senhaProtegida.hash());
            comando.executeUpdate();
            try (Statement consultaId = conexao.createStatement();
                 ResultSet resultado = consultaId.executeQuery("SELECT last_insert_rowid()")) {
                if (!resultado.next()) {
                    throw new ErroPersistenciaException("Não foi possível obter o identificador do usuário.", null);
                }
                usuario.definirId(resultado.getInt(1));
            }
            return usuario;
        } catch (SQLException erro) {
            String mensagem = erro.getMessage() == null ? "" : erro.getMessage().toLowerCase(Locale.ROOT);
            if (erro.getErrorCode() == 19 && (mensagem.contains("email") || mensagem.contains("cpf"))) {
                throw new ContaDuplicadaException("Já existe uma conta cadastrada com esse e-mail ou CPF.");
            }
            throw new ErroPersistenciaException("Não foi possível salvar o usuário.", erro);
        }
    }

    public Optional<CredencialPersistida> buscarCredencialPorEmail(String email) {
        String sql = """
                SELECT id, nome_completo, cpf, email, senha_salt, senha_hash
                FROM usuarios
                WHERE email = ?
                """;
        try (Connection conexao = database.abrirConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setString(1, email);
            try (ResultSet resultado = comando.executeQuery()) {
                if (!resultado.next()) {
                    return Optional.empty();
                }
                Usuario usuario = new Usuario(
                        resultado.getInt("id"),
                        resultado.getString("nome_completo"),
                        resultado.getString("cpf"),
                        resultado.getString("email"));
                return Optional.of(new CredencialPersistida(
                        usuario,
                        resultado.getBytes("senha_salt"),
                        resultado.getBytes("senha_hash")));
            }
        } catch (SQLException erro) {
            throw new ErroPersistenciaException("Não foi possível consultar a conta.", erro);
        }
    }
}
