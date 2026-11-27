package persistencia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import exception.FormularioNaoEncontradoException;
import model.CampoFormulario;
import model.FormularioCadastro;
import model.validacao.RegraValidacao;
import model.validacao.RegraValidacaoFactory;

public class FormularioRepository {
    private final Database database;

    public FormularioRepository(Database database) {
        this.database = database;
    }

    public FormularioCadastro criar(int usuarioId, FormularioCadastro formulario) {
        if (formulario.obterCampos().isEmpty()) {
            throw new IllegalArgumentException("Um formulário precisa ter pelo menos um campo.");
        }

        try (Connection conexao = database.abrirConexao()) {
            conexao.setAutoCommit(false);
            try {
                String sqlFormulario = """
                        INSERT INTO formularios (usuario_id, titulo, mensagem_sucesso)
                        VALUES (?, ?, ?)
                        """;
                try (PreparedStatement comando = conexao.prepareStatement(sqlFormulario)) {
                    comando.setInt(1, usuarioId);
                    comando.setString(2, formulario.getTitulo());
                    comando.setString(3, formulario.getMensagemSucesso());
                    comando.executeUpdate();
                }
                formulario.definirId(obterUltimoId(conexao));

                String sqlCampo = """
                        INSERT INTO campos_formulario (formulario_id, nome, rotulo, ordem)
                        VALUES (?, ?, ?, ?)
                        """;
                String sqlRegra = """
                        INSERT INTO regras_validacao (campo_id, tipo, mensagem_erro)
                        VALUES (?, ?, ?)
                        """;
                try (PreparedStatement comandoCampo = conexao.prepareStatement(sqlCampo);
                     PreparedStatement comandoRegra = conexao.prepareStatement(sqlRegra)) {
                    int ordem = 0;
                    for (CampoFormulario campo : formulario.obterCampos()) {
                        comandoCampo.setInt(1, formulario.getId());
                        comandoCampo.setString(2, campo.getNome());
                        comandoCampo.setString(3, campo.getRotulo());
                        comandoCampo.setInt(4, ordem++);
                        comandoCampo.executeUpdate();
                        campo.definirId(obterUltimoId(conexao));

                        for (RegraValidacao regra : campo.obterRegras()) {
                            comandoRegra.setInt(1, campo.getId());
                            comandoRegra.setString(2, RegraValidacaoFactory.identificar(regra));
                            comandoRegra.setString(3, regra.getMensagemErro());
                            comandoRegra.executeUpdate();
                        }
                    }
                }
                conexao.commit();
                return formulario;
            } catch (SQLException | RuntimeException erro) {
                rollback(conexao, erro);
                if (erro instanceof RuntimeException erroExecucao) {
                    throw erroExecucao;
                }
                throw (SQLException) erro;
            }
        } catch (SQLException erro) {
            throw new ErroPersistenciaException("Não foi possível salvar o formulário.", erro);
        }
    }

