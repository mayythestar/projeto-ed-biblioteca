# Biblioteca — Projeto Final de Estruturas de Dados

**Tema 4 — Biblioteca** · ITEC · Engenharia da Computação · UFPA

Sistema em Java para gerenciar o acervo de uma biblioteca: cadastrar e buscar
livros, emprestar, devolver, reservar livros indisponíveis e repor os livros
devolvidos. O coração do sistema são três estruturas de dados escritas pela
equipe, do zero, genéricas: **Lista**, **Pilha** e **Fila**.

## Integrantes (Turma 1)

| Nome | Matrícula |
|---|---|
| Ariel Leone Melo dos Santos | 202606840025 |
| Mayara Caroline Lima Dias | 202606840012 |
| Pedro Paulo de Oliveira Damasceno | 202606840030 |
| Luciano Farias Alves | 202606840026 |
| Edinaldo Miléo Sá | 202606840031 |
| Ezequiel do Carmo Santos | 202606840019 |

## Como compilar, testar e executar

Pré-requisitos: JDK 17 e Maven 3.

```bash
# compilar
mvn compile

# rodar os testes (JUnit 5)
mvn test

# executar o sistema (menu no console)
mvn exec:java
```

Sem Maven, só com o JDK 17:

```bash
javac -encoding UTF-8 -d target/classes $(find src/main/java -name "*.java")
java -Dfile.encoding=UTF-8 -cp target/classes app.Main
```

## Roteiro rápido de uso (demonstração — as 3 ações ★)

A demo já começa com 10 livros carregados de `dados/exemplo.csv`.

1. **★ Cadastrar livro no acervo** — opção 1 do menu. Digite título, autor,
   ano e nº de exemplares. O livro entra no fim da Lista do acervo.
2. **★ Emprestar livro ao usuário** — opção 2. Digite o código do livro
   (veja o acervo na opção 8), o nome, a matrícula e o tipo
   (aluno/professor). Se houver exemplar e não houver fila na frente, o
   empréstimo é registrado; senão, o usuário entra na fila de reservas do
   livro.
3. **★ Buscar livro no acervo** — opção 4. Digite parte do título
   (não diferencia maiúsculas e minúsculas) e veja os livros encontrados.

Outras ações: **3.** Devolver livro emprestado (pede o código e a
**matrícula**; o livro vai para o topo do carrinho de reposição e, se
houver fila de reservas, o sistema mostra quem é o próximo);
**5.** Listar empréstimos ativos; **6.** Reservar livro indisponível;
**7.** Repor livro (tira o livro do topo do carrinho e o exemplar volta ao
acervo; se há fila, mostra quem avisar); **8.** Listar acervo; **0.** Sair.

## Regras do sistema

- Aluno: até 3 empréstimos simultâneos; professor: até 5.
- A pessoa é identificada pela **matrícula**. Se a matrícula já foi usada,
  vale o cadastro original (não dá para trocar de tipo e ganhar limite).
- Não se pega dois exemplares do mesmo livro ao mesmo tempo.
- Sem exemplar disponível — ou com fila de reservas na frente —, o usuário
  entra na fila (uma vez só). Com fila, só o primeiro dela retira o livro, e
  sai da fila ao retirá-lo.
- Devolver não devolve o exemplar ao acervo na hora: o livro vai para o
  carrinho de reposição (Pilha) e só volta ao acervo ao **repor**.

## Estrutura do projeto

```
projeto-ed-biblioteca/
├── README.md
├── dados/exemplo.csv
├── docs/relatorio.md
├── pom.xml
└── src/
    ├── main/java/
    │   ├── estruturas/   Lista.java, Pilha.java, Fila.java, EstruturaVaziaException.java
    │   ├── modelo/       Livro.java, Usuario.java, Aluno.java, Professor.java, Emprestimo.java
    │   ├── servico/      Biblioteca.java
    │   └── app/          Main.java
    └── test/java/
        ├── estruturas/   ListaTest.java, PilhaTest.java, FilaTest.java
        └── servico/      BibliotecaTest.java
```

## Uso de IA

O uso de IA foi permitido como apoio, conforme o enunciado, e é declarado
aqui. A IA ajudou a escrever o esqueleto inicial das classes, os testes
JUnit, a revisão final do código e a redação do README e do relatório.
Todo o código deve ser lido, testado e revisado pela equipe, que precisa
ser capaz de explicar cada estrutura, cada operação e cada custo na
arguição.
