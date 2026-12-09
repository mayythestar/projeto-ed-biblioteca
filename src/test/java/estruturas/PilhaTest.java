package estruturas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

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
        assertTrue(pilha.isEmpty());
    }

    @Test
    void topConsultaUltimoElementoSemRemover() {
        Pilha<Integer> pilha = new Pilha<>();
        pilha.push(10);
        pilha.push(20);

        assertEquals(20, pilha.top());
        assertEquals(20, pilha.top());
        assertEquals(2, pilha.size());
    }

    @Test
    void popETopEmPilhaVaziaLancamExcecao() {
        Pilha<String> pilha = new Pilha<>();

        assertThrows(EstruturaVaziaException.class, pilha::pop);
        assertThrows(EstruturaVaziaException.class, pilha::top);
    }

    @Test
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
    }
}
