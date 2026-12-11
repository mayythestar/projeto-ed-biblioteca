package modelo;

/** Aluno: até 3 empréstimos simultâneos. */
public class Aluno extends Usuario {

    public Aluno(String nome, String matricula) {
        super(nome, matricula);
    }

    @Override
    public int getLimiteEmprestimos() {
        return 3;
    }
}
