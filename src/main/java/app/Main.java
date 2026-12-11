package app;

import estruturas.Lista;
import modelo.Emprestimo;
import modelo.Livro;
import modelo.Usuario;
import servico.Biblioteca;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Menu de console da Biblioteca (Tema 4).
 *
 * <p>Entrada inválida nunca derruba o programa: tudo que o usuário
 * digita é lido como texto e convertido com cuidado; opção fora do
 * menu, letra onde se espera número e nome vazio só mostram uma
 * mensagem e voltam ao menu.</p>
 */
public class Main {

    private static final Scanner TECLADO = new Scanner(System.in);

    public static void main(String[] args) {
        Biblioteca biblioteca = new Biblioteca();
        carregarDadosIniciais(biblioteca);

        System.out.println("=====================================");
        System.out.println("  BIBLIOTECA — Estruturas de Dados");
        System.out.println("  UFPA · Engenharia da Computação");
        System.out.println("=====================================");

        boolean sair = false;
        try {
            while (!sair) {
                mostrarMenu();
                int opcao = lerInteiro("Escolha uma opção: ");
                switch (opcao) {
                    case 1 -> cadastrarLivro(biblioteca);
                    case 2 -> emprestarLivro(biblioteca);
                    case 3 -> devolverLivro(biblioteca);
                    case 4 -> buscarLivro(biblioteca);
                    case 5 -> listarEmprestimosAtivos(biblioteca);
                    case 6 -> reservarLivro(biblioteca);
                    case 7 -> reporLivro(biblioteca);
                    case 8 -> listarAcervo(biblioteca);
                    case 0 -> {
                        sair = true;
                        System.out.println("Até mais!");
                    }
                    default -> System.out.println("Opção inválida. Digite um número de 0 a 8.");
                }
            }
        } catch (NoSuchElementException e) {
            // Entrada encerrada (Ctrl+D / fim do arquivo): sai sem stack trace.
            System.out.println();
            System.out.println("Entrada encerrada. Até mais!");
        }
    }

    private static void mostrarMenu() {
        System.out.println();
        System.out.println("--- Menu ---");
        System.out.println("1. Cadastrar livro no acervo");
        System.out.println("2. Emprestar livro ao usuário");
        System.out.println("3. Devolver livro emprestado");
        System.out.println("4. Buscar livro no acervo");
        System.out.println("5. Listar empréstimos ativos");
        System.out.println("6. Reservar livro indisponível");
        System.out.println("7. Repor livro indisponível (do carrinho)");
        System.out.println("8. Listar acervo");
        System.out.println("0. Sair");
    }

    private static void carregarDadosIniciais(Biblioteca biblioteca) {
        Path caminho = Paths.get("dados", "exemplo.csv");
        try {
            int total = biblioteca.carregarCsv(caminho);
            System.out.println("Carga inicial: " + total + " livros carregados de " + caminho + ".");
        } catch (IOException e) {
            System.out.println("Aviso: não foi possível carregar " + caminho + " (" + e.getMessage() + ").");
            System.out.println("O sistema começa com o acervo vazio — cadastre livros na opção 1.");
        }
    }

    private static void cadastrarLivro(Biblioteca biblioteca) {
        String titulo = lerTexto("Título: ");
        String autor = lerTexto("Autor: ");
        int ano = lerInteiro("Ano: ");
        int exemplares = lerInteiro("Nº de exemplares: ");
        try {
            Livro livro = biblioteca.cadastrarLivro(titulo, autor, ano, exemplares);
            System.out.println("Livro cadastrado: " + livro);
        } catch (IllegalArgumentException e) {
            System.out.println("Não foi possível cadastrar: " + e.getMessage());
        }
    }

    private static void emprestarLivro(Biblioteca biblioteca) {
        listarAcervo(biblioteca);
        int codigo = lerInteiro("Código do livro: ");
        Usuario usuario = lerUsuario();
        System.out.println(biblioteca.emprestar(codigo, usuario));
    }

