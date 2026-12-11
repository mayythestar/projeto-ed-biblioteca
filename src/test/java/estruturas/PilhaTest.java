package estruturas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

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
        assertTrue(pilha.isEmpty());
    }

    @Test
    void topNaoRemove() {
        Pilha<Integer> pilha = new Pilha<>();
        pilha.push(7);
        pilha.push(8);
        assertEquals(8, pilha.top());
        assertEquals(8, pilha.top()); // chamar top duas vezes não muda nada
        assertEquals(2, pilha.size());
    }

    @Test
    void popETopEmPilhaVaziaLancanExcecao() {
        Pilha<String> pilha = new Pilha<>();
        assertThrows(EstruturaVaziaException.class, pilha::pop);
        assertThrows(EstruturaVaziaException.class, pilha::top);
    }

    @Test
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
    }
}
