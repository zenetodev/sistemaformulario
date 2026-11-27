package model.validacao.validacoes;

import model.validacao.RegraValidacao;

public class ValidadorTamanhoMinimo extends RegraValidacao{
    private int minimoCaracteres = 8;

    public ValidadorTamanhoMinimo(String mensagemErro) {
        super(mensagemErro);
    }
    
    @Override 
    public Boolean validar(String valor){
        if(valor == null){
            return false;
        }

        return valor.length() >= getMinimoCaracteres();
    }

    public int getMinimoCaracteres() {
        return minimoCaracteres;
    }
}