    private static void devolverLivro(Biblioteca biblioteca) {
        int codigo = lerInteiro("Código do livro devolvido: ");
        String matricula = lerTexto("Matrícula de quem devolve: ");
        System.out.println(biblioteca.devolver(codigo, matricula));
    }

    private static void buscarLivro(Biblioteca biblioteca) {
        String trecho = lerTexto("Buscar por (título): ");
        Lista<Livro> encontrados = biblioteca.buscarPorTitulo(trecho);
        if (encontrados.isEmpty()) {
            System.out.println("Nenhum livro encontrado com \"" + trecho + "\".");
        } else {
            System.out.println(encontrados.size() + " livro(s) encontrado(s):");
            for (Livro livro : encontrados) {
                System.out.println("  " + livro);
            }
        }
    }

    private static void listarEmprestimosAtivos(Biblioteca biblioteca) {
        Lista<Emprestimo> ativos = biblioteca.listarEmprestimosAtivos();
        if (ativos.isEmpty()) {
            System.out.println("Não há empréstimos ativos no momento.");
        } else {
            System.out.println("Empréstimos ativos (" + ativos.size() + "):");
            for (Emprestimo e : ativos) {
                System.out.println("  " + e);
            }
        }
    }

    private static void reservarLivro(Biblioteca biblioteca) {
        int codigo = lerInteiro("Código do livro indisponível: ");
        if (biblioteca.buscarPorCodigo(codigo) == null) {
            System.out.println("Livro com código " + codigo + " não encontrado no acervo.");
            return;
        }
        Usuario usuario = lerUsuario();
        System.out.println(biblioteca.reservar(codigo, usuario));
    }

    private static void reporLivro(Biblioteca biblioteca) {
        Livro topo = biblioteca.verTopoCarrinho();
        if (topo == null) {
            System.out.println("O carrinho de reposição está vazio — nada a repor.");
            return;
        }
        System.out.println("Topo do carrinho: " + topo.getTitulo());
        Livro reposto = biblioteca.repor();
        System.out.println("Reposto no acervo: \"" + reposto.getTitulo()
                + "\" — agora há " + reposto.getExemplaresDisponiveis() + " exemplar(es) disponível(is).");
        if (reposto.getTotalReservas() > 0) {
            System.out.println("Próximo da fila de reservas: " + reposto.getReservas().front().getNome()
                    + " — avise que o livro chegou!");
        }
    }

    private static void listarAcervo(Biblioteca biblioteca) {
        if (biblioteca.getTotalLivros() == 0) {
            System.out.println("O acervo está vazio.");
            return;
        }
        System.out.println("Acervo (" + biblioteca.getTotalLivros() + " títulos):");
        for (Livro livro : biblioteca.getAcervo()) {
            System.out.println("  " + livro);
        }
    }

    /** Lê um usuário: nome, matrícula e tipo (aluno ou professor). */
    private static Usuario lerUsuario() {
        String nome = lerTexto("Nome do usuário: ");
        String matricula = lerTexto("Matrícula: ");
        String tipo = lerTexto("Tipo (aluno/professor): ");
        return Biblioteca.criarUsuario(nome, matricula, tipo);
    }

    /** Lê uma linha não vazia; insiste até o usuário digitar algo. */
    private static String lerTexto(String pergunta) {
        while (true) {
            System.out.print(pergunta);
            String texto = TECLADO.nextLine().trim();
            if (!texto.isEmpty()) {
                return texto;
            }
            System.out.println("Não pode ser vazio. Tente de novo.");
        }
    }

    /** Lê um inteiro; letra ou texto inválido não derruba o programa. */
    private static int lerInteiro(String pergunta) {
        while (true) {
            System.out.print(pergunta);
            String texto = TECLADO.nextLine().trim();
            try {
                return Integer.parseInt(texto);
            } catch (NumberFormatException e) {
                System.out.println("Digite um número inteiro, por favor.");
            }
        }
    }
}
