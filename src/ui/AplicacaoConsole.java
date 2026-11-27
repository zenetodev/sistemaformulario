package ui;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

import exception.ContaDuplicadaException;
import exception.DadosInvalidosException;
import exception.FormularioNaoEncontradoException;
import model.CampoFormulario;
import model.FormularioCadastro;
import model.Usuario;
import model.validacao.ErroValidacao;
import model.validacao.validacoes.ValidadorCPF;
import model.validacao.validacoes.ValidadorEmail;
import model.validacao.validacoes.ValidadorObrigatorio;
import model.validacao.validacoes.ValidadorTamanhoMaximo;
import persistencia.ErroPersistenciaException;
import servico.AuthService;
import servico.FormularioService;

public class AplicacaoConsole {
    private final Scanner entrada;
    private final AuthService authService;
    private final FormularioService formularioService;

    public AplicacaoConsole(
            Scanner entrada,
            AuthService authService,
            FormularioService formularioService) {
        this.entrada = entrada;
        this.authService = authService;
        this.formularioService = formularioService;
    }

    public void executar() {
        System.out.println("Sistema de formulários chat");
        while (true) {
            System.out.println("\n1 - Entrar");
            System.out.println("2 - Criar conta");
            System.out.println("0 - Sair");
            String opcao = ler("Escolha: ");
            if (opcao == null || opcao.equals("0")) {
                System.out.println("Até logo.");
                return;
            }
            switch (opcao) {
                case "1" -> entrar();
                case "2" -> criarConta();
                default -> System.out.println("Opção inválida. Escolha 1, 2 ou 0.");
            }
        }
    }

    private void criarConta() {
        String nome = ler("Nome completo: ");
        String cpf = ler("CPF: ");
        String email = ler("E-mail (usado para login): ");
        String senha = ler("Senha (mínimo 8 caracteres): ");
        String confirmacao = ler("Confirme a senha: ");
        if (nome == null || cpf == null || email == null || senha == null || confirmacao == null) {
            return;
        }
        try {
            Usuario usuario = authService.registrar(nome, cpf, email, senha, confirmacao);
            System.out.println("Conta criada para " + usuario.getEmail() + ". Agora você pode entrar.");
        } catch (DadosInvalidosException erro) {
            exibirErros(erro.getErros());
        } catch (ContaDuplicadaException erro) {
            System.out.println(erro.getMessage());
        } catch (ErroPersistenciaException erro) {
            System.out.println(erro.getMessage());
        }
    }

    private void entrar() {
        String email = ler("E-mail: ");
        String senha = ler("Senha: ");
        if (email == null || senha == null) {
            return;
        }
        try {
            Optional<Usuario> usuario = authService.autenticar(email, senha);
            if (usuario.isEmpty()) {
                System.out.println("E-mail ou senha incorretos.");
                return;
            }
            System.out.println("Bem-vindo, " + usuario.get().getNomeCompleto() + ".");
            menuUsuario(usuario.get());
        } catch (ErroPersistenciaException erro) {
            System.out.println(erro.getMessage());
        }
    }

    private void menuUsuario(Usuario usuario) {
        while (true) {
            System.out.println("\n1 - Criar formulário");
            System.out.println("2 - Listar meus formulários");
            System.out.println("3 - Preencher um formulário");
            System.out.println("0 - Sair da conta");
            String opcao = ler("Escolha: ");
            if (opcao == null || opcao.equals("0")) {
                return;
            }
            try {
                switch (opcao) {
                    case "1" -> criarFormulario(usuario);
                    case "2" -> listarFormularios(usuario);
                    case "3" -> preencherFormulario(usuario);
                    default -> System.out.println("Opção inválida. Escolha 1, 2, 3 ou 0.");
                }
            } catch (DadosInvalidosException erro) {
                exibirErros(erro.getErros());
            } catch (ErroPersistenciaException erro) {
                System.out.println(erro.getMessage());
            } catch (FormularioNaoEncontradoException erro) {
                System.out.println(erro.getMessage());
            } catch (IllegalArgumentException erro) {
                System.out.println(erro.getMessage());
            }
        }
    }