    public List<FormularioCadastro> listarPorUsuario(int usuarioId) {
        String sql = """
                SELECT id, titulo, mensagem_sucesso
                FROM formularios
                WHERE usuario_id = ?
                ORDER BY criado_em DESC, id DESC
                """;
        List<FormularioCadastro> formularios = new ArrayList<>();
        try (Connection conexao = database.abrirConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, usuarioId);
            try (ResultSet resultado = comando.executeQuery()) {
                while (resultado.next()) {
                    formularios.add(new FormularioCadastro(
                            resultado.getInt("id"),
                            resultado.getString("titulo"),
                            resultado.getString("mensagem_sucesso"),
                            false));
                }
            }
            return formularios;
        } catch (SQLException erro) {
            throw new ErroPersistenciaException("Não foi possível listar os formulários.", erro);
        }
    }

    public Optional<FormularioCadastro> buscarPorIdEUsuario(int formularioId, int usuarioId) {
        String sql = """
                SELECT id, titulo, mensagem_sucesso
                FROM formularios
                WHERE id = ? AND usuario_id = ?
                """;
        try (Connection conexao = database.abrirConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, formularioId);
            comando.setInt(2, usuarioId);
            try (ResultSet resultado = comando.executeQuery()) {
                if (!resultado.next()) {
                    return Optional.empty();
                }
                FormularioCadastro formulario = new FormularioCadastro(
                        resultado.getInt("id"),
                        resultado.getString("titulo"),
                        resultado.getString("mensagem_sucesso"),
                        false);
                carregarCampos(conexao, formulario);
                return Optional.of(formulario);
            }
        } catch (SQLException erro) {
            throw new ErroPersistenciaException("Não foi possível abrir o formulário.", erro);
        }
    }

    public void salvarResposta(int usuarioId, FormularioCadastro formulario) {
        if (formulario.obterCampos().isEmpty()) {
            throw new IllegalArgumentException("Não é possível enviar um formulário sem campos.");
        }
        try (Connection conexao = database.abrirConexao()) {
            conexao.setAutoCommit(false);
            try {
                if (!pertenceAoUsuario(conexao, formulario.getId(), usuarioId)) {
                    throw new FormularioNaoEncontradoException("O formulário não existe ou não pertence a este usuário.");
                }
                try (PreparedStatement comando = conexao.prepareStatement(
                        "INSERT INTO respostas_formulario (formulario_id, usuario_id) VALUES (?, ?)")) {
                    comando.setInt(1, formulario.getId());
                    comando.setInt(2, usuarioId);
                    comando.executeUpdate();
                }
                int respostaId = obterUltimoId(conexao);
                try (PreparedStatement comando = conexao.prepareStatement(
                        "INSERT INTO respostas_campos (resposta_id, campo_id, valor) VALUES (?, ?, ?)")) {
                    for (CampoFormulario campo : formulario.obterCampos()) {
                        if (campo.getId() <= 0) {
                            throw new IllegalArgumentException("O campo não pertence a um formulário salvo.");
                        }
                        comando.setInt(1, respostaId);
                        comando.setInt(2, campo.getId());
                        comando.setString(3, campo.getValor());
                        comando.executeUpdate();
                    }
                }
                conexao.commit();
            } catch (SQLException | RuntimeException erro) {
                rollback(conexao, erro);
                if (erro instanceof RuntimeException erroExecucao) {
                    throw erroExecucao;
                }
                throw (SQLException) erro;
            }
        } catch (SQLException erro) {
            throw new ErroPersistenciaException("Não foi possível salvar as respostas.", erro);
        }
    }

    private void carregarCampos(Connection conexao, FormularioCadastro formulario) throws SQLException {
        Map<Integer, CampoFormulario> camposPorId = new HashMap<>();
        String sqlCampos = """
                SELECT id, nome, rotulo
                FROM campos_formulario
                WHERE formulario_id = ?
                ORDER BY ordem
                """;
        try (PreparedStatement comando = conexao.prepareStatement(sqlCampos)) {
            comando.setInt(1, formulario.getId());
            try (ResultSet resultado = comando.executeQuery()) {
                while (resultado.next()) {
                    CampoFormulario campo = new CampoFormulario(
                            resultado.getInt("id"),
                            resultado.getString("nome"),
                            resultado.getString("rotulo"),
                            null);
                    formulario.adicionarCampo(campo);
                    camposPorId.put(campo.getId(), campo);
                }
            }
        }

        String sqlRegras = """
                SELECT rv.campo_id, rv.tipo, rv.mensagem_erro
                FROM regras_validacao rv
                JOIN campos_formulario cf ON cf.id = rv.campo_id
                WHERE cf.formulario_id = ?
                ORDER BY rv.id
                """;
        try (PreparedStatement comando = conexao.prepareStatement(sqlRegras)) {
            comando.setInt(1, formulario.getId());
            try (ResultSet resultado = comando.executeQuery()) {
                while (resultado.next()) {
                    CampoFormulario campo = camposPorId.get(resultado.getInt("campo_id"));
                    campo.adicionarRegra(RegraValidacaoFactory.criar(
                            resultado.getString("tipo"),
                            resultado.getString("mensagem_erro"),
                            null));
                }
            }
        }
    }

    private boolean pertenceAoUsuario(Connection conexao, int formularioId, int usuarioId) throws SQLException {
        try (PreparedStatement comando = conexao.prepareStatement(
                "SELECT 1 FROM formularios WHERE id = ? AND usuario_id = ?")) {
            comando.setInt(1, formularioId);
            comando.setInt(2, usuarioId);
            try (ResultSet resultado = comando.executeQuery()) {
                return resultado.next();
            }
        }
    }

    private int obterUltimoId(Connection conexao) throws SQLException {
        try (Statement comando = conexao.createStatement();
             ResultSet resultado = comando.executeQuery("SELECT last_insert_rowid()")) {
            if (!resultado.next()) {
                throw new SQLException("O SQLite não retornou o identificador gerado.");
            }
            return resultado.getInt(1);
        }
    }

    private void rollback(Connection conexao, Throwable erroOriginal) {
        try {
            conexao.rollback();
        } catch (SQLException erroRollback) {
            erroOriginal.addSuppressed(erroRollback);
        }
    }
}
