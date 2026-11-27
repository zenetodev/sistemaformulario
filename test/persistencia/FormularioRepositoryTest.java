package persistencia;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import model.CampoFormulario;
import model.FormularioCadastro;
import model.validacao.validacoes.ValidadorEmail;
import model.validacao.validacoes.ValidadorObrigatorio;

class FormularioRepositoryTest {
    @TempDir
    Path diretorioTemporario;

    @Test
    void persisteFormularioCamposRegrasERespostas() throws Exception {
        Path arquivoBanco = diretorioTemporario.resolve("formularios.sqlite");
        Database database = new Database(arquivoBanco);
        database.inicializar();
        int usuarioId = criarUsuarioDeTeste(database);

        FormularioCadastro formulario = new FormularioCadastro(0, "Contato");
        CampoFormulario email = new CampoFormulario("email", "Seu e-mail", null);
        email.adicionarRegra(new ValidadorObrigatorio("Preencha este campo."));
        email.adicionarRegra(new ValidadorEmail("E-mail inválido."));
        formulario.adicionarCampo(email);

        FormularioRepository repository = new FormularioRepository(database);
        repository.criar(usuarioId, formulario);

        Database conexaoReaberta = new Database(arquivoBanco);
        conexaoReaberta.inicializar();
        FormularioRepository repositoryReaberto = new FormularioRepository(conexaoReaberta);
        assertTrue(repositoryReaberto.buscarPorIdEUsuario(formulario.getId(), usuarioId).isPresent());
        assertFalse(repositoryReaberto.buscarPorIdEUsuario(formulario.getId(), usuarioId + 1).isPresent());

        FormularioCadastro recuperado = repositoryReaberto
                .buscarPorIdEUsuario(formulario.getId(), usuarioId)
                .orElseThrow();
        assertEquals("Contato", recuperado.getTitulo());
        assertEquals(1, recuperado.obterCampos().size());
        CampoFormulario campoRecuperado = recuperado.obterCampos().getFirst();
        assertEquals(2, campoRecuperado.obterRegras().size());
        campoRecuperado.definirValor("contato@example.com");
        repositoryReaberto.salvarResposta(usuarioId, recuperado);

        try (var conexao = conexaoReaberta.abrirConexao();
             var consulta = conexao.createStatement();
             var resultado = consulta.executeQuery("""
                     SELECT COUNT(*) AS total
                     FROM respostas_campos ra
                     JOIN respostas_formulario r ON r.id = ra.resposta_id
                     WHERE r.formulario_id = %d AND ra.valor = 'contato@example.com'
                     """.formatted(formulario.getId()))) {
            assertTrue(resultado.next());
            assertEquals(1, resultado.getInt("total"));
        }
    }

    private int criarUsuarioDeTeste(Database database) throws Exception {
        try (var conexao = database.abrirConexao();
             var comando = conexao.prepareStatement("""
                     INSERT INTO usuarios (nome_completo, cpf, email, senha_salt, senha_hash)
                     VALUES ('Teste', '52998224725', 'teste@example.com', X'01', X'02')
                     """)) {
            comando.executeUpdate();
            try (var consulta = conexao.createStatement();
                 var resultado = consulta.executeQuery("SELECT last_insert_rowid()")) {
                assertTrue(resultado.next());
                return resultado.getInt(1);
            }
        }
    }
}
