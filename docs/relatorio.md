# Relatório Técnico — Biblioteca (Tema 4)

Projeto Final de Estruturas de Dados · ITEC · Engenharia da Computação · UFPA

**Equipe (Turma 1):** Ariel Leone Melo dos Santos (202606840025), Mayara
Caroline Lima Dias (202606840012), Pedro Paulo de Oliveira Damasceno
(202606840030), Luciano Farias Alves (202606840026), Edinaldo Miléo Sá
(202606840031).

## 1. Problema e funcionalidades

Uma biblioteca precisa controlar seu acervo, os empréstimos e a volta dos
livros às prateleiras. Hoje, sem sistema, não se sabe de cabeça quais
livros estão emprestados, quem está esperando um livro indisponível nem
quais livros devolvidos ainda precisam ser repostos.

O sistema resolve isso com 7 ações (folha da equipe, Etapa 1):

| ★ | Ação do usuário |
|---|---|
| ★ | Cadastrar livro no acervo |
| ★ | Emprestar livro ao usuário |
| | Devolver livro emprestado |
| ★ | Buscar livro no acervo |
| | Listar empréstimos ativos |
| | Reservar livro indisponível |
| | Repor livro indisponível |

Regras do domínio:

- Aluno pode ter até 3 empréstimos simultâneos e professor até 5.
- O usuário é identificado pela **matrícula**; a primeira vez que uma
  matrícula aparece define o seu tipo (não se burla o limite trocando de
  tipo) e dois homônimos com matrículas diferentes são pessoas diferentes.
- Um usuário não pega dois exemplares do mesmo livro ao mesmo tempo.
- Emprestar um livro indisponível não falha em silêncio: o usuário entra
  na fila de reservas do livro (uma única vez). Havendo fila, só o
  primeiro dela retira o livro — ninguém fura a fila — e sai dela ao retirar.
- Devolver empilha o livro no carrinho de reposição — o exemplar só volta
  ao acervo quando alguém o repõe.
- A carga inicial vem de `dados/exemplo.csv` (10 livros).

## 2. Arquitetura e diagrama de classes

Pacotes:

- `estruturas` — `Lista<E>`, `Pilha<E>`, `Fila<E>`, `EstruturaVaziaException`
  (escritas do zero, genéricas; sem coleções do `java.util`).
- `modelo` — `Livro`, `Usuario` (abstrata), `Aluno`, `Professor`,
  `Emprestimo`.
- `servico` — `Biblioteca`, que coordena as estruturas.
- `app` — `Main`, menu de console.

Diagrama de classes (seta = "usa" / "é um"):

```
                        EstruturaVaziaException
                                  ▲ (lança)
        ┌─────────────────────────┼─────────────────────────┐
        │                         │                         │
   Lista<E> ◄────── Pilha<E>     │                    Fila<E>
   (duplamente         (usa Lista,│               (nós com cabeça
    encadeada,          só o topo │                e cauda,
    Iterable)           é visível)│                Iterable)
        ▲                         │                    ▲
        │ usa                     │                    │ usa
  Biblioteca ──► Livro ──► Fila<Usuario> reservas (uma por livro)
        │           ▲
        │           │ contém
        ├────► Emprestimo ──► Usuario (abstrata)
        │                         ▲
        ├────► Lista<Usuario>     ├── Aluno (limite 3)
        │      (cadastro)         └── Professor (limite 5)
        └────► Pilha<Livro> carrinhoReposicao

  Main (app) ──► Biblioteca
```

A hierarquia de herança do domínio é `Usuario` → `Aluno` e `Professor`:
o limite de empréstimos é polimórfico (`getLimiteEmprestimos()`), então
o serviço nunca precisa de `if` por tipo de usuário para aplicar o
limite. `Livro` guarda a sua própria fila de reservas porque a reserva
é sempre de um livro específico. A lista de empréstimos guarda só os
empréstimos **ativos**: ao devolver, o empréstimo sai da lista.

## 3. Estruturas: onde e por quê (e a alternativa descartada)

Tabela da Etapa 2 da folha — uma linha por ação:

