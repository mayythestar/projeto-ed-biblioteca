package modelo;

/**
 * Quem pega livros emprestados. Classe abstrata: o limite de
 * empréstimos simultâneos depende do tipo de usuário — um aluno
 * pode ter menos livros de uma vez do que um professor. A hierarquia
 * é: Usuario (abstrata) → Aluno e Professor.
 *
 * <p>A identidade do usuário é a matrícula: dois usuários com o mesmo
 * nome, mas matrículas diferentes, são pessoas diferentes.</p>
 */
public abstract class Usuario {

    private final String nome;
    private final String matricula;

    protected Usuario(String nome, String matricula) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome do usuário não pode ser vazio.");
        }
        if (matricula == null || matricula.isBlank()) {
            throw new IllegalArgumentException("A matrícula do usuário não pode ser vazia.");
        }
        this.nome = nome.trim();
        this.matricula = matricula.trim();
    }

    public String getNome() {
        return nome;
    }

    public String getMatricula() {
        return matricula;
    }

    /** Quantos empréstimos ativos este tipo de usuário pode ter. */
    public abstract int getLimiteEmprestimos();

    /** O usuário ainda pode pegar mais um livro emprestado? */
    public boolean podeEmprestar(int emprestimosAtivos) {
        return emprestimosAtivos < getLimiteEmprestimos();
    }

    /** Mesma pessoa = mesma matrícula. */
    public boolean mesmaPessoaQue(Usuario outro) {
        return outro != null && matricula.equals(outro.matricula);
    }

    @Override
    public String toString() {
        return nome + " (" + matricula + ")";
    }
}
