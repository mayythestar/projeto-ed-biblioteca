package servico;

import estruturas.Lista;
import modelo.Aluno;
import modelo.Livro;
import modelo.Professor;
import modelo.Usuario;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/** 22 testes do serviço: regras de empréstimo, reservas, carrinho e CSV. */
class BibliotecaTest {

    private static final String M_ANA = "202600000001";
    private static final String M_BRUNO = "202600000002";
    private static final String M_CARLA = "202600000003";

    private Usuario ana() {
        return new Aluno("Ana", M_ANA);
    }

    private Usuario bruno() {
        return new Aluno("Bruno", M_BRUNO);
    }

    private Usuario carla() {
        return new Aluno("Carla", M_CARLA);
    }

    private Biblioteca bibliotecaComUmLivro() {
        Biblioteca b = new Biblioteca();
        b.cadastrarLivro("Dom Casmurro", "Machado de Assis", 1899, 1);
        return b;
    }

    // ----- empréstimo básico -----

    @Test
    void emprestarReduzDisponibilidadeERegistraEmprestimo() {
        Biblioteca b = bibliotecaComUmLivro();
        Livro livro = b.buscarPorTitulo("Casmurro").get(0);
        String msg = b.emprestar(livro.getCodigo(), ana());
        assertTrue(msg.contains("Empréstimo feito"));
        assertEquals(0, livro.getExemplaresDisponiveis());
        assertEquals(1, b.listarEmprestimosAtivos().size());
    }

    @Test
    void emprestarLivroInexistenteAvisaSemQuebrar() {
        Biblioteca b = bibliotecaComUmLivro();
        assertTrue(b.emprestar(9999, ana()).contains("não encontrado"));
        assertEquals(0, b.listarEmprestimosAtivos().size());
    }

    @Test
    void mesmoUsuarioNaoPegaDoisExemplaresDoMesmoLivro() {
        Biblioteca b = new Biblioteca();
        Livro livro = b.cadastrarLivro("Livro com dois exemplares", "Autor", 2000, 2);
        b.emprestar(livro.getCodigo(), ana());
        String msg = b.emprestar(livro.getCodigo(), ana());
        assertTrue(msg.contains("já está com"));
        assertEquals(1, livro.getExemplaresDisponiveis());
        assertEquals(1, b.listarEmprestimosAtivos().size());
    }

    // ----- reservas (Fila) -----

    @Test
    void emprestarLivroIndisponivelCriaReservaNaFila() {
        Biblioteca b = bibliotecaComUmLivro();
        Livro livro = b.buscarPorTitulo("Casmurro").get(0);
        b.emprestar(livro.getCodigo(), ana());
        String msg = b.emprestar(livro.getCodigo(), bruno());
        assertTrue(msg.contains("fila de reservas"));
        assertEquals(1, livro.getTotalReservas());
        assertEquals("Bruno", livro.getReservas().front().getNome());
        assertEquals(1, b.listarEmprestimosAtivos().size());
    }

    @Test
    void filaDeReservasEhFifo() {
        Biblioteca b = bibliotecaComUmLivro();
        Livro livro = b.buscarPorTitulo("Casmurro").get(0);
        b.emprestar(livro.getCodigo(), ana());
        b.emprestar(livro.getCodigo(), bruno());
        b.emprestar(livro.getCodigo(), carla());
        assertEquals("Bruno", livro.getReservas().front().getNome());
        assertEquals("Bruno", livro.getReservas().dequeue().getNome());
        assertEquals("Carla", livro.getReservas().front().getNome());
    }

    @Test
    void mesmaPessoaNaoEntraDuasVezesNaFila() {
        Biblioteca b = bibliotecaComUmLivro();
        Livro livro = b.buscarPorTitulo("Casmurro").get(0);
        b.emprestar(livro.getCodigo(), ana());
        b.emprestar(livro.getCodigo(), bruno());
        String msg1 = b.emprestar(livro.getCodigo(), bruno());
        String msg2 = b.reservar(livro.getCodigo(), bruno());
        assertTrue(msg1.contains("já está na fila"));
        assertTrue(msg2.contains("já está na fila"));
        assertEquals(1, livro.getTotalReservas());
    }

    @Test
    void reservarLivroDisponivelOrientaEmprestarDireto() {
        Biblioteca b = bibliotecaComUmLivro();
        Livro livro = b.buscarPorTitulo("Casmurro").get(0);
        String msg = b.reservar(livro.getCodigo(), ana());
        assertTrue(msg.contains("disponível"));
        assertEquals(0, livro.getTotalReservas());
    }

