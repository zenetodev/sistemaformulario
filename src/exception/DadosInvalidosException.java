package exception;

import java.util.List;

import model.validacao.ErroValidacao;

public class DadosInvalidosException extends RuntimeException {
    private final List<ErroValidacao> erros;

    public DadosInvalidosException(List<ErroValidacao> erros) {
        super("Existem dados inválidos.");
        this.erros = List.copyOf(erros);
    }

    public List<ErroValidacao> getErros() {
        return erros;
    }
}
