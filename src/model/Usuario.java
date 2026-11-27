package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Usuario {
    private int id;
    private String nomeCompleto;
    private String cpf;
    private String email;
    private final List<FormularioCadastro> formularios;

    public Usuario(int id, String nomeCompleto, String cpf, String email) {
        this.id = id;
        this.nomeCompleto = nomeCompleto;
        this.cpf = cpf;
        this.email = email;
        this.formularios = new ArrayList<>();
    }

    public void adicionarFormulario(FormularioCadastro formulario) {
        formularios.add(Objects.requireNonNull(formulario, "O formulário é obrigatório."));
    }

    public void definirFormularios(List<FormularioCadastro> formularios) {
        this.formularios.clear();
        this.formularios.addAll(Objects.requireNonNull(formularios, "A lista de formulários é obrigatória."));
    }

    public List<FormularioCadastro> obterFormularios() {
        return Collections.unmodifiableList(formularios);
    }

    public String obterDados() {
        return "ID: " + id
                + "\nNome: " + nomeCompleto
                + "\nE-mail: " + email
                + "\nCPF: " + cpf;
    }

    public int getId() {
        return id;
    }

    public void definirId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("O identificador do usuário não pode ser negativo.");
        }
        this.id = id;
    }

    public String getNomeCompleto() {
        return nomeCompleto;
    }

    public String getCpf() {
        return cpf;
    }

    public String getEmail() {
        return email;
    }
}
