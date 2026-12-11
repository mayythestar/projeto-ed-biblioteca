package servico;

import estruturas.Fila;
import estruturas.Lista;
import estruturas.Pilha;
import modelo.Aluno;
import modelo.Emprestimo;
import modelo.Livro;
import modelo.Professor;
import modelo.Usuario;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * O coração do sistema: coordena as três estruturas próprias.
 *
 * <ul>
 *   <li><b>Lista&lt;Livro&gt; acervo</b> — cadastrar, buscar e listar.</li>
 *   <li><b>Lista&lt;Usuario&gt; usuarios</b> — quem já usou a biblioteca,
 *       identificado pela matrícula (o primeiro cadastro de uma matrícula
 *       vale: não dá para trocar de tipo para burlar o limite).</li>
 *   <li><b>Lista&lt;Emprestimo&gt; emprestimos</b> — só os empréstimos
 *       ativos; ao devolver, o empréstimo sai da lista.</li>
 *   <li><b>Fila&lt;Usuario&gt; de reservas, uma por livro</b> — o primeiro
 *       a reservar é o primeiro a poder retirar o livro.</li>
 *   <li><b>Pilha&lt;Livro&gt; carrinho de reposição</b> — o livro devolvido
 *       vai para o topo do carrinho; repor tira do topo.</li>
 * </ul>
 *
 * <p>Regras do empréstimo:</p>
 * <ol>
 *   <li>Um usuário não pega dois exemplares do mesmo livro ao mesmo tempo.</li>
 *   <li>Se o livro não tem exemplar disponível, ou se há fila de reservas e
 *       o usuário não é o primeiro dela, o usuário entra na fila (uma única
 *       vez) em vez de o pedido falhar em silêncio.</li>
 *   <li>Se o usuário é o primeiro da fila e há exemplar, ele retira o livro
 *       e sai da fila.</li>
 *   <li>O limite de empréstimos simultâneos (aluno 3, professor 5) vale no
 *       momento de retirar o livro.</li>
 *   <li>Devolver tira o empréstimo da lista, empilha o livro no carrinho e
 *       avisa o próximo da fila; o exemplar só volta ao acervo ao repor.</li>
 * </ol>
 */
public class Biblioteca {

    private final Lista<Livro> acervo = new Lista<>();
    private final Lista<Usuario> usuarios = new Lista<>();
    private final Lista<Emprestimo> emprestimos = new Lista<>();
    private final Pilha<Livro> carrinhoReposicao = new Pilha<>();

    // ----- Acervo (Lista) -----

    public Livro cadastrarLivro(String titulo, String autor, int ano, int exemplares) {
        Livro livro = new Livro(titulo, autor, ano, exemplares);
        acervo.add(livro);
        return livro;
    }

    public Lista<Livro> getAcervo() {
        return acervo;
    }

    public int getTotalLivros() {
        return acervo.size();
    }

    /** Busca por código. O(n): percorre o acervo com o iterador. */
    public Livro buscarPorCodigo(int codigo) {
        for (Livro livro : acervo) {
            if (livro.getCodigo() == codigo) {
                return livro;
            }
        }
        return null;
    }

    /**
     * Busca por trecho do título, sem diferenciar maiúsculas e
     * minúsculas. O(n): passa uma vez por cada livro do acervo.
     */
    public Lista<Livro> buscarPorTitulo(String trecho) {
        Lista<Livro> encontrados = new Lista<>();
        String alvo = trecho == null ? "" : trecho.trim().toLowerCase();
        for (Livro livro : acervo) {
            if (livro.getTitulo().toLowerCase().contains(alvo)) {
                encontrados.add(livro);
            }
        }
        return encontrados;
    }

    // ----- Usuários (Lista) -----

    /**
     * Devolve o usuário cadastrado com a matrícula de {@code informado};
     * se não existir, cadastra {@code informado}. Assim, a mesma matrícula
     * é sempre a mesma pessoa, com o mesmo tipo e o mesmo limite. O(u).
     */
    public Usuario registrarUsuario(Usuario informado) {
        Usuario existente = buscarUsuarioPorMatricula(informado.getMatricula());
        if (existente != null) {
            return existente;
        }
        usuarios.add(informado);
        return informado;
    }

    /** Busca um usuário pela matrícula. O(u). */
    public Usuario buscarUsuarioPorMatricula(String matricula) {
        String alvo = matricula == null ? "" : matricula.trim();
        for (Usuario u : usuarios) {
            if (u.getMatricula().equals(alvo)) {
                return u;
            }
        }
        return null;
    }

