package estruturas;

/**
 * Exceção própria do projeto, lançada ao consultar ou remover
 * um elemento de uma estrutura vazia (Lista, Pilha ou Fila).
 * É uma RuntimeException: quem chama decide se trata ou deixa
 * subir — o menu (app.Main) a trata e mostra uma mensagem.
 */
public class EstruturaVaziaException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public EstruturaVaziaException(String mensagem) {
        super(mensagem);
    }
}