    @Test
    void primeiroDaFilaComExemplarDisponivelEOrientadoAEmprestar() {
        Biblioteca b = bibliotecaComUmLivro();
        Livro livro = b.buscarPorTitulo("Casmurro").get(0);
        b.emprestar(livro.getCodigo(), ana());
        b.emprestar(livro.getCodigo(), bruno());      // Bruno reserva
        b.devolver(livro.getCodigo(), M_ANA);
        b.repor();                                    // há exemplar e Bruno é o primeiro
        String msg = b.reservar(livro.getCodigo(), bruno());
        assertTrue(msg.contains("primeiro da fila"));
        assertEquals(1, livro.getTotalReservas());    // não duplicou
    }

    @Test
    void reservaAtendidaSaiDaFilaAoRetirarOLivro() {
        Biblioteca b = bibliotecaComUmLivro();
        Livro livro = b.buscarPorTitulo("Casmurro").get(0);
        b.emprestar(livro.getCodigo(), ana());
        b.emprestar(livro.getCodigo(), bruno());      // Bruno reserva
        b.devolver(livro.getCodigo(), M_ANA);
        b.repor();
        String msg = b.emprestar(livro.getCodigo(), bruno());
        assertTrue(msg.contains("Empréstimo feito"));
        assertEquals(0, livro.getTotalReservas());    // saiu da fila
        assertEquals(1, b.listarEmprestimosAtivos().size());
    }

    @Test
    void ninguemFuraAFilaDeReservas() {
        Biblioteca b = bibliotecaComUmLivro();
        Livro livro = b.buscarPorTitulo("Casmurro").get(0);
        b.emprestar(livro.getCodigo(), ana());
        b.emprestar(livro.getCodigo(), bruno());      // Bruno é o primeiro da fila
        b.devolver(livro.getCodigo(), M_ANA);
        b.repor();                                    // exemplar disponível de novo

        String msg = b.emprestar(livro.getCodigo(), carla());   // tenta furar
        assertTrue(msg.contains("fila de reservas"));
        assertEquals(0, b.listarEmprestimosAtivos().size());
        assertEquals(2, livro.getTotalReservas());
        assertEquals("Bruno", livro.getReservas().front().getNome());

        assertTrue(b.emprestar(livro.getCodigo(), bruno()).contains("Empréstimo feito"));
        assertEquals("Carla", livro.getReservas().front().getNome());
    }

    // ----- devolução e carrinho (Pilha) -----

    @Test
    void devolverEmpilhaNoCarrinhoEAvisaProximoDaFila() {
        Biblioteca b = bibliotecaComUmLivro();
        Livro livro = b.buscarPorTitulo("Casmurro").get(0);
        b.emprestar(livro.getCodigo(), ana());
        b.emprestar(livro.getCodigo(), bruno());
        String msg = b.devolver(livro.getCodigo(), M_ANA);
        assertTrue(msg.contains("carrinho de reposição"));
        assertTrue(msg.contains("Bruno"));
        assertEquals(1, b.getTotalNoCarrinho());
        assertEquals(0, b.listarEmprestimosAtivos().size());
        // O exemplar só volta ao acervo ao repor — não na devolução.
        assertEquals(0, livro.getExemplaresDisponiveis());
    }

    @Test
    void devolverIdentificaPelaMatriculaEntreHomonimos() {
        Biblioteca b = new Biblioteca();
        Livro l1 = b.cadastrarLivro("Livro A", "Autor", 2000, 1);
        Usuario joao1 = new Aluno("João Silva", "202600000010");
        Usuario joao2 = new Aluno("João Silva", "202600000011");
        b.emprestar(l1.getCodigo(), joao1);
        // O outro João (outra matrícula) não consegue devolver o livro do primeiro.
        String msg = b.devolver(l1.getCodigo(), "202600000011");
        assertTrue(msg.contains("Nenhum empréstimo ativo"));
        assertEquals(1, b.listarEmprestimosAtivos().size());
        assertTrue(b.devolver(l1.getCodigo(), "202600000010").contains("Devolução feita"));
        assertNotNull(joao2);
    }

    @Test
    void reporDesempilhaDoTopoEDevolveAoAcervo() {
        Biblioteca b = new Biblioteca();
        Livro l1 = b.cadastrarLivro("Livro A", "Autor A", 2000, 1);
        Livro l2 = b.cadastrarLivro("Livro B", "Autor B", 2001, 1);
        b.emprestar(l1.getCodigo(), ana());
        b.emprestar(l2.getCodigo(), ana());
        b.devolver(l1.getCodigo(), M_ANA);
        b.devolver(l2.getCodigo(), M_ANA);
        // Pilha: o último devolvido (Livro B) é o primeiro reposto.
        Livro reposto = b.repor();
        assertEquals("Livro B", reposto.getTitulo());
        assertEquals(1, reposto.getExemplaresDisponiveis());
        assertEquals(1, b.getTotalNoCarrinho());
        assertEquals("Livro A", b.repor().getTitulo());
        assertEquals(0, b.getTotalNoCarrinho());
        assertNull(b.repor()); // carrinho vazio agora
    }