    // ----- Empréstimos (Lista) -----

    /** Quantos empréstimos ativos um usuário tem. O(a), a = empréstimos ativos. */
    public int contarEmprestimosAtivosDe(Usuario usuario) {
        int total = 0;
        for (Emprestimo e : emprestimos) {
            if (e.isAtivo() && e.getUsuario().mesmaPessoaQue(usuario)) {
                total++;
            }
        }
        return total;
    }

    /** O usuário já está com um exemplar deste livro? O(a). */
    private boolean possuiEmprestimoAtivo(Usuario usuario, Livro livro) {
        for (Emprestimo e : emprestimos) {
            if (e.isAtivo() && e.getLivro() == livro && e.getUsuario().mesmaPessoaQue(usuario)) {
                return true;
            }
        }
        return false;
    }

    /** Lista só os empréstimos ainda ativos. O(a). */
    public Lista<Emprestimo> listarEmprestimosAtivos() {
        Lista<Emprestimo> ativos = new Lista<>();
        for (Emprestimo e : emprestimos) {
            if (e.isAtivo()) {
                ativos.add(e);
            }
        }
        return ativos;
    }

    /**
     * Empresta um livro. Retorna a mensagem a mostrar ao usuário.
     * Veja as regras na documentação da classe.
     * Custo: O(n + u + a + f) — cada parte é uma passada simples pelo
     * acervo, pelos usuários, pelos empréstimos ativos e pela fila do
     * livro; nada é aninhado, então o custo total é linear.
     */
    public String emprestar(int codigo, Usuario informado) {
        Livro livro = buscarPorCodigo(codigo);
        if (livro == null) {
            return "Livro com código " + codigo + " não encontrado no acervo.";
        }
        Usuario usuario = registrarUsuario(informado);
        if (possuiEmprestimoAtivo(usuario, livro)) {
            return usuario.getNome() + " já está com um exemplar de \"" + livro.getTitulo() + "\".";
        }

        Fila<Usuario> reservas = livro.getReservas();
        boolean eOPrimeiroDaFila = !reservas.isEmpty() && reservas.front().mesmaPessoaQue(usuario);
        boolean temGenteNaFrente = !reservas.isEmpty() && !eOPrimeiroDaFila;

        if (!livro.isDisponivel() || temGenteNaFrente) {
            return entrarNaFila(livro, usuario);
        }
        if (!usuario.podeEmprestar(contarEmprestimosAtivosDe(usuario))) {
            return usuario.getNome() + " já atingiu o limite de "
                    + usuario.getLimiteEmprestimos() + " empréstimos simultâneos.";
        }
        if (eOPrimeiroDaFila) {
            reservas.dequeue(); // a reserva foi atendida: sai da fila
        }
        livro.retirarExemplar();
        emprestimos.add(new Emprestimo(livro, usuario));
        return "Empréstimo feito: \"" + livro.getTitulo() + "\" → " + usuario.getNome() + ".";
    }

    /**
     * Reserva explícita (opção 6 do menu): só faz sentido se o livro
     * não está livre para empréstimo imediato.
     */
    public String reservar(int codigo, Usuario informado) {
        Livro livro = buscarPorCodigo(codigo);
        if (livro == null) {
            return "Livro com código " + codigo + " não encontrado no acervo.";
        }
        Usuario usuario = registrarUsuario(informado);
        if (possuiEmprestimoAtivo(usuario, livro)) {
            return usuario.getNome() + " já está com um exemplar de \"" + livro.getTitulo() + "\".";
        }
        Fila<Usuario> reservas = livro.getReservas();
        if (livro.isDisponivel() && reservas.isEmpty()) {
            return "\"" + livro.getTitulo() + "\" está disponível — empreste direto (opção 2), sem reserva.";
        }
        if (livro.isDisponivel() && reservas.front().mesmaPessoaQue(usuario)) {
            return usuario.getNome() + " é o primeiro da fila e há exemplar de \"" + livro.getTitulo()
                    + "\" — empreste direto (opção 2).";
        }
        return entrarNaFila(livro, usuario);
    }

