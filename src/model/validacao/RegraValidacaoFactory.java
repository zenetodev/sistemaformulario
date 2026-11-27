package model.validacao;

import model.CampoFormulario;
import model.validacao.validacoes.ValidadorCPF;
import model.validacao.validacoes.ValidadorConfirmacaoSenha;
import model.validacao.validacoes.ValidadorEmail;
import model.validacao.validacoes.ValidadorObrigatorio;
import model.validacao.validacoes.ValidadorTamanhoMaximo;
import model.validacao.validacoes.ValidadorTamanhoMinimo;

public final class RegraValidacaoFactory {
    private RegraValidacaoFactory() {
    }

    public static String identificar(RegraValidacao regra) {
        if (regra instanceof ValidadorObrigatorio) {
            return "OBRIGATORIO";
        }
        if (regra instanceof ValidadorTamanhoMinimo) {
            return "TAMANHO_MINIMO";
        }
        if (regra instanceof ValidadorTamanhoMaximo) {
            return "TAMANHO_MAXIMO";
        }
        if (regra instanceof ValidadorEmail) {
            return "EMAIL";
        }
        if (regra instanceof ValidadorCPF) {
            return "CPF";
        }
        if (regra instanceof ValidadorConfirmacaoSenha) {
            throw new IllegalArgumentException("A regra de confirmação de senha depende de outro campo e não pode ser persistida isoladamente.");
        }
        throw new IllegalArgumentException("Tipo de regra de validação não suportado.");
    }

    public static RegraValidacao criar(String tipo, String mensagem, CampoFormulario campoSenhaOriginal) {
        return switch (tipo) {
            case "OBRIGATORIO" -> new ValidadorObrigatorio(mensagem);
            case "TAMANHO_MINIMO" -> new ValidadorTamanhoMinimo(mensagem);
            case "TAMANHO_MAXIMO" -> new ValidadorTamanhoMaximo(mensagem);
            case "EMAIL" -> new ValidadorEmail(mensagem);
            case "CPF" -> new ValidadorCPF(mensagem);
            case "CONFIRMACAO_SENHA" -> new ValidadorConfirmacaoSenha(mensagem, campoSenhaOriginal);
            default -> throw new IllegalArgumentException("Tipo de regra de validação desconhecido: " + tipo);
        };
    }
}