    @Test
    void reporComCarrinhoVazioRetornaNull() {
        Biblioteca b = new Biblioteca();
        assertNull(b.repor());
        assertNull(b.verTopoCarrinho());
        assertEquals(0, b.getTotalNoCarrinho());
    }

    @Test
    void devolverSemEmprestimoAtivoNaoQuebra() {
        Biblioteca b = bibliotecaComUmLivro();
        Livro livro = b.buscarPorTitulo("Casmurro").get(0);
        String msg = b.devolver(livro.getCodigo(), "999");
        assertTrue(msg.contains("Nenhum empréstimo ativo"));
        assertEquals(0, b.getTotalNoCarrinho());
    }

    @Test
    void listarEmprestimosAtivosExcluiDevolvidos() {
        Biblioteca b = bibliotecaComUmLivro();
        Livro livro = b.buscarPorTitulo("Casmurro").get(0);
        b.emprestar(livro.getCodigo(), ana());
        assertEquals(1, b.listarEmprestimosAtivos().size());
        b.devolver(livro.getCodigo(), M_ANA);
        assertTrue(b.listarEmprestimosAtivos().isEmpty());
        assertEquals(0, b.contarEmprestimosAtivosDe(ana()));
    }

    // ----- limites e identidade -----

    @Test
    void alunoTemLimiteDeTresEmprestimos() {
        Biblioteca b = new Biblioteca();
        Usuario ana = ana();
        for (int i = 1; i <= 4; i++) {
            b.cadastrarLivro("Livro " + i, "Autor", 2000, 1);
        }
        for (int i = 0; i < 3; i++) {
            Livro livro = b.getAcervo().get(i);
            assertTrue(b.emprestar(livro.getCodigo(), ana).contains("Empréstimo feito"));
        }
        Livro quarto = b.getAcervo().get(3);
        assertTrue(b.emprestar(quarto.getCodigo(), ana).contains("limite"));
        assertEquals(3, b.listarEmprestimosAtivos().size());
    }

    @Test
    void professorTemLimiteMaiorQueAluno() {
        assertEquals(5, new Professor("Prof", "202600000099").getLimiteEmprestimos());
        assertEquals(3, new Aluno("Ana", M_ANA).getLimiteEmprestimos());
    }

    @Test
    void mesmaMatriculaNaoBurlaLimiteTrocandoDeTipo() {
        Biblioteca b = new Biblioteca();
        for (int i = 1; i <= 4; i++) {
            b.cadastrarLivro("Livro " + i, "Autor", 2000, 1);
        }
        Usuario comoAluna = Biblioteca.criarUsuario("Ana", M_ANA, "aluno");
        for (int i = 0; i < 3; i++) {
            b.emprestar(b.getAcervo().get(i).getCodigo(), comoAluna);
        }
        // Mesma matrícula, agora dizendo ser professora: vale o cadastro original.
        Usuario comoProfessora = Biblioteca.criarUsuario("Ana", M_ANA, "professor");
        String msg = b.emprestar(b.getAcervo().get(3).getCodigo(), comoProfessora);
        assertTrue(msg.contains("limite"));
        assertEquals(3, b.listarEmprestimosAtivos().size());
    }

    // ----- acervo, busca, CSV e validações -----

    @Test
    void buscarPorTituloIgnoraMaiusculasEMinusculas() {
        Biblioteca b = bibliotecaComUmLivro();
        Lista<Livro> achados = b.buscarPorTitulo("casmurro");
        assertEquals(1, achados.size());
        assertTrue(b.buscarPorTitulo("inexistente").isEmpty());
    }

    @Test
    void carregarCsvIgnoraLinhasMalformadas() throws IOException {
        Path csv = Files.createTempFile("livros", ".csv");
        Files.writeString(csv, "titulo;autor;ano;exemplares\n"
                + "Livro Bom;Autor;2000;2\n"
                + "linha sem ponto e vírgula suficiente\n"
                + "Livro Ruim;Autor;ano-invalido;1\n"
                + "Sem Autor; ;2000;1\n");
        Biblioteca b = new Biblioteca();
        int carregados = b.carregarCsv(csv);
        assertEquals(1, carregados);
        assertEquals(1, b.getTotalLivros());
    }

    @Test
    void cadastroInvalidoLancaExcecao() {
        Biblioteca b = new Biblioteca();
        assertThrows(IllegalArgumentException.class, () -> b.cadastrarLivro(" ", "Autor", 2000, 1));
        assertThrows(IllegalArgumentException.class, () -> b.cadastrarLivro("Titulo", "Autor", 2000, 0));
        assertThrows(IllegalArgumentException.class, () -> new Aluno("Ana", " "));
        assertThrows(IllegalArgumentException.class, () -> new Aluno(" ", M_ANA));
        assertEquals(0, b.getTotalLivros());
    }
}
