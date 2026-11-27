package model.validacao.validacoes;

import model.CampoFormulario;
import model.validacao.RegraValidacao;

public class ValidadorConfirmacaoSenha extends RegraValidacao{
    private final CampoFormulario campoSenhaOriginal;

    public ValidadorConfirmacaoSenha(String mensagemErro, CampoFormulario campoSenhaOriginal) {
        super(mensagemErro);
        this.campoSenhaOriginal = campoSenhaOriginal;
    }

    @Override 
    public Boolean validar(String valorConfirmacao){
        if (valorConfirmacao == null || valorConfirmacao.isEmpty()) {
            return false;
        }

        if (campoSenhaOriginal == null || campoSenhaOriginal.getValor() == null) {
            return false;
        }

        return campoSenhaOriginal.getValor().equals(valorConfirmacao);
    }
}
