package model.validacao;

import java.util.Objects;

public abstract class RegraValidacao {
    private final String mensagemErro;

    public RegraValidacao(String mensagemErro) {
        this.mensagemErro = Objects.requireNonNull(mensagemErro, "A mensagem de erro é obrigatória.");
    }

    public String obterMensagemErro() {
        return mensagemErro;
    }

    public abstract Boolean validar(String valor);

    public String getMensagemErro() {
        return mensagemErro;
    }
}
