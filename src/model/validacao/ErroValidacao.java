package model.validacao;

import java.util.Objects;

public class ErroValidacao {
    private final String nomeCampo;
    private final String mensagem;

    public ErroValidacao(String nomeCampo, String mensagem) {
        this.nomeCampo = Objects.requireNonNull(nomeCampo, "O nome do campo é obrigatório.");
        this.mensagem = Objects.requireNonNull(mensagem, "A mensagem do erro é obrigatória.");
    }

    public String obterDetalhes() {
        return nomeCampo + ": " + mensagem;
    }

    public String getNomeCampo() {
        return nomeCampo;
    }

    public String getMensagem() {
        return mensagem;
    }
}