| Ação | Estrutura e operação | Alternativa descartada — e por quê |
|---|---|---|
| Cadastrar livro no acervo | Lista · `add(e)` | Arranjo: cadastrar no fim é O(1) nos dois, mas o arranjo precisaria redimensionar e copiar tudo quando enchesse; a lista encadeada cresce sem limite pré-definido. |
| Emprestar livro ao usuário | Lista · iterador (achar livro, usuário e empréstimos) + `add(e)`; Fila · `enqueue`/`dequeue` nas reservas | HashMap por código: a busca seria O(1), mas o enunciado exige que o acervo seja a nossa Lista; o mapa só entraria como índice auxiliar, e não vale o custo de manter duas estruturas sincronizadas para um acervo pequeno. |
| Devolver livro emprestado | Lista · `remove(i)` (tira o empréstimo) + Pilha · `push(e)` (carrinho de reposição) | Fila: o livro devolvido por último ficaria no fim da fila e só seria reposto depois de todos os outros; na pilha, o último devolvido é o primeiro reposto — é o que acontece na prática com o carrinho. |
| Buscar livro no acervo | Lista · iterador (percorre uma vez) | Busca binária em arranjo ordenado: exigiria manter o acervo ordenado a cada cadastro (O(n) por inserção) e só funcionaria por um critério; a busca linear com o iterador é O(n) e aceita busca por trecho do título. |
| Listar empréstimos ativos | Lista · iterador | Pilha: mostraria os empréstimos do mais recente para o mais antigo e esconderia o resto ao desempilhar; a lista percorre todos, na ordem, sem destruir nada. |
| Reservar livro indisponível | Fila · `enqueue(e)` (e iterador para não repetir a pessoa) | Pilha: o último a reservar seria atendido primeiro — injusto; a fila garante que o primeiro a reservar é o primeiro atendido quando o livro volta (FIFO). |
| Repor livro indisponível | Pilha · `top()` + `pop()` (topo do carrinho) | Lista com `remove(0)`: tecnicamente também seria O(1) na nossa lista, mas o carrinho é, por natureza, uma pilha — o livro do topo é o último devolvido e o primeiro a voltar à prateleira; usar a Pilha deixa a intenção explícita no código e impede acessar o meio do carrinho. |

As três estruturas aparecem e cada uma tem pelo menos uma ação que a
justifica: a Lista guarda acervo, usuários e empréstimos, a Fila guarda as
reservas e a Pilha guarda o carrinho de reposição.

## 4. Análise de complexidade

Tabela da Etapa 3 da folha — as 3 ações principais (★). Notação: n =
livros no acervo, u = usuários cadastrados, a = empréstimos ativos, f =
tamanho da fila de reservas do livro.

| ★ Ação principal | Custo | Justificativa (uma frase) | Armadilhas |
|---|---|---|---|
| Cadastrar livro no acervo | O(1) | `add(e)` no fim da lista: há referência para o fim, só cria o nó e religa ponteiros. | — |
| Emprestar livro ao usuário | O(n + u + a + f), ou seja, linear | São passadas simples e sequenciais (achar o livro no acervo, achar o usuário, contar/conferir os empréstimos ativos, olhar a fila do livro); o resto (`retirarExemplar`, `add`, `enqueue`/`dequeue`) é O(1). | Procurar um elemento numa lista é O(n), mesmo que ele esteja "logo ali" — não existe acesso direto por código numa lista encadeada. As passadas são somadas, não aninhadas (não vira O(n²)). |
| Buscar livro no acervo | O(n) | O iterador passa uma vez por cada livro do acervo, comparando o título (tratando o tamanho do título como constante). | `get(i)` em lista encadeada não é O(1); e `get(i)` dentro de um laço para listar vira O(n²) — por isso a busca usa o iterador, não `get(i)` num laço. |

Outras operações:

| Operação | Custo | Justificativa |
|---|---|---|
| Fila.enqueue(e) | O(1) | Referência para a cauda: criar nó e religar ponteiros. |
| Fila.dequeue() / front() | O(1) | Só mexe na cabeça da fila. |
| Fila (iterador) | O(f) | Passa uma vez por cada elemento; usado para não repetir a mesma pessoa. |
| Pilha.push(e) / pop() / top() | O(1) | Operam no fim da lista duplamente encadeada, onde há referência para o fim (o índice `size-1` fica a zero passos da ponta). |
| Lista.add(e) | O(1) | Referência para o fim. |
| Lista.get(i) / set(i, e) / remove(i) | O(n) no pior caso | Caminha i nós a partir da ponta mais próxima (início ou fim): nas pontas é O(1), no meio é O(n). |
| Devolver livro | O(a) | Achar o empréstimo ativo percorre a lista; `remove(i)` e `push` no carrinho são O(1) em seguida. |
| Repor livro | O(1) | Um `top()`, um incremento de contador e um `pop()`. |
| Listar empréstimos ativos | O(a) | O iterador percorre uma vez cada empréstimo ativo; `get(i)` num laço seria O(a²). |
| Reservar livro | O(n + u + a + f) | Achar o livro e o usuário, conferir os empréstimos ativos e se a pessoa já está na fila; o `enqueue` é O(1). |

Como o empréstimo devolvido sai da lista, `a` só cresce com o que está
emprestado agora (e não com toda a história da biblioteca).

