package exception;

public class FormularioNaoEncontradoException extends RuntimeException {
    public FormularioNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
