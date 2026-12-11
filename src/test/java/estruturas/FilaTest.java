package estruturas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** 6 testes da Fila: FIFO, frente, bordas, reuso após esvaziar e iterador. */
class FilaTest {

    @Test
    void enqueueDequeueSegueFifo() {
        Fila<String> fila = new Fila<>();
        fila.enqueue("primeiro");
        fila.enqueue("segundo");
        fila.enqueue("terceiro");
        assertEquals("primeiro", fila.dequeue());
        assertEquals("segundo", fila.dequeue());
        assertEquals("terceiro", fila.dequeue());
        assertTrue(fila.isEmpty());
    }

    @Test
    void frontNaoRemove() {
        Fila<Integer> fila = new Fila<>();
        fila.enqueue(10);
        fila.enqueue(20);
        assertEquals(10, fila.front());
        assertEquals(10, fila.front());
        assertEquals(2, fila.size());
    }

    @Test
    void dequeueEFrontEmFilaVaziaLancanExcecao() {
        Fila<String> fila = new Fila<>();
        assertThrows(EstruturaVaziaException.class, fila::dequeue);
        assertThrows(EstruturaVaziaException.class, fila::front);
    }

    @Test
    void sizeEIsEmpty() {
        Fila<String> fila = new Fila<>();
        assertTrue(fila.isEmpty());
        fila.enqueue("a");
        fila.enqueue("b");
        assertFalse(fila.isEmpty());
        assertEquals(2, fila.size());
        fila.dequeue();
        assertEquals(1, fila.size());
    }

    @Test
    void enfileirarDepoisDeEsvaziarFunciona() {
        // Regressão: esvaziar a fila (cabeça e cauda ficam nulas) e
        // enfileirar de novo precisa voltar a funcionar normalmente.
        Fila<String> fila = new Fila<>();
        fila.enqueue("a");
        assertEquals("a", fila.dequeue());
        fila.enqueue("b");
        fila.enqueue("c");
        assertEquals("b", fila.front());
        assertEquals("b", fila.dequeue());
        assertEquals("c", fila.dequeue());
        assertTrue(fila.isEmpty());
    }

    @Test
    void iteradorPercorreDaFrenteAoFimSemRemover() {
        Fila<String> fila = new Fila<>();
        fila.enqueue("a");
        fila.enqueue("b");
        fila.enqueue("c");
        StringBuilder visto = new StringBuilder();
        for (String s : fila) {
            visto.append(s);
        }
        assertEquals("abc", visto.toString());
        assertEquals(3, fila.size());
        assertEquals("a", fila.front());
        assertFalse(new Fila<String>().iterator().hasNext());
    }
}
