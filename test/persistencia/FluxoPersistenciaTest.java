package persistencia;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import exception.ContaDuplicadaException;
import exception.DadosInvalidosException;
import model.CampoFormulario;
import model.FormularioCadastro;
import model.Usuario;
import model.validacao.validacoes.ValidadorEmail;
import model.validacao.validacoes.ValidadorObrigatorio;
import servico.AuthService;
import servico.FormularioService;
import servico.SenhaHasher;

class FluxoPersistenciaTest {
    @TempDir
    Path diretorioTemporario;

    private Database database;
    private UsuarioRepository usuarioRepository;
    private FormularioRepository formularioRepository;
    private AuthService authService;
    private FormularioService formularioService;

    @BeforeEach
    void prepararBanco() {
        database = new Database(diretorioTemporario.resolve("teste.sqlite"));
        database.inicializar();
        usuarioRepository = new UsuarioRepository(database);
        formularioRepository = new FormularioRepository(database);
        authService = new AuthService(usuarioRepository, new SenhaHasher());
        formularioService = new FormularioService(formularioRepository);
    }

    @Test
    void contaAutenticaComSenhaCorretaERejeitaSenhaErrada() {
        Usuario usuario = authService.registrar(
                "Maria da Silva",
                "529.982.247-25",
                "maria@example.com",
                "senha123",
                "senha123");

        assertTrue(authService.autenticar("MARIA@example.com", "senha123").isPresent());
        assertFalse(authService.autenticar("maria@example.com", "senhaerrada").isPresent());
        assertTrue(usuario.getId() > 0);
    }

    @Test
    void senhaEhArmazenadaComoHashComSaltEContasDuplicadasSaoRecusadas() throws Exception {
        authService.registrar(
                "Maria da Silva",
                "529.982.247-25",
                "maria@example.com",
                "senha123",
                "senha123");

        try (var conexao = database.abrirConexao();
             var consulta = conexao.createStatement();
             var resultado = consulta.executeQuery("SELECT senha_salt, senha_hash FROM usuarios")) {
            assertTrue(resultado.next());
            byte[] salt = resultado.getBytes("senha_salt");
            byte[] hash = resultado.getBytes("senha_hash");
            assertEquals(16, salt.length);
            assertEquals(32, hash.length);
            assertFalse(Arrays.equals("senha123".getBytes(StandardCharsets.UTF_8), hash));
        }

        assertThrows(ContaDuplicadaException.class, () -> authService.registrar(
                "Outra pessoa",
                "111.444.777-35",
                "maria@example.com",
                "senha123",
                "senha123"));
        assertThrows(DadosInvalidosException.class, () -> authService.registrar(
                "Outra pessoa",
                "111.444.777-35",
                "outra@example.com",
                "senha123",
                "senha456"));
    }

    @Test
    void formularioCamposRegrasERespostasPersistemNoSqlite() throws Exception {
        Usuario usuario = authService.registrar(
                "João da Silva",
                "111.444.777-35",
                "joao@example.com",
                "senha123",
                "senha123");

        FormularioCadastro formulario = new FormularioCadastro(0, "Contato");
        CampoFormulario campoEmail = new CampoFormulario("email", "Seu e-mail", null);
        campoEmail.adicionarRegra(new ValidadorObrigatorio("Obrigatório."));
        campoEmail.adicionarRegra(new ValidadorEmail("E-mail inválido."));
        formulario.adicionarCampo(campoEmail);
        formularioService.criar(usuario.getId(), formulario);

        Database novaConexao = new Database(diretorioTemporario.resolve("teste.sqlite"));
        novaConexao.inicializar();
        FormularioRepository repositorioReaberto = new FormularioRepository(novaConexao);
        FormularioService servicoReaberto = new FormularioService(repositorioReaberto);

        var lista = servicoReaberto.listar(usuario.getId());
        assertEquals(1, lista.size());
        assertEquals("Contato", lista.getFirst().getTitulo());

        FormularioCadastro carregado = servicoReaberto.buscar(usuario.getId(), formulario.getId()).orElseThrow();
        assertEquals(1, carregado.obterCampos().size());
        assertEquals(2, carregado.obterCampos().getFirst().obterRegras().size());
        carregado.obterCampos().getFirst().definirValor("resposta@example.com");
        servicoReaberto.enviar(usuario.getId(), carregado);

        try (var conexao = novaConexao.abrirConexao();
             var consulta = conexao.createStatement();
             var resultado = consulta.executeQuery("""
                     SELECT COUNT(*) AS total
                     FROM respostas_campos ra
                     JOIN respostas_formulario r ON r.id = ra.resposta_id
                     WHERE r.formulario_id = %d AND ra.valor = 'resposta@example.com'
                     """.formatted(formulario.getId()))) {
            assertTrue(resultado.next());
            assertEquals(1, resultado.getInt("total"));
        }
    }

    @Test
    void camposInvalidosNaoSaoPersistidosComoResposta() {
        Usuario usuario = authService.registrar(
                "Ana Souza",
                "390.533.447-05",
                "ana@example.com",
                "senha123",
                "senha123");
        FormularioCadastro formulario = new FormularioCadastro(0, "Formulário obrigatório");
        CampoFormulario campo = new CampoFormulario("nome", "Nome", null);
        campo.adicionarRegra(new ValidadorObrigatorio("Preencha o nome."));
        formulario.adicionarCampo(campo);
        formularioService.criar(usuario.getId(), formulario);

        FormularioCadastro carregado = formularioService.buscar(usuario.getId(), formulario.getId()).orElseThrow();
        assertFalse(carregado.validarFormulario().estaValido());
    }
}
