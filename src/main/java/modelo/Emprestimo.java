package modelo;

import java.time.LocalDate;

/**
 * Um empréstimo: um livro, um usuário e a data. Enquanto não for
 * devolvido, conta no limite de empréstimos do usuário.
 */
public class Emprestimo {

    private final Livro livro;
    private final Usuario usuario;
    private final LocalDate dataEmprestimo;
    private boolean devolvido;

    public Emprestimo(Livro livro, Usuario usuario) {
        this.livro = livro;
        this.usuario = usuario;
        this.dataEmprestimo = LocalDate.now();
        this.devolvido = false;
    }

    public Livro getLivro() {
        return livro;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public LocalDate getDataEmprestimo() {
        return dataEmprestimo;
    }

    public boolean isDevolvido() {
        return devolvido;
    }

    public boolean isAtivo() {
        return !devolvido;
    }

    public void marcarDevolvido() {
        this.devolvido = true;
    }

    @Override
    public String toString() {
        return String.format("\"%s\" → %s, em %s%s",
                livro.getTitulo(), usuario, dataEmprestimo,
                devolvido ? " (devolvido)" : " (ativo)");
    }
}
