package estruturas;

/**
 * Pilha genérica (LIFO — o último a entrar é o primeiro a sair),
 * implementada do zero sobre a Lista&lt;E&gt; do projeto.
 *
 * <p>Por que sobre a Lista? push/pop/top operam sempre no fim da
 * lista, onde a lista duplamente encadeada é O(1). Reutilizar a
 * Lista evita duplicar a lógica de nós e de encadeamento — a Pilha
 * é só uma “visão” restrita da lista (só o topo é acessível).</p>
 */
public class Pilha<E> {

    private final Lista<E> elementos = new Lista<>();

    /** Empilha. Custo: O(1). */
    public void push(E elemento) {
        elementos.add(elemento);
    }

    /**
     * Desempilha e devolve o elemento do topo.
     * Custo: O(1). Lança EstruturaVaziaException se vazia.
     */
    public E pop() {
        if (isEmpty()) {
            throw new EstruturaVaziaException("A pilha está vazia.");
        }
        return elementos.remove(elementos.size() - 1);
    }

    /**
     * Devolve o elemento do topo sem removê-lo.
     * Custo: O(1). Lança EstruturaVaziaException se vazia.
     */
    public E top() {
        if (isEmpty()) {
            throw new EstruturaVaziaException("A pilha está vazia.");
        }
        return elementos.get(elementos.size() - 1);
    }

    public int size() {
        return elementos.size();
    }

    public boolean isEmpty() {
        return elementos.isEmpty();
    }
}
