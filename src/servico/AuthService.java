package servico;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import exception.ContaDuplicadaException;
import exception.DadosInvalidosException;
import model.CampoFormulario;
import model.Usuario;
import model.validacao.ErroValidacao;
import model.validacao.validacoes.ValidadorCPF;
import model.validacao.validacoes.ValidadorConfirmacaoSenha;
import model.validacao.validacoes.ValidadorEmail;
import model.validacao.validacoes.ValidadorObrigatorio;
import model.validacao.validacoes.ValidadorTamanhoMaximo;
import model.validacao.validacoes.ValidadorTamanhoMinimo;
import persistencia.CredencialPersistida;
import persistencia.UsuarioRepository;

public class AuthService {
    private final UsuarioRepository usuarioRepository;
    private final SenhaHasher senhaHasher;

    public AuthService(UsuarioRepository usuarioRepository, SenhaHasher senhaHasher) {
        this.usuarioRepository = usuarioRepository;
        this.senhaHasher = senhaHasher;
    }

    public Usuario registrar(String nomeCompleto, String cpf, String email, String senha, String confirmacaoSenha) {
        List<ErroValidacao> erros = validarCadastro(nomeCompleto, cpf, email, senha, confirmacaoSenha);
        if (!erros.isEmpty()) {
            throw new DadosInvalidosException(erros);
        }

        String emailNormalizado = email.trim().toLowerCase(Locale.ROOT);
        if (usuarioRepository.buscarCredencialPorEmail(emailNormalizado).isPresent()) {
            throw new ContaDuplicadaException("Já existe uma conta cadastrada com esse e-mail.");
        }

        Usuario usuario = new Usuario(0, nomeCompleto.trim(), cpf.replaceAll("\\D", ""), emailNormalizado);
        SenhaProtegida senhaProtegida = senhaHasher.proteger(senha);
        return usuarioRepository.criar(usuario, senhaProtegida);
    }

    public Optional<Usuario> autenticar(String email, String senha) {
        if (email == null || senha == null) {
            return Optional.empty();
        }
        Optional<CredencialPersistida> credencial = usuarioRepository.buscarCredencialPorEmail(
                email.trim().toLowerCase(Locale.ROOT));
        if (credencial.isEmpty()) {
            return Optional.empty();
        }
        CredencialPersistida dados = credencial.get();
        if (!senhaHasher.verificar(senha, dados.salt(), dados.hash())) {
            return Optional.empty();
        }
        return Optional.of(dados.usuario());
    }

    public List<ErroValidacao> validarCadastro(
            String nomeCompleto,
            String cpf,
            String email,
            String senha,
            String confirmacaoSenha) {
        List<ErroValidacao> erros = new ArrayList<>();

        CampoFormulario nome = new CampoFormulario("nomeCompleto", "Nome", nomeCompleto);
        nome.adicionarRegra(new ValidadorObrigatorio("Informe seu nome."));
        nome.adicionarRegra(new ValidadorTamanhoMaximo("O nome deve ter no máximo 100 caracteres."));
        erros.addAll(nome.validarCampo());

        CampoFormulario campoCpf = new CampoFormulario("cpf", "CPF", cpf);
        campoCpf.adicionarRegra(new ValidadorObrigatorio("Informe seu CPF."));
        campoCpf.adicionarRegra(new ValidadorCPF("Informe um CPF válido."));
        erros.addAll(campoCpf.validarCampo());

        CampoFormulario campoEmail = new CampoFormulario("email", "E-mail", email);
        campoEmail.adicionarRegra(new ValidadorObrigatorio("Informe seu e-mail."));
        campoEmail.adicionarRegra(new ValidadorEmail("Informe um e-mail válido."));
        erros.addAll(campoEmail.validarCampo());

        CampoFormulario campoSenha = new CampoFormulario("senha", "Senha", senha);
        campoSenha.adicionarRegra(new ValidadorObrigatorio("Informe uma senha."));
        campoSenha.adicionarRegra(new ValidadorTamanhoMinimo("A senha deve ter pelo menos 8 caracteres."));
        erros.addAll(campoSenha.validarCampo());

        CampoFormulario campoConfirmacao = new CampoFormulario("confirmacaoSenha", "Confirmação da senha", confirmacaoSenha);
        campoConfirmacao.adicionarRegra(new ValidadorObrigatorio("Confirme sua senha."));
        campoConfirmacao.adicionarRegra(new ValidadorConfirmacaoSenha(
                "A confirmação não corresponde à senha.",
                campoSenha));
        erros.addAll(campoConfirmacao.validarCampo());

        return List.copyOf(erros);
    }
}
