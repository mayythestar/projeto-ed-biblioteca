package estruturas;

import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Nossa Lista feita do zero.
 * Ela é duplamente encadeada (cada nó sabe quem é o próximo e quem é o anterior).
 * Fizemos assim porque, quando a Pilha for remover o último item, ela consegue fazer isso
 * muito rápido (O(1)), sem precisar percorrer a lista inteira.
 * 
 * E o melhor: não usamos nenhuma lista pronta do Java, só a nossa mesmo!
 */
public class Lista<E> implements Iterable<E> {

    /** O "nó" é a caixinha que guarda o item, a referência de quem tá atrás e de quem tá na frente. */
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

    /** 
     * Adiciona no final da lista. 
     * Custo: O(1). Não precisa percorrer nada, porque já temos a referência do 'fim'.
     */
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
     * Adiciona em uma posição específica (ex: no meio).
     * Custo: O(n). A gente tem que andar nó por nó até chegar na posição desejada.
     */
    public void add(int indice, E elemento) {
        validarIndiceParaInsercao(indice);
        if (indice == tamanho) {
            add(elemento); // Se for no final, só chama o outro add que já é O(1)
            return;
        }
        No<E> atual = noEm(indice);
        No<E> novo = new No<>(elemento);
        
        // Ajusta os ponteiros para encaixar o novo nó no meio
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

    /** 
     * Pega o item que está na posição passada.
     * Custo: O(n). Tem que andar até a posição.
     */
    public E get(int indice) {
        return noEm(indice).elemento;
    }
    /**
     * Substitui o item da posição passada e devolve o antigo.
     * Custo: O(n).
     */
    public E set(int indice, E elemento) {
        No<E> no = noEm(indice);
        E antigo = no.elemento;
        no.elemento = elemento;
        return antigo;
    }

    /**
     * Remove e devolve o item da posição passada.
     * Custo: O(n) para achar o nó; religar os ponteiros é O(1).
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
     * Permite usar o "for (Livro l : lista)" do Java. 
     * Ele só passa uma vez por cada item. Custo: O(n).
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
                    throw new NoSuchElementException("Não tem mais itens na lista!");
                }
                E elemento = atual.elemento;
                atual = atual.proximo;
                return elemento;
            }
        };
    }

    /** 
     * Método auxiliar que acha o nó de uma posição. 
     * Otimização: se o índice estiver mais perto do início, ele busca do início.
     * Se estiver mais perto do fim, ele busca do fim. (Custo: O(n) no pior caso).
     */
    private No<E> noEm(int indice) {
        if (isEmpty()) {
            throw new EstruturaVaziaException("A lista está vazia, não tem como pegar o item!");
        }
        if (indice < 0 || indice >= tamanho) {
            throw new IndexOutOfBoundsException("Posição inválida! Você tentou acessar um lugar que não existe.");
        }
        No<E> atual;
        
        // Se tá na primeira metade, busca do começo
        if (indice < tamanho / 2) {
            atual = inicio;
            for (int i = 0; i < indice; i++) {
                atual = atual.proximo;
            }
        } else {
            // Se tá na segunda metade, vai pelo final (mais rápido)
            atual = fim;
            for (int i = tamanho - 1; i > indice; i--) {
                atual = atual.anterior;
            }
        }
        return atual;
    }

    /** Só deixa adicionar se a posição for válida. */
    private void validarIndiceParaInsercao(int indice) {
        if (indice < 0 || indice > tamanho) {
            throw new IndexOutOfBoundsException("Posição inválida para adicionar!");
        }
    }
}
