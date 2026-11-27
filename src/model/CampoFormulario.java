package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import model.validacao.ErroValidacao;
import model.validacao.RegraValidacao;
import model.validacao.validacoes.ValidadorObrigatorio;

public class CampoFormulario {
    private int id;
    private String nome;
    private String rotulo;
    private String valor;
    private final List<RegraValidacao> listaRegraValidacao;

    public CampoFormulario(String nome, String rotulo, String valor) {
        this(0, nome, rotulo, valor);
    }

    public CampoFormulario(int id, String nome, String rotulo, String valor) {
        this.id = id;
        this.nome = Objects.requireNonNull(nome, "O nome do campo é obrigatório.");
        this.rotulo = Objects.requireNonNull(rotulo, "O rótulo do campo é obrigatório.");
        this.valor = valor;
        this.listaRegraValidacao = new ArrayList<>();
    }

    public void definirValor(String novoValor) {
        valor = novoValor;
    }

    public String obterValor() {
        return valor;
    }

    public void adicionarRegra(RegraValidacao regra) {
        listaRegraValidacao.add(Objects.requireNonNull(regra, "A regra de validação é obrigatória."));
    }

    public List<ErroValidacao> validarCampo() {
        List<ErroValidacao> erros = new ArrayList<>();
        boolean vazio = valor == null || valor.isBlank();

        if (vazio) {
            for (RegraValidacao regra : listaRegraValidacao) {
                if (regra instanceof ValidadorObrigatorio && !Boolean.TRUE.equals(regra.validar(valor))) {
                    erros.add(new ErroValidacao(rotulo, regra.getMensagemErro()));
                }
            }
            return Collections.unmodifiableList(erros);
        }

        for (RegraValidacao regra : listaRegraValidacao) {
            if (!Boolean.TRUE.equals(regra.validar(valor))) {
                erros.add(new ErroValidacao(rotulo, regra.getMensagemErro()));
            }
        }
        return Collections.unmodifiableList(erros);
    }

    public List<RegraValidacao> obterRegras() {
        return Collections.unmodifiableList(listaRegraValidacao);
    }

    public int getId() {
        return id;
    }

    public void definirId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("O identificador do campo não pode ser negativo.");
        }
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public String getRotulo() {
        return rotulo;
    }

    public String getValor() {
        return valor;
    }
}
