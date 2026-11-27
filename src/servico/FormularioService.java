package servico;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

import exception.DadosInvalidosException;
import exception.FormularioNaoEncontradoException;
import model.CampoFormulario;
import model.FormularioCadastro;
import model.Usuario;
import model.validacao.ErroValidacao;
import model.validacao.ResultadoValidacao;
import persistencia.FormularioRepository;

public class FormularioService {
    private final FormularioRepository formularioRepository;

    public FormularioService(FormularioRepository formularioRepository) {
        this.formularioRepository = formularioRepository;
    }

    public FormularioCadastro criar(int usuarioId, FormularioCadastro formulario) {
        List<ErroValidacao> erros = validarEstrutura(formulario);
        if (!erros.isEmpty()) {
            throw new DadosInvalidosException(erros);
        }
        return formularioRepository.criar(usuarioId, formulario);
    }

    public FormularioCadastro criar(Usuario usuario, FormularioCadastro formulario) {
        FormularioCadastro salvo = criar(usuario.getId(), formulario);
        usuario.adicionarFormulario(salvo);
        return salvo;
    }

    public List<FormularioCadastro> listar(int usuarioId) {
        return formularioRepository.listarPorUsuario(usuarioId);
    }

    public List<FormularioCadastro> listar(Usuario usuario) {
        List<FormularioCadastro> formularios = formularioRepository.listarPorUsuario(usuario.getId());
        usuario.definirFormularios(formularios);
        return usuario.obterFormularios();
    }

    public Optional<FormularioCadastro> buscar(int usuarioId, int formularioId) {
        return formularioRepository.buscarPorIdEUsuario(formularioId, usuarioId);
    }

    public String enviar(int usuarioId, FormularioCadastro formulario) {
        ResultadoValidacao resultado = formulario.validarFormulario();
        if (!resultado.estaValido()) {
            throw new DadosInvalidosException(resultado.obterErros());
        }
        formularioRepository.salvarResposta(usuarioId, formulario);
        return formulario.finalizarCadastro();
    }

    private List<ErroValidacao> validarEstrutura(FormularioCadastro formulario) {
        List<ErroValidacao> erros = new ArrayList<>();
        if (formulario == null) {
            erros.add(new ErroValidacao("Formulário", "Os dados do formulário são obrigatórios."));
            return erros;
        }
        if (formulario.getTitulo().isBlank()) {
            erros.add(new ErroValidacao("Título", "Informe um título para o formulário."));
        }
        if (formulario.obterCampos().isEmpty()) {
            erros.add(new ErroValidacao("Campos", "Adicione pelo menos um campo."));
        }

        Set<String> nomes = new HashSet<>();
        for (CampoFormulario campo : formulario.obterCampos()) {
            if (campo.getNome().isBlank() || campo.getRotulo().isBlank()) {
                erros.add(new ErroValidacao("Campo", "Todo campo precisa ter nome e rótulo."));
            }
            if (!nomes.add(campo.getNome().trim().toLowerCase(Locale.ROOT))) {
                erros.add(new ErroValidacao(campo.getRotulo(), "Cada campo precisa ter um nome único."));
            }
            for (var regra : campo.obterRegras()) {
                try {
                    model.validacao.RegraValidacaoFactory.identificar(regra);
                } catch (IllegalArgumentException erro) {
                    erros.add(new ErroValidacao(campo.getRotulo(), erro.getMessage()));
                }
            }
        }
        return List.copyOf(erros);
    }
}
