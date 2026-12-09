package estruturas;

import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Fila genérica (FIFO — o primeiro a entrar é o primeiro a sair),
 * implementada do zero com nós encadeados e referências para a
 * cabeça e para a cauda.
 *
 * <p>Por que nós com cabeça e cauda (e não arranjo circular)?
 * Enqueue e dequeue são O(1) sem precisar deslocar elementos nem
 * redimensionar arranjo, e a fila cresce sem limite pré-definido —
 * o tamanho da fila de reservas de um livro varia muito.</p>
 */
public class Fila<E> implements Iterable<E> {

    /** Nó da fila (simplesmente encadeado: só o próximo importa). */
    private static class No<E> {
        E elemento;
        No<E> proximo;

        No(E elemento) {
            this.elemento = elemento;
        }
    }

    private No<E> cabeca; // próximo a sair
    private No<E> cauda;  // último a entrar
    private int tamanho;

    public Fila() {
        this.cabeca = null;
        this.cauda = null;
        this.tamanho = 0;
    }

    /** Enfileira no fim. Custo: O(1). */
    public void enqueue(E elemento) {
        No<E> novo = new No<>(elemento);
        if (isEmpty()) {
            cabeca = novo;
        } else {
            cauda.proximo = novo;
        }
        cauda = novo;
        tamanho++;
    }

    /**
     * Desenfileira e devolve o elemento da frente.
     * Custo: O(1). Lança EstruturaVaziaException se vazia.
     */
    public E dequeue() {
        if (isEmpty()) {
            throw new EstruturaVaziaException("A fila está vazia.");
        }
        E elemento = cabeca.elemento;
        cabeca = cabeca.proximo;
        tamanho--;
        if (tamanho == 0) {
            // Fila vazia: a cauda não pode continuar apontando para o
            // nó removido (evita referência pendurada e deixa o estado
            // consistente: cabeça e cauda ambas nulas).
            cauda = null;
        }
        return elemento;
    }

    /**
     * Devolve o elemento da frente sem removê-lo.
     * Custo: O(1). Lança EstruturaVaziaException se vazia.
     */
    public E front() {
        if (isEmpty()) {
            throw new EstruturaVaziaException("A fila está vazia.");
        }
        return cabeca.elemento;
    }

    public int size() {
        return tamanho;
    }

    public boolean isEmpty() {
        return tamanho == 0;
    }

    /**
     * Percorre a fila da frente para o fim, sem remover nada: O(n).
     * Usado, por exemplo, para saber se alguém já está na fila de
     * reservas de um livro.
     */
    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private No<E> atual = cabeca;

            @Override
            public boolean hasNext() {
                return atual != null;
            }

            @Override
            public E next() {
                if (atual == null) {
                    throw new NoSuchElementException("Não há mais elementos na fila.");
                }
                E elemento = atual.elemento;
                atual = atual.proximo;
                return elemento;
            }
        };
    }
}
