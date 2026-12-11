package estruturas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

<<<<<<< HEAD
/** 6 testes da Pilha: LIFO, topo, bordas e exceções. */
class PilhaTest {

    @Test
    void pushPopSegueLifo() {
        Pilha<String> pilha = new Pilha<>();
        pilha.push("primeiro");
        pilha.push("segundo");
        pilha.push("terceiro");
        assertEquals("terceiro", pilha.pop());
        assertEquals("segundo", pilha.pop());
        assertEquals("primeiro", pilha.pop());
=======
/** Testes unitários da Pilha: ordem LIFO, consulta ao topo, tamanho e exceção de pilha vazia. */
class PilhaTest {

    @Test
    void pushEPopSeguemOrdemLifo() {
        Pilha<String> pilha = new Pilha<>();
        pilha.push("Livro 1");
        pilha.push("Livro 2");
        pilha.push("Livro 3");

        assertEquals("Livro 3", pilha.pop());
        assertEquals("Livro 2", pilha.pop());
        assertEquals("Livro 1", pilha.pop());
>>>>>>> dcb799380bd0f70de30d4426f56abf09d6aa2d37
        assertTrue(pilha.isEmpty());
    }

    @Test
<<<<<<< HEAD
    void topNaoRemove() {
        Pilha<Integer> pilha = new Pilha<>();
        pilha.push(7);
        pilha.push(8);
        assertEquals(8, pilha.top());
        assertEquals(8, pilha.top()); // chamar top duas vezes não muda nada
=======
    void topConsultaUltimoElementoSemRemover() {
        Pilha<Integer> pilha = new Pilha<>();
        pilha.push(10);
        pilha.push(20);

        assertEquals(20, pilha.top());
        assertEquals(20, pilha.top());
>>>>>>> dcb799380bd0f70de30d4426f56abf09d6aa2d37
        assertEquals(2, pilha.size());
    }

    @Test
<<<<<<< HEAD
    void popETopEmPilhaVaziaLancanExcecao() {
        Pilha<String> pilha = new Pilha<>();
=======
    void popETopEmPilhaVaziaLancamExcecao() {
        Pilha<String> pilha = new Pilha<>();

>>>>>>> dcb799380bd0f70de30d4426f56abf09d6aa2d37
        assertThrows(EstruturaVaziaException.class, pilha::pop);
        assertThrows(EstruturaVaziaException.class, pilha::top);
    }

    @Test
<<<<<<< HEAD
    void sizeEIsEmpty() {
        Pilha<String> pilha = new Pilha<>();
        assertTrue(pilha.isEmpty());
        assertEquals(0, pilha.size());
        pilha.push("a");
        assertFalse(pilha.isEmpty());
        assertEquals(1, pilha.size());
        pilha.pop();
        assertTrue(pilha.isEmpty());
    }

    @Test
    void empilharDepoisDeEsvaziarFunciona() {
        Pilha<String> pilha = new Pilha<>();
        pilha.push("a");
        pilha.pop();
        pilha.push("b");
        assertEquals("b", pilha.pop());
        assertTrue(pilha.isEmpty());
    }

    @Test
    void pilhaGenericaAceitaTiposDiferentes() {
        Pilha<Double> pilha = new Pilha<>();
        pilha.push(1.5);
        pilha.push(2.5);
        assertEquals(2.5, pilha.pop());
        assertEquals(1.5, pilha.pop());
=======
    void sizeEIsEmptyAcompanhamAlteracoes() {
        Pilha<String> pilha = new Pilha<>();
        assertTrue(pilha.isEmpty());
        assertEquals(0, pilha.size());

        pilha.push("Dom Casmurro");
        assertFalse(pilha.isEmpty());
        assertEquals(1, pilha.size());

        pilha.pop();
        assertTrue(pilha.isEmpty());
        assertEquals(0, pilha.size());
    }

    @Test
    void empilharAposEsvaziarFuncionaNormalmente() {
        Pilha<String> pilha = new Pilha<>();
        pilha.push("A");
        pilha.pop();

        pilha.push("B");
        assertEquals("B", pilha.top());
        assertEquals("B", pilha.pop());
        assertTrue(pilha.isEmpty());
>>>>>>> dcb799380bd0f70de30d4426f56abf09d6aa2d37
    }
}
