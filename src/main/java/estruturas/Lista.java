package estruturas;

import java.util.Iterator;
import java.util.NoSuchElementException;

/**
<<<<<<< HEAD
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
=======
 * Nossa Lista feita do zero.
 * Ela é duplamente encadeada (cada nó sabe quem é o próximo e quem é o anterior).
 * Fizemos assim porque, quando a Pilha for remover o último item, ela consegue fazer isso
 * muito rápido (O(1)), sem precisar percorrer a lista inteira.
 * 
 * E o melhor: não usamos nenhuma lista pronta do Java, só a nossa mesmo!
 */
public class Lista<E> implements Iterable<E> {

    /** O "nó" é a caixinha que guarda o item, a referência de quem tá atrás e de quem tá na frente. */
>>>>>>> dcb799380bd0f70de30d4426f56abf09d6aa2d37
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

<<<<<<< HEAD
    /** Adiciona no fim da lista. Custo: O(1) — há referência para o fim. */
=======
    /** 
     * Adiciona no final da lista. 
     * Custo: O(1). Não precisa percorrer nada, porque já temos a referência do 'fim'.
     */
>>>>>>> dcb799380bd0f70de30d4426f56abf09d6aa2d37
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
<<<<<<< HEAD
     * Insere na posição {@code indice} (0 &le; indice &le; size()).
     * Custo: O(n) — é preciso caminhar até a posição.
=======
     * Adiciona em uma posição específica (ex: no meio).
     * Custo: O(n). A gente tem que andar nó por nó até chegar na posição desejada.
>>>>>>> dcb799380bd0f70de30d4426f56abf09d6aa2d37
     */
    public void add(int indice, E elemento) {
        validarIndiceParaInsercao(indice);
        if (indice == tamanho) {
<<<<<<< HEAD
            add(elemento);
=======
            add(elemento); // Se for no final, só chama o outro add que já é O(1)
>>>>>>> dcb799380bd0f70de30d4426f56abf09d6aa2d37
            return;
        }
        No<E> atual = noEm(indice);
        No<E> novo = new No<>(elemento);
<<<<<<< HEAD
=======
        
        // Ajusta os ponteiros para encaixar o novo nó no meio
>>>>>>> dcb799380bd0f70de30d4426f56abf09d6aa2d37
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

<<<<<<< HEAD
    /** Devolve o elemento da posição {@code indice}. Custo: O(n). */
    public E get(int indice) {
        return noEm(indice).elemento;
    }

    /**
     * Substitui o elemento da posição {@code indice} e devolve o antigo.
=======
    /** 
     * Pega o item que está na posição passada.
     * Custo: O(n). Tem que andar até a posição.
     */
    public E get(int indice) {
        return noEm(indice).elemento;
    }
    /**
     * Substitui o item da posição passada e devolve o antigo.
>>>>>>> dcb799380bd0f70de30d4426f56abf09d6aa2d37
     * Custo: O(n).
     */
    public E set(int indice, E elemento) {
        No<E> no = noEm(indice);
        E antigo = no.elemento;
        no.elemento = elemento;
        return antigo;
    }

    /**
<<<<<<< HEAD
     * Remove e devolve o elemento da posição {@code indice}.
     * Custo: O(n) para chegar ao nó; a religação em si é O(1).
=======
     * Remove e devolve o item da posição passada.
     * Custo: O(n) para achar o nó; religar os ponteiros é O(1).
>>>>>>> dcb799380bd0f70de30d4426f56abf09d6aa2d37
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
<<<<<<< HEAD
        // Ajuda o coletor de lixo e evita referências penduradas.
=======
>>>>>>> dcb799380bd0f70de30d4426f56abf09d6aa2d37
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

<<<<<<< HEAD
    /**
     * Percorre a lista do início ao fim, uma única vez: O(n).
     * Usar get(i) dentro de um laço para listar seria O(n²) — por
     * isso o acervo e os empréstimos são percorridos com este iterador.
=======
    /** 
     * Permite usar o "for (Livro l : lista)" do Java. 
     * Ele só passa uma vez por cada item. Custo: O(n).
>>>>>>> dcb799380bd0f70de30d4426f56abf09d6aa2d37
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
<<<<<<< HEAD
                    throw new NoSuchElementException("Não há mais elementos na lista.");
=======
                    throw new NoSuchElementException("Não tem mais itens na lista!");
>>>>>>> dcb799380bd0f70de30d4426f56abf09d6aa2d37
                }
                E elemento = atual.elemento;
                atual = atual.proximo;
                return elemento;
            }
        };
    }

<<<<<<< HEAD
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
=======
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
>>>>>>> dcb799380bd0f70de30d4426f56abf09d6aa2d37
        if (indice < tamanho / 2) {
            atual = inicio;
            for (int i = 0; i < indice; i++) {
                atual = atual.proximo;
            }
        } else {
<<<<<<< HEAD
=======
            // Se tá na segunda metade, vai pelo final (mais rápido)
>>>>>>> dcb799380bd0f70de30d4426f56abf09d6aa2d37
            atual = fim;
            for (int i = tamanho - 1; i > indice; i--) {
                atual = atual.anterior;
            }
        }
        return atual;
    }

<<<<<<< HEAD
    private void validarIndiceParaInsercao(int indice) {
        if (indice < 0 || indice > tamanho) {
            throw new IndexOutOfBoundsException(
                    "Índice " + indice + " fora do intervalo [0, " + tamanho + "].");
=======
    /** Só deixa adicionar se a posição for válida. */
    private void validarIndiceParaInsercao(int indice) {
        if (indice < 0 || indice > tamanho) {
            throw new IndexOutOfBoundsException("Posição inválida para adicionar!");
>>>>>>> dcb799380bd0f70de30d4426f56abf09d6aa2d37
        }
    }
}
