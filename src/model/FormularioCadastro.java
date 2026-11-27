package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import model.validacao.ErroValidacao;
import model.validacao.ResultadoValidacao;

public class FormularioCadastro {
    private int id;
    private String titulo;
    private String mensagemSucesso;
    private boolean concluido;
    private final List<CampoFormulario> campos;

    public FormularioCadastro(int id, String titulo) {
        this(id, titulo, "Formulário concluído com sucesso.", false);
    }

    public FormularioCadastro(int id, String titulo, String mensagemSucesso, boolean concluido) {
        this.id = id;
        this.titulo = Objects.requireNonNull(titulo, "O título do formulário é obrigatório.");
        this.mensagemSucesso = Objects.requireNonNull(mensagemSucesso, "A mensagem de sucesso é obrigatória.");
        this.concluido = concluido;
        this.campos = new ArrayList<>();
    }

    public void adicionarCampo(CampoFormulario campoFormulario) {
        campos.add(Objects.requireNonNull(campoFormulario, "O campo do formulário é obrigatório."));
    }

    public ResultadoValidacao validarFormulario() {
        List<ErroValidacao> erros = new ArrayList<>();
        for (CampoFormulario campo : campos) {
            erros.addAll(campo.validarCampo());
        }
        return new ResultadoValidacao(erros.isEmpty(), erros.isEmpty() ? "Formulário válido." : "Verifique os campos indicados.", erros);
    }

    public String finalizarCadastro() {
        ResultadoValidacao resultado = validarFormulario();
        if (!resultado.estaValido()) {
            return "Não foi possível concluir o formulário. Verifique os campos indicados.";
        }
        concluido = true;
        return mensagemSucesso;
    }

    public List<CampoFormulario> obterCampos() {
        return Collections.unmodifiableList(campos);
    }

    public int getId() {
        return id;
    }

    public void definirId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("O identificador do formulário não pode ser negativo.");
        }
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getMensagemSucesso() {
        return mensagemSucesso;
    }

    public boolean getConcluido() {
        return concluido;
    }
}