    /** Põe o usuário no fim da fila do livro, no máximo uma vez. O(f). */
    private String entrarNaFila(Livro livro, Usuario usuario) {
        Fila<Usuario> reservas = livro.getReservas();
        int posicao = 0;
        int indice = 1;
        for (Usuario naFila : reservas) {
            if (naFila.mesmaPessoaQue(usuario)) {
                posicao = indice;
                break;
            }
            indice++;
        }
        if (posicao > 0) {
            return usuario.getNome() + " já está na fila de reservas de \"" + livro.getTitulo()
                    + "\" (posição " + posicao + ").";
        }
        reservas.enqueue(usuario);
        return "\"" + livro.getTitulo() + "\" não está disponível para empréstimo imediato. "
                + usuario.getNome() + " entrou na fila de reservas (posição "
                + livro.getTotalReservas() + ").";
    }

    /**
     * Devolve um livro: tira o empréstimo ativo da matrícula informada,
     * empilha o livro no carrinho de reposição e, se houver fila de
     * reservas, informa quem é o próximo (sem remover: a reserva só sai
     * da fila quando a pessoa retira o livro). O(a).
     */
    public String devolver(int codigo, String matricula) {
        String alvo = matricula == null ? "" : matricula.trim();
        int indice = 0;
        int achado = -1;
        for (Emprestimo e : emprestimos) {
            if (e.isAtivo()
                    && e.getLivro().getCodigo() == codigo
                    && e.getUsuario().getMatricula().equals(alvo)) {
                achado = indice;
                break;
            }
            indice++;
        }
        if (achado < 0) {
            return "Nenhum empréstimo ativo da matrícula \"" + alvo + "\" para o livro #" + codigo + " foi encontrado.";
        }
        Emprestimo emprestimo = emprestimos.remove(achado);
        emprestimo.marcarDevolvido();
        Livro livro = emprestimo.getLivro();
        carrinhoReposicao.push(livro);
        String mensagem = "Devolução feita: \"" + livro.getTitulo() + "\" foi para o carrinho de reposição.";
        Fila<Usuario> reservas = livro.getReservas();
        if (!reservas.isEmpty()) {
            mensagem += " Próximo da fila de reservas: " + reservas.front().getNome()
                    + " — avise quando o livro for reposto.";
        }
        return mensagem;
    }

    // ----- Carrinho de reposição (Pilha) -----

    /** Quantos livros estão esperando reposição no carrinho. */
    public int getTotalNoCarrinho() {
        return carrinhoReposicao.size();
    }

    /** Livro no topo do carrinho, sem remover (null se vazio). */
    public Livro verTopoCarrinho() {
        return carrinhoReposicao.isEmpty() ? null : carrinhoReposicao.top();
    }

    /**
     * Repõe o livro do topo do carrinho: o exemplar volta a ficar
     * disponível e só então o livro sai da pilha (se algo falhar, o
     * livro não se perde). Retorna null se o carrinho estiver vazio.
     */
    public Livro repor() {
        if (carrinhoReposicao.isEmpty()) {
            return null;
        }
        Livro livro = carrinhoReposicao.top();
        livro.reporExemplar();
        carrinhoReposicao.pop();
        return livro;
    }

    // ----- Carga inicial (CSV) -----

    /**
     * Carrega livros de um CSV "titulo;autor;ano;exemplares", com
     * cabeçalho. Linhas malformadas são ignoradas, sem derrubar
     * a carga. Retorna quantos livros foram carregados.
     */
    public int carregarCsv(Path caminho) throws IOException {
        int carregados = 0;
        try (BufferedReader leitor = Files.newBufferedReader(caminho, StandardCharsets.UTF_8)) {
            leitor.readLine(); // cabeçalho
            String linha;
            while ((linha = leitor.readLine()) != null) {
                if (linha.isBlank()) {
                    continue;
                }
                String[] partes = linha.split(";");
                if (partes.length != 4) {
                    continue;
                }
                try {
                    String titulo = partes[0].trim();
                    String autor = partes[1].trim();
                    int ano = Integer.parseInt(partes[2].trim());
                    int exemplares = Integer.parseInt(partes[3].trim());
                    cadastrarLivro(titulo, autor, ano, exemplares);
                    carregados++;
                } catch (IllegalArgumentException ex) {
                    // Linha inválida (número ruim ou campo vazio): ignora e segue.
                }
            }
        }
        return carregados;
    }

    /** Atalho para criar o usuário certo a partir do tipo digitado. */
    public static Usuario criarUsuario(String nome, String matricula, String tipo) {
        String t = tipo == null ? "" : tipo.trim();
        if ("professor".equalsIgnoreCase(t) || "professora".equalsIgnoreCase(t)) {
            return new Professor(nome, matricula);
        }
        return new Aluno(nome, matricula);
    }
}