    private void criarFormulario(Usuario usuario) {
        String titulo = ler("Título do formulário: ");
        if (titulo == null) {
            return;
        }
        FormularioCadastro formulario = new FormularioCadastro(0, titulo.trim());
        boolean adicionarOutro = true;
        while (adicionarOutro) {
            String nome = ler("Identificador do campo (sem espaços): ");
            String rotulo = ler("Pergunta exibida no chat: ");
            if (nome == null || rotulo == null) {
                return;
            }
            String tipo = escolherTipoCampo();
            if (tipo == null) {
                return;
            }
            boolean obrigatorio = escolherObrigatoriedade();
            if (entradaFoiEncerrada) {
                return;
            }

            CampoFormulario campo = new CampoFormulario(nome.trim(), rotulo.trim(), null);
            if (obrigatorio) {
                campo.adicionarRegra(new ValidadorObrigatorio("Este campo é obrigatório."));
            }
            campo.adicionarRegra(new ValidadorTamanhoMaximo("O campo deve ter no máximo 100 caracteres."));
            if (tipo.equals("EMAIL")) {
                campo.adicionarRegra(new ValidadorEmail("Informe um e-mail válido."));
            } else if (tipo.equals("CPF")) {
                campo.adicionarRegra(new ValidadorCPF("Informe um CPF válido."));
            }
            formulario.adicionarCampo(campo);
            adicionarOutro = lerSimNao("Adicionar mais um campo? (s/n): ");
            if (entradaFoiEncerrada) {
                return;
            }
        }

        FormularioCadastro salvo = formularioService.criar(usuario, formulario);
        System.out.println("Formulário \"" + salvo.getTitulo() + "\" salvo com " + salvo.obterCampos().size() + " campo(s).");
    }

    private String escolherTipoCampo() {
        while (true) {
            System.out.println("Tipo de resposta: 1 - Texto, 2 - E-mail, 3 - CPF");
            String opcao = ler("Escolha: ");
            if (opcao == null) {
                return null;
            }
            switch (opcao) {
                case "1":
                    return "TEXTO";
                case "2":
                    return "EMAIL";
                case "3":
                    return "CPF";
                default:
                    System.out.println("Tipo inválido. Escolha 1, 2 ou 3.");
            }
        }
    }

    private boolean escolherObrigatoriedade() {
        return lerSimNao("Este campo é obrigatório? (s/n): ");
    }

    private void listarFormularios(Usuario usuario) {
        List<FormularioCadastro> formularios = formularioService.listar(usuario);
        if (formularios.isEmpty()) {
            System.out.println("Você ainda não criou formulários.");
            return;
        }
        System.out.println("Seus formulários:");
        for (int indice = 0; indice < formularios.size(); indice++) {
            FormularioCadastro formulario = formularios.get(indice);
            System.out.println((indice + 1) + " - " + formulario.getTitulo() + " (ID " + formulario.getId() + ")");
        }
    }

    private void preencherFormulario(Usuario usuario) {
        List<FormularioCadastro> formularios = formularioService.listar(usuario);
        if (formularios.isEmpty()) {
            System.out.println("Crie um formulário antes de preenchê-lo.");
            return;
        }
        for (int indice = 0; indice < formularios.size(); indice++) {
            System.out.println((indice + 1) + " - " + formularios.get(indice).getTitulo());
        }
        Integer escolha = lerNumero("Qual formulário deseja preencher? ");
        if (escolha == null) {
            return;
        }
        if (escolha < 1 || escolha > formularios.size()) {
            System.out.println("Número de formulário inválido.");
            return;
        }

        int formularioId = formularios.get(escolha - 1).getId();
        FormularioCadastro formulario = formularioService.buscar(usuario.getId(), formularioId)
                .orElseThrow(() -> new IllegalArgumentException("O formulário selecionado não está disponível."));
        System.out.println("\n" + formulario.getTitulo());
        for (CampoFormulario campo : formulario.obterCampos()) {
            while (true) {
                String valor = ler(campo.getRotulo() + ": ");
                if (valor == null) {
                    return;
                }
                campo.definirValor(valor);
                List<ErroValidacao> erros = campo.validarCampo();
                if (erros.isEmpty()) {
                    break;
                }
                exibirErros(erros);
            }
        }
        System.out.println(formularioService.enviar(usuario.getId(), formulario));
    }

    private String ler(String mensagem) {
        System.out.print(mensagem);
        return entrada.hasNextLine() ? entrada.nextLine() : null;
    }

    private Integer lerNumero(String mensagem) {
        while (true) {
            String valor = ler(mensagem);
            if (valor == null) {
                return null;
            }
            try {
                return Integer.parseInt(valor.trim());
            } catch (NumberFormatException erro) {
                System.out.println("Digite um número válido.");
            }
        }
    }

    private boolean lerSimNao(String mensagem) {
        while (true) {
            String valor = ler(mensagem);
            if (valor == null) {
                entradaFoiEncerrada = true;
                return false;
            }
            if (valor.equalsIgnoreCase("s")) {
                entradaFoiEncerrada = false;
                return true;
            }
            if (valor.equalsIgnoreCase("n")) {
                entradaFoiEncerrada = false;
                return false;
            }
            System.out.println("Responda com s ou n.");
        }
    }

    private void exibirErros(List<ErroValidacao> erros) {
        System.out.println("Não foi possível continuar:");
        for (ErroValidacao erro : erros) {
            System.out.println("- " + erro.obterDetalhes());
        }
    }

    private boolean entradaFoiEncerrada;
}
