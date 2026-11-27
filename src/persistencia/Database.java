package persistencia;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class Database {
    private final Path arquivo;
    private final String url;

    public Database(Path arquivo) {
        this.arquivo = arquivo.toAbsolutePath().normalize();
        this.url = "jdbc:sqlite:" + this.arquivo;
    }

    public static Database padrao() {
        String caminhoConfigurado = System.getProperty("sistema.formulario.db");
        Path caminho = caminhoConfigurado == null || caminhoConfigurado.isBlank()
                ? Path.of("data", "sistema-formulario.sqlite")
                : Path.of(caminhoConfigurado);
        return new Database(caminho);
    }

    public void inicializar() {
        try {
            Files.createDirectories(arquivo.getParent());
            try (Connection conexao = abrirConexao();
                 Statement comando = conexao.createStatement()) {
                comando.execute("""
                        CREATE TABLE IF NOT EXISTS usuarios (
                            id INTEGER PRIMARY KEY AUTOINCREMENT,
                            nome_completo TEXT NOT NULL,
                            cpf TEXT NOT NULL UNIQUE,
                            email TEXT NOT NULL COLLATE NOCASE UNIQUE,
                            senha_salt BLOB NOT NULL,
                            senha_hash BLOB NOT NULL
                        )
                        """);
                comando.execute("""
                        CREATE TABLE IF NOT EXISTS formularios (
                            id INTEGER PRIMARY KEY AUTOINCREMENT,
                            usuario_id INTEGER NOT NULL,
                            titulo TEXT NOT NULL,
                            mensagem_sucesso TEXT NOT NULL,
                            criado_em TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE
                        )
                        """);
                comando.execute("""
                        CREATE TABLE IF NOT EXISTS campos_formulario (
                            id INTEGER PRIMARY KEY AUTOINCREMENT,
                            formulario_id INTEGER NOT NULL,
                            nome TEXT NOT NULL,
                            rotulo TEXT NOT NULL,
                            ordem INTEGER NOT NULL,
                            FOREIGN KEY (formulario_id) REFERENCES formularios(id) ON DELETE CASCADE,
                            UNIQUE (formulario_id, nome),
                            UNIQUE (formulario_id, ordem)
                        )
                        """);
                comando.execute("""
                        CREATE TABLE IF NOT EXISTS regras_validacao (
                            id INTEGER PRIMARY KEY AUTOINCREMENT,
                            campo_id INTEGER NOT NULL,
                            tipo TEXT NOT NULL,
                            mensagem_erro TEXT NOT NULL,
                            FOREIGN KEY (campo_id) REFERENCES campos_formulario(id) ON DELETE CASCADE
                        )
                        """);
                comando.execute("""
                        CREATE TABLE IF NOT EXISTS respostas_formulario (
                            id INTEGER PRIMARY KEY AUTOINCREMENT,
                            formulario_id INTEGER NOT NULL,
                            usuario_id INTEGER NOT NULL,
                            enviado_em TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            FOREIGN KEY (formulario_id) REFERENCES formularios(id) ON DELETE CASCADE,
                            FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE
                        )
                        """);
                comando.execute("""
                        CREATE TABLE IF NOT EXISTS respostas_campos (
                            resposta_id INTEGER NOT NULL,
                            campo_id INTEGER NOT NULL,
                            valor TEXT,
                            PRIMARY KEY (resposta_id, campo_id),
                            FOREIGN KEY (resposta_id) REFERENCES respostas_formulario(id) ON DELETE CASCADE,
                            FOREIGN KEY (campo_id) REFERENCES campos_formulario(id) ON DELETE CASCADE
                        )
                        """);
            }
        } catch (IOException | SQLException erro) {
            throw new ErroPersistenciaException("Não foi possível inicializar o banco SQLite.", erro);
        }
    }

    public Connection abrirConexao() {
        try {
            Files.createDirectories(arquivo.getParent());
            Connection conexao = DriverManager.getConnection(url);
            try {
                try (Statement comando = conexao.createStatement()) {
                    comando.execute("PRAGMA foreign_keys = ON");
                    comando.execute("PRAGMA busy_timeout = 5000");
                }
                return conexao;
            } catch (SQLException erro) {
                try {
                    conexao.close();
                } catch (SQLException erroFechamento) {
                    erro.addSuppressed(erroFechamento);
                }
                throw erro;
            }
        } catch (IOException | SQLException erro) {
            throw new ErroPersistenciaException("Não foi possível abrir o banco SQLite.", erro);
        }
    }
}
