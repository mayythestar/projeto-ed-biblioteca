package estruturas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;

/** 7 testes da Lista: operações básicas, bordas e exceções. */
class ListaTest {

    @Test
    void addNoFimGetESize() {
        Lista<String> lista = new Lista<>();
        assertTrue(lista.isEmpty());
        lista.add("a");
        lista.add("b");
        lista.add("c");
        assertEquals(3, lista.size());
        assertFalse(lista.isEmpty());
        assertEquals("a", lista.get(0));
        assertEquals("b", lista.get(1));
        assertEquals("c", lista.get(2));
    }

    @Test
    void addEmPosicaoIntermediariaEInicioEFim() {
        Lista<Integer> lista = new Lista<>();
        lista.add(1);
        lista.add(3);
        lista.add(1, 2);       // meio
        lista.add(0, 0);       // início
        lista.add(4, 4);       // fim (índice == size)
        assertEquals(List.of(0, 1, 2, 3, 4), paraLista(lista));
    }

    @Test
    void setDevolveAntigoESubstitui() {
        Lista<String> lista = new Lista<>();
        lista.add("x");
        lista.add("y");
        assertEquals("x", lista.set(0, "z"));
        assertEquals("z", lista.get(0));
        assertEquals("y", lista.get(1));
    }

    @Test
    void removeInicioMeioEFim() {
        Lista<String> lista = new Lista<>();
        lista.add("a");
        lista.add("b");
        lista.add("c");
        lista.add("d");
        assertEquals("a", lista.remove(0));
        assertEquals("c", lista.remove(1));
        assertEquals("d", lista.remove(1));
        assertEquals(1, lista.size());
        assertEquals("b", lista.get(0));
    }

    @Test
    void iteratorPercorreNaOrdem() {
        Lista<Integer> lista = new Lista<>();
        lista.add(10);
        lista.add(20);
        lista.add(30);
        assertEquals(List.of(10, 20, 30), paraLista(lista));
        // Iterar uma lista vazia não devolve nada (e não quebra).
        assertEquals(List.of(), paraLista(new Lista<>()));
    }

    @Test
    void bordasELancamExcecao() {
        Lista<String> vazia = new Lista<>();
        assertThrows(EstruturaVaziaException.class, () -> vazia.get(0));
        assertThrows(EstruturaVaziaException.class, () -> vazia.remove(0));
        assertThrows(EstruturaVaziaException.class, () -> vazia.set(0, "x"));

        Lista<String> lista = new Lista<>();
        lista.add("a");
        assertThrows(IndexOutOfBoundsException.class, () -> lista.get(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> lista.get(1));
        assertThrows(IndexOutOfBoundsException.class, () -> lista.add(2, "b"));
        assertThrows(IndexOutOfBoundsException.class, () -> lista.remove(5));
    }

    @Test
    void iteradorAlemDoFimLancaExcecao() {
        Lista<String> lista = new Lista<>();
        lista.add("a");
        Iterator<String> it = lista.iterator();
        assertEquals("a", it.next());
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next);
    }

    /** Converte a Lista para java.util.List, usando o iterador. */
    private static <E> List<E> paraLista(Lista<E> lista) {
        List<E> resultado = new ArrayList<>();
        for (E elemento : lista) {
            resultado.add(elemento);
        }
        return resultado;
    }
}
