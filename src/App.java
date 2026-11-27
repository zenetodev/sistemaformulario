import java.util.Scanner;

import persistencia.Database;
import persistencia.ErroPersistenciaException;
import persistencia.FormularioRepository;
import persistencia.UsuarioRepository;
import servico.AuthService;
import servico.FormularioService;
import servico.SenhaHasher;
import ui.AplicacaoConsole;

public class App {
    public static void main(String[] args) {
        try {
            Database database = Database.padrao();
            database.inicializar();
            UsuarioRepository usuarioRepository = new UsuarioRepository(database);
            FormularioRepository formularioRepository = new FormularioRepository(database);
            AuthService authService = new AuthService(usuarioRepository, new SenhaHasher());
            FormularioService formularioService = new FormularioService(formularioRepository);
            new AplicacaoConsole(new Scanner(System.in), authService, formularioService).executar();
        } catch (ErroPersistenciaException erro) {
            System.err.println(erro.getMessage());
        }
    }
}
