package estruturas;

import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Lista genérica duplamente encadeada, implementada do zero.
 *
 * <p>Por que duplamente encadeada (e não arranjo)? Remover o último
 * elemento — operação usada por Pilha.pop() — é O(1) quando cada nó
 * conhece o anterior; numa lista simplesmente encadeada seria O(n).
 * O preço é um ponteiro a mais por nó.</p>
 *
 * <p>Não usa nenhuma coleção de java.util internamente (só a
 * interface Iterator, exigida pelo contrato Iterable).</p>
 */
public class Lista<E> implements Iterable<E> {

    /** Nó da lista duplamente encadeada. */
    private static class No<E> {
        E elemento;
        No<E> anterior;
        No<E> proximo;

        No(E elemento) {
            this.elemento = elemento;
        }
    }

    private No<E> inicio;
    private No<E> fim;
    private int tamanho;

    public Lista() {
        this.inicio = null;
        this.fim = null;
        this.tamanho = 0;
    }

    /** Adiciona no fim da lista. Custo: O(1) — há referência para o fim. */
    public void add(E elemento) {
        No<E> novo = new No<>(elemento);
        if (isEmpty()) {
            inicio = novo;
            fim = novo;
        } else {
            novo.anterior = fim;
            fim.proximo = novo;
            fim = novo;
        }
        tamanho++;
    }

    /**
     * Insere na posição {@code indice} (0 &le; indice &le; size()).
     * Custo: O(n) — é preciso caminhar até a posição.
     */
    public void add(int indice, E elemento) {
        validarIndiceParaInsercao(indice);
        if (indice == tamanho) {
            add(elemento);
            return;
        }
        No<E> atual = noEm(indice);
        No<E> novo = new No<>(elemento);
        novo.proximo = atual;
        novo.anterior = atual.anterior;
        if (atual.anterior == null) {
            inicio = novo;
        } else {
            atual.anterior.proximo = novo;
        }
        atual.anterior = novo;
        tamanho++;
    }

    /** Devolve o elemento da posição {@code indice}. Custo: O(n). */
    public E get(int indice) {
        return noEm(indice).elemento;
    }

    /**
     * Substitui o elemento da posição {@code indice} e devolve o antigo.
     * Custo: O(n).
     */
    public E set(int indice, E elemento) {
        No<E> no = noEm(indice);
        E antigo = no.elemento;
        no.elemento = elemento;
        return antigo;
    }

    /**
     * Remove e devolve o elemento da posição {@code indice}.
     * Custo: O(n) para chegar ao nó; a religação em si é O(1).
     */
    public E remove(int indice) {
        No<E> no = noEm(indice);
        if (no.anterior == null) {
            inicio = no.proximo;
        } else {
            no.anterior.proximo = no.proximo;
        }
        if (no.proximo == null) {
            fim = no.anterior;
        } else {
            no.proximo.anterior = no.anterior;
        }
        // Ajuda o coletor de lixo e evita referências penduradas.
        no.anterior = null;
        no.proximo = null;
        tamanho--;
        return no.elemento;
    }

    public int size() {
        return tamanho;
    }

    public boolean isEmpty() {
        return tamanho == 0;
    }

    /**
     * Percorre a lista do início ao fim, uma única vez: O(n).
     * Usar get(i) dentro de um laço para listar seria O(n²) — por
     * isso o acervo e os empréstimos são percorridos com este iterador.
     */
    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private No<E> atual = inicio;

            @Override
            public boolean hasNext() {
                return atual != null;
            }

            @Override
            public E next() {
                if (atual == null) {
                    throw new NoSuchElementException("Não há mais elementos na lista.");
                }
                E elemento = atual.elemento;
                atual = atual.proximo;
                return elemento;
            }
        };
    }

    /** Localiza o nó da posição {@code indice}. Custo: O(n). */
    private No<E> noEm(int indice) {
        if (isEmpty()) {
            throw new EstruturaVaziaException("A lista está vazia.");
        }
        if (indice < 0 || indice >= tamanho) {
            throw new IndexOutOfBoundsException(
                    "Índice " + indice + " fora do intervalo [0, " + (tamanho - 1) + "].");
        }
        // Caminha a partir da ponta mais próxima.
        No<E> atual;
        if (indice < tamanho / 2) {
            atual = inicio;
            for (int i = 0; i < indice; i++) {
                atual = atual.proximo;
            }
        } else {
            atual = fim;
            for (int i = tamanho - 1; i > indice; i--) {
                atual = atual.anterior;
            }
        }
        return atual;
    }

    private void validarIndiceParaInsercao(int indice) {
        if (indice < 0 || indice > tamanho) {
            throw new IndexOutOfBoundsException(
                    "Índice " + indice + " fora do intervalo [0, " + tamanho + "].");
        }
    }
}
