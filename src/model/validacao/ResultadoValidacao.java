package model.validacao;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class ResultadoValidacao {
    private boolean valido;
    private String mensagemRetorno;
    private final List<ErroValidacao> listaErroValidacao;

    public ResultadoValidacao(Boolean valido, String mensagemRetorno, List<ErroValidacao> listaErroValidacao) {
        this.valido = Boolean.TRUE.equals(valido);
        this.mensagemRetorno = Objects.requireNonNull(mensagemRetorno, "A mensagem de retorno é obrigatória.");
        this.listaErroValidacao = new ArrayList<>(Objects.requireNonNull(listaErroValidacao, "A lista de erros é obrigatória."));
        if (!this.listaErroValidacao.isEmpty()) {
            this.valido = false;
        }
    }

    public Boolean estaValido() {
        return valido;
    }

    public void adicionarErro(ErroValidacao erroValidacao) {
        listaErroValidacao.add(Objects.requireNonNull(erroValidacao, "O erro de validação é obrigatório."));
        valido = false;
    }

    public List<ErroValidacao> obterErros() {
        return Collections.unmodifiableList(listaErroValidacao);
    }

    public Boolean getValido() {
        return valido;
    }

    public String getMensagemRetorno() {
        return mensagemRetorno;
    }

    public List<ErroValidacao> getListaErroValidacao() {
        return obterErros();
    }
}
