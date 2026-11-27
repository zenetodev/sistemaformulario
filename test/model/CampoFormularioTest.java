package model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import model.validacao.validacoes.ValidadorEmail;
import model.validacao.validacoes.ValidadorObrigatorio;
import model.validacao.validacoes.ValidadorTamanhoMaximo;

class CampoFormularioTest {
    @Test
    void campoObrigatorioVazioRetornaUmErroClaro() {
        CampoFormulario campo = new CampoFormulario("email", "E-mail", " ");
        campo.adicionarRegra(new ValidadorObrigatorio("Preencha este campo."));
        campo.adicionarRegra(new ValidadorEmail("E-mail inválido."));

        assertEquals(1, campo.validarCampo().size());
        assertEquals("Preencha este campo.", campo.validarCampo().getFirst().getMensagem());
    }

    @Test
    void campoOpcionalVazioNaoGeraErroDeFormato() {
        CampoFormulario campo = new CampoFormulario("email", "E-mail", "");
        campo.adicionarRegra(new ValidadorEmail("E-mail inválido."));

        assertTrue(campo.validarCampo().isEmpty());
    }

    @Test
    void campoAplicaTodasAsRegras() {
        CampoFormulario campo = new CampoFormulario("email", "E-mail", "invalido");
        campo.adicionarRegra(new ValidadorObrigatorio("Preencha este campo."));
        campo.adicionarRegra(new ValidadorEmail("E-mail inválido."));
        campo.adicionarRegra(new ValidadorTamanhoMaximo("Texto muito longo."));

        assertEquals(1, campo.validarCampo().size());
    }
}
