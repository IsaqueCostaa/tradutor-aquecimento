# Trabalho 1 — Tradutor de Aquecimento (expressões aritméticas → notação pós-fixa)

**Aluno:** Isaque Mendonça Costa   
**Matrícula:** 20250042641   
**Disciplina:** Compiladores   
**Linguagem:** Java  
**Baseado em:** Unidade 1, Capítulo 2 — *Aquecimento: um simples tradutor*

Tradutor dirigido por sintaxe que recebe um programa como

```
let a = 42 + 5;
print a + 6;
```

e o traduz para comandos em notação pós-fixa (`push`, `pop`, `add`, `sub`, `mul`, `div`, `print`).
Um pequeno interpretador executa esses comandos sobre uma pilha e um mapa de variáveis.

```
push 42          push a
push 5           push 6
add              add
pop a            print          → 53
```

## Como compilar e executar

Requer JDK 8 ou superior.

```bash
javac -encoding UTF-8 -d bin src/*.java

java -cp bin Main                          # exemplo do enunciado
java -cp bin Main exemplos/precedencia.txt # programa de um arquivo
echo "print 2 + 3 * 4;" | java -cp bin Main -   # programa pela entrada padrão
```

> Se os acentos aparecerem trocados no terminal do Windows, rode `chcp 65001` antes
> ou execute com `java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp bin Main`.

## Testes

```bash
javac -encoding UTF-8 -d bin src/*.java test/Testes.java
java -cp bin Testes
```

São 62 testes (Scanner, tradução, execução e mensagens de erro), sem dependências externas.

## Estrutura

```
src/
├── Main.java                Liga as etapas: Scanner → Parser → Interpretador
├── Scanner.java             Análise léxica (caracteres → tokens)
├── Token.java               Tipo + texto + linha de um token
├── TokenType.java           Categorias de tokens
├── Parser.java              Análise sintática descendente recursiva + tradução
├── Command.java             Um comando da notação pós-fixa (push, pop, add, ...)
├── Interpretador.java       Executa os comandos sobre pilha e variáveis
└── TradutorException.java   Erros léxicos, sintáticos e de execução
test/Testes.java             Testes automatizados
exemplos/                    Programas de exemplo (inclusive um com erro)
```

## Gramática

Já sem recursão à esquerda; entre chaves, a ação de tradução. Cada não-terminal é um método do `Parser`.

```
program        -> statements EOF
statements     -> statement statements | ε
statement      -> letStatement | printStatement

letStatement   -> 'let' IDENT '=' expr ';'      { pop IDENT }
printStatement -> 'print' expr ';'              { print }

expr           -> term oper
oper           -> '+' term { add } oper
                | '-' term { sub } oper
                | ε

term           -> factor termOper
termOper       -> '*' factor { mul } termOper
                | '/' factor { div } termOper
                | ε

factor         -> NUMBER { push NUMBER }
                | IDENT  { push IDENT }
```

### Scanner

Reconhece números de vários dígitos, identificadores (`[A-Za-z_][A-Za-z0-9_]*`), as palavras
reservadas `let` e `print` (guardadas em uma tabela) e os símbolos `+ - * / = ;`.
Espaços, tabs e quebras de linha são ignorados.

### Comandos pós-fixos

| Comando  | Efeito                                              |
|----------|-----------------------------------------------------|
| `push x` | empilha o número `x` ou o valor da variável `x`      |
| `pop x`  | desempilha o topo e guarda na variável `x`           |
| `add`    | desempilha `b` e `a`, empilha `a + b`                |
| `sub`    | desempilha `b` e `a`, empilha `a - b`                |
| `mul`    | desempilha `b` e `a`, empilha `a * b`                |
| `div`    | desempilha `b` e `a`, empilha `a / b` (inteira)      |
| `print`  | desempilha o topo e imprime                          |

## Extensão: `*` e `/`

Seguindo o padrão de `+` e `-`, a gramática ganhou mais um nível (`term` / `termOper`) e o
`factor` passou a ser o operando. Isso dá a precedência correta e a associatividade à esquerda:

| Entrada            | Tradução                                        | Resultado |
|--------------------|-------------------------------------------------|-----------|
| `print 2 + 3 * 4;` | `push 2, push 3, push 4, mul, add, print`       | 14        |
| `print 10 - 4 - 3;`| `push 10, push 4, sub, push 3, sub, print`      | 3         |
| `print 100 / 5 / 2;`| `push 100, push 5, div, push 2, div, print`    | 10        |

O Scanner reconhece `*` e `/` (`STAR`, `SLASH`), o Parser ganhou `term`, `termOper` e `factor`,
e o Interpretador executa `mul` e `div`.

## Decisões de projeto

- **Números:** inteiros (`long`); a divisão é inteira (`7 / 2` = `3`).
- **Erros** (todos com mensagem em português e, quando faz sentido, a linha):
  - léxico: `Erro léxico (linha 1): caractere inesperado '@'`
  - sintático: `Erro de sintaxe (linha 2): esperado ';', mas encontrado 'print'`
  - execução: variável não definida, divisão por zero, pilha vazia, número fora do intervalo.
- **Variáveis** podem ser redefinidas (`let a = a + 1;`). Usar uma variável antes de defini-la
  é erro de execução.
- O Parser tem uso único: cada instância traduz um programa.

## Os passos do tutorial no código

| Passo | Assunto                                          | Onde está                                         |
|-------|--------------------------------------------------|---------------------------------------------------|
| 1     | Um simples tradutor                              | `expr`, `oper`, `emit` no `Parser`                |
| 2     | Analisador léxico (Scanner)                      | `Scanner`, `Token`, `TokenType`                   |
| 3     | Refatorando: Parser usando o Scanner             | `Parser.nextToken`, `check`, `match`              |
| 4     | Token `NUMBER`                                   | `Scanner.number`                                  |
| 5     | Parser suportando `NUMBER`                       | `Parser.factor`                                   |
| 6     | Variáveis                                        | `Scanner.identifier`, `Parser.letStatement`       |
| 7     | Comando de impressão                             | `Parser.printStatement`                           |
| 8     | Um simples interpretador                         | `Interpretador`, `Command`                        |
| —     | Extensão: `*` e `/`                              | `Parser.term/termOper`, `Interpretador` (`mul`, `div`) |
