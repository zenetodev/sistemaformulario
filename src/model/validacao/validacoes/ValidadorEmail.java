package model.validacao.validacoes;

import java.util.regex.Pattern;

import model.validacao.RegraValidacao;

public class ValidadorEmail extends RegraValidacao{
    private static final String EXPRESSAO_REGULAR = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9-]+(?:\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$";
    private static final Pattern PATTERN = Pattern.compile(EXPRESSAO_REGULAR);


    public ValidadorEmail(String mensagemErro) {
        super(mensagemErro);
    }
    
    @Override 
    public Boolean validar(String valor){
        if (valor == null || valor.isEmpty()) {
            return false;
        }

        return PATTERN.matcher(valor).matches();
    }

    
}
