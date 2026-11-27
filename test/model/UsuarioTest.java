package model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class UsuarioTest {
    @Test
    void usuarioPodeManterVariosFormularios() {
        Usuario usuario = new Usuario(1, "João da Silva", "52998224725", "joao@example.com");
        usuario.adicionarFormulario(new FormularioCadastro(1, "Contato"));
        usuario.adicionarFormulario(new FormularioCadastro(2, "Pesquisa"));

        assertEquals(2, usuario.obterFormularios().size());
    }
}
