package modelo;

/** Professor: até 5 empréstimos simultâneos. */
public class Professor extends Usuario {

    public Professor(String nome, String matricula) {
        super(nome, matricula);
    }

    @Override
    public int getLimiteEmprestimos() {
        return 5;
    }
}
