package modelo;

import estruturas.Fila;

/**
 * Um item do acervo da biblioteca.
 *
 * <p>Cada livro tem seus próprios exemplares e a sua própria fila de
 * reservas: quem reserva primeiro é o primeiro atendido quando um
 * exemplar volta (FIFO). A fila mora no livro porque a reserva é
 * sempre de UM livro específico, não da biblioteca inteira.</p>
 */
public class Livro {

    private static int proximoCodigo = 1;

    private final int codigo;
    private final String titulo;
    private final String autor;
    private final int ano;
    private final int totalExemplares;
    private int exemplaresDisponiveis;
    private final Fila<Usuario> reservas = new Fila<>();

    public Livro(String titulo, String autor, int ano, int totalExemplares) {
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("O título não pode ser vazio.");
        }
        if (totalExemplares < 1) {
            throw new IllegalArgumentException("O livro precisa de ao menos 1 exemplar.");
        }
        if (autor == null || autor.isBlank()) {
            throw new IllegalArgumentException("O autor não pode ser vazio.");
        }
        if (ano < 1) {
            throw new IllegalArgumentException("O ano deve ser positivo.");
        }
        this.codigo = proximoCodigo++;
        this.titulo = titulo.trim();
        this.autor = autor.trim();
        this.ano = ano;
        this.totalExemplares = totalExemplares;
        this.exemplaresDisponiveis = totalExemplares;
    }

    public int getCodigo() {
        return codigo;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getAutor() {
        return autor;
    }

    public int getAno() {
        return ano;
    }

    public int getTotalExemplares() {
        return totalExemplares;
    }

    public int getExemplaresDisponiveis() {
        return exemplaresDisponiveis;
    }

    /** Há ao menos um exemplar pronto para empréstimo. */
    public boolean isDisponivel() {
        return exemplaresDisponiveis > 0;
    }

    /** Retira um exemplar do acervo para empréstimo. */
    public void retirarExemplar() {
        if (!isDisponivel()) {
            throw new IllegalStateException("Não há exemplares disponíveis de \"" + titulo + "\".");
        }
        exemplaresDisponiveis--;
    }

    /** Devolve um exemplar ao acervo (só chamado ao repor do carrinho). */
    public void reporExemplar() {
        if (exemplaresDisponiveis >= totalExemplares) {
            throw new IllegalStateException("Todos os exemplares de \"" + titulo + "\" já estão no acervo.");
        }
        exemplaresDisponiveis++;
    }

    /** Fila de reservas deste livro (usuários, na ordem de chegada). */
    public Fila<Usuario> getReservas() {
        return reservas;
    }

    public int getTotalReservas() {
        return reservas.size();
    }

    @Override
    public String toString() {
        return String.format("#%d \"%s\" — %s (%d) | %d/%d disponíveis | %d na fila de reservas",
                codigo, titulo, autor, ano, exemplaresDisponiveis, totalExemplares, reservas.size());
    }
}