## 5. Testes e erros que a revisão encontrou

JUnit 5, 41 testes:

- **Lista:** 7 testes — adicionar no fim e no meio, get/set/remove,
  lista vazia (exceção própria), iterador (inclusive além do fim),
  bordas (índice inválido).
- **Pilha:** 6 testes — push/pop/top, pilha vazia (exceção), LIFO,
  reuso depois de esvaziar, pilha genérica.
- **Fila:** 6 testes — enqueue/dequeue/front, fila vazia (exceção),
  FIFO, reuso depois de esvaziar, iterador.
- **Domínio (Biblioteca):** 22 testes — emprestar, livro inexistente,
  reservas na fila e FIFO, devolver com aviso ao próximo da fila, repor em
  ordem de pilha, busca sem diferenciar maiúsculas, limites de 3 e 5,
  CSV com linhas malformadas e cadastros inválidos, e os testes de
  regressão dos erros abaixo.

**Erros que a revisão final encontrou** (rodando cenários completos de uso
do sistema, não só operações isoladas) e que agora têm teste de regressão:

1. **A reserva atendida nunca saía da fila.** Quem reservava, depois pegava
   o livro e continuava na fila de reservas. Correção: `emprestar` faz
   `dequeue()` quando o primeiro da fila retira o livro. Teste:
   `reservaAtendidaSaiDaFilaAoRetirarOLivro`.
2. **Era possível furar a fila.** Com o exemplar de volta ao acervo, quem
   não tinha reserva retirava o livro antes de quem estava esperando.
   Correção: havendo fila, só o primeiro dela retira o livro; os demais
   entram na fila. Teste: `ninguemFuraAFilaDeReservas`.
3. **O limite de empréstimos podia ser burlado.** O usuário era criado de
   novo a cada empréstimo, com o tipo que fosse digitado, e identificado só
   pelo nome. Correção: cadastro de usuários identificado pela matrícula
   (vale o primeiro cadastro) e devolução pela matrícula. Testes:
   `mesmaMatriculaNaoBurlaLimiteTrocandoDeTipo` e
   `devolverIdentificaPelaMatriculaEntreHomonimos`.
4. **A mesma pessoa podia reservar duas vezes ou pegar dois exemplares do
   mesmo livro.** Teste: `mesmaPessoaNaoEntraDuasVezesNaFila` e
   `mesmoUsuarioNaoPegaDoisExemplaresDoMesmoLivro`.

Também foram removidos o método `enqueueInicio` e comentários herdados de
outro tema ("fila de senhas", "histórico do dia"), que não tinham uso neste
projeto.

## 6. Divisão do trabalho (Etapa 4, até o checkpoint de 11/12)

| Tarefa | Responsável | Revisão por |
|---|---|---|
| Lista<E> + testes | Ariel Leone Melo dos Santos | Mayara Caroline Lima Dias |
| Pilha<E> + testes | Mayara Caroline Lima Dias | Pedro Paulo de Oliveira Damasceno |
| Fila<E> + testes | Pedro Paulo de Oliveira Damasceno | Luciano Farias Alves |
| Biblioteca (serviço) + CSV de exemplo | Luciano Farias Alves | Edinaldo Miléo Sá |
| Repositório, README, relatório e Main | Edinaldo Miléo Sá | Ariel Leone Melo dos Santos |

Todos programam: o histórico do Git entra na nota individual.
Primeiro commit de cada um até o checkpoint de 11/12; a equipe
conversa no grupo da turma. Quem revisa o código de quem está na
tabela acima.

## 7. Limitações e próximos passos

- A busca por título é O(n) e linear: com um acervo muito grande,
  um índice (por exemplo, um `TreeMap` por título) ajudaria — foi
  descartado nesta versão para manter o acervo na nossa Lista, como
  pede o enunciado.
- Não há persistência: os dados vivem só enquanto o programa roda;
  ao fechar, só resta o CSV inicial. Próximo passo: salvar acervo,
  usuários e empréstimos em CSV ao sair.
- Não há controle de prazo e multa de atraso: o empréstimo não
  registra data de devolução prevista. Próximo passo: data limite
  e multa por dia de atraso.
- Se o primeiro da fila de reservas já estiver no limite de empréstimos
  quando o livro chegar, ele mantém o lugar e a fila fica parada até ele
  devolver algum livro. Próximo passo: pular quem está no limite, avisando.
- O cadastro de usuários não valida o formato da matrícula nem permite
  corrigir nome ou tipo depois do primeiro uso.
- Pendências do projeto (não são do código): gerar o relatório e os
  slides finais em PDF a partir deste texto, e criar o repositório no
  GitHub com o professor como colaborador e a tag v1.0 até 15/12.
