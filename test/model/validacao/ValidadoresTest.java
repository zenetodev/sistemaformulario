package model.validacao;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import model.CampoFormulario;
import model.validacao.validacoes.ValidadorCPF;
import model.validacao.validacoes.ValidadorConfirmacaoSenha;
import model.validacao.validacoes.ValidadorEmail;
import model.validacao.validacoes.ValidadorObrigatorio;
import model.validacao.validacoes.ValidadorTamanhoMaximo;
import model.validacao.validacoes.ValidadorTamanhoMinimo;

class ValidadoresTest {
    @Test
    void validadorObrigatorioRejeitaNullVazioEEspacos() {
        ValidadorObrigatorio validador = new ValidadorObrigatorio("Obrigatório.");

        assertFalse(validador.validar(null));
        assertFalse(validador.validar(""));
        assertFalse(validador.validar("   "));
        assertTrue(validador.validar("valor"));
    }

    @Test
    void validadorDeEmailAceitaFormatoComumERejeitaFormatoInvalido() {
        ValidadorEmail validador = new ValidadorEmail("E-mail inválido.");

        assertTrue(validador.validar("nome.sobrenome@exemplo.com.br"));
        assertTrue(validador.validar("nome@exemplo.technology"));
        assertFalse(validador.validar("nome@"));
        assertFalse(validador.validar("nome @exemplo.com"));
    }

    @Test
    void validadorDeCpfConfereFormatoEDigitosVerificadores() {
        ValidadorCPF validador = new ValidadorCPF("CPF inválido.");

        assertTrue(validador.validar("529.982.247-25"));
        assertTrue(validador.validar("52998224725"));
        assertFalse(validador.validar("111.111.111-11"));
        assertFalse(validador.validar("529.982.247-24"));
        assertFalse(validador.validar("abc52998224725"));
    }

    @Test
    void validadoresDeTamanhoRespeitamOsLimites() {
        ValidadorTamanhoMinimo minimo = new ValidadorTamanhoMinimo("Mínimo de 8.");
        ValidadorTamanhoMaximo maximo = new ValidadorTamanhoMaximo("Máximo de 100.");

        assertFalse(minimo.validar("1234567"));
        assertTrue(minimo.validar("12345678"));
        assertTrue(maximo.validar("a".repeat(100)));
        assertFalse(maximo.validar("a".repeat(101)));
    }

    @Test
    void validadorDeConfirmacaoComparaComOCampoOriginal() {
        CampoFormulario senha = new CampoFormulario("senha", "Senha", "segredo123");
        ValidadorConfirmacaoSenha validador =
                new ValidadorConfirmacaoSenha("As senhas não conferem.", senha);

        assertTrue(validador.validar("segredo123"));
        assertFalse(validador.validar("segredo124"));
        assertFalse(validador.validar(null));
    }
}
