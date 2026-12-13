import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Testes automatizados (sem bibliotecas externas).
 *
 * Compilar e executar, a partir da raiz do projeto:
 *   javac -encoding UTF-8 -d bin src/*.java test/Testes.java
 *   java -cp bin Testes
 */
public class Testes {

    private static int passou = 0;
    private static int falhou = 0;

    public static void main(String[] args) {
        testesScanner();
        testesParser();
        testesErrosDeSintaxe();
        testesInterpretador();
        testesErrosDeExecucao();
        testesCommand();

        System.out.println();
        System.out.println(passou + " testes passaram, " + falhou + " falharam.");
        if (falhou > 0) {
            System.exit(1);
        }
    }

    // ------------------------------------------------------------------
    // Scanner
    // ------------------------------------------------------------------

    private static void testesScanner() {
        igual("scanner: exemplo do enunciado",
                "LET IDENT(a) EQ NUMBER(42) PLUS NUMBER(5) SEMICOLON PRINT IDENT(a) PLUS NUMBER(6) SEMICOLON EOF",
                tokens("let a = 42 + 5; print a + 6;"));

        igual("scanner: números com vários dígitos e os 4 operadores",
                "NUMBER(1234) STAR NUMBER(56) SLASH NUMBER(7) MINUS NUMBER(8) PLUS NUMBER(900) EOF",
                tokens("1234*56/7-8+900"));

        igual("scanner: espaços, tabs e quebras de linha são ignorados",
                "LET IDENT(x) EQ NUMBER(7) SEMICOLON EOF",
                tokens("  let\tx\r\n=\n  7 ;  \n"));

        igual("scanner: palavra reservada só vale se for a palavra inteira",
                "IDENT(letter) IDENT(printer) IDENT(let_1) IDENT(print1) EOF",
                tokens("letter printer let_1 print1"));

        igual("scanner: identificadores com dígitos e sublinhado",
                "IDENT(total_2) IDENT(_x) IDENT(X1) EOF",
                tokens("total_2 _x X1"));

        igual("scanner: palavras reservadas diferenciam maiúsculas de minúsculas",
                "IDENT(LET) IDENT(Print) EOF",
                tokens("LET Print"));

        igual("scanner: entrada vazia", "EOF", tokens(""));
        igual("scanner: só espaços", "EOF", tokens("  \n\t "));

        igual("scanner: espaço não separável e BOM contam como espaço em branco",
                "LET IDENT(a) EQ NUMBER(1) SEMICOLON EOF",
                tokens("\uFEFFlet\u00A0a = 1;"));

        Scanner s = new Scanner("7");
        s.nextToken();
        igual("scanner: EOF pode ser pedido várias vezes",
                "EOF EOF",
                s.nextToken().type + " " + s.nextToken().type);

        Scanner s2 = new Scanner("a\n\nb");
        s2.nextToken();
        igual("scanner: contagem de linhas", 3, s2.nextToken().line);

        erro("scanner: caractere inválido", () -> tokens("let a = 3 @ 4;"),
                "caractere inesperado '@'");
    }

    // ------------------------------------------------------------------
    // Parser (tradução para pós-fixa)
    // ------------------------------------------------------------------

    private static void testesParser() {
        igual("parser: exemplo do enunciado",
                posfixa("push 42", "push 5", "add", "pop a", "push a", "push 6", "add", "print"),
                traduz("let a = 42 + 5; print a + 6;"));

        igual("parser: soma e subtração associam à esquerda",
                posfixa("push 10", "push 4", "sub", "push 3", "sub", "print"),
                traduz("print 10 - 4 - 3;"));

        igual("parser: números com vários dígitos",
                posfixa("push 123", "push 4567", "add", "push 89", "sub", "print"),
                traduz("print 123 + 4567 - 89;"));

        igual("parser: * tem precedência sobre + (2 + 3 * 4)",
                posfixa("push 2", "push 3", "push 4", "mul", "add", "print"),
                traduz("print 2 + 3 * 4;"));

        igual("parser: * tem precedência sobre + (2 * 3 + 4)",
                posfixa("push 2", "push 3", "mul", "push 4", "add", "print"),
                traduz("print 2 * 3 + 4;"));

        igual("parser: / associa à esquerda (100 / 5 / 2)",
                posfixa("push 100", "push 5", "div", "push 2", "div", "print"),
                traduz("print 100 / 5 / 2;"));

        igual("parser: * e / têm a mesma precedência (8 / 2 * 3)",
                posfixa("push 8", "push 2", "div", "push 3", "mul", "print"),
                traduz("print 8 / 2 * 3;"));

        igual("parser: expressão sem espaços",
                posfixa("push 1", "push 2", "push 3", "mul", "add", "push 4", "push 2", "div", "sub", "print"),
                traduz("print 1+2*3-4/2;"));

        igual("parser: variáveis nas expressões",
                posfixa("push 5", "pop x", "push x", "push x", "mul", "push 1", "add", "pop y"),
                traduz("let x = 5; let y = x * x + 1;"));

        igual("parser: vários comandos em várias linhas, com indentação",
                posfixa("push 1", "pop a", "push a", "print", "push 2", "print"),
                traduz("let a = 1;\n    print a;\n\n\tprint 2;\n"));

        igual("parser: programa vazio", "", traduz(""));
        igual("parser: só espaços", "", traduz("  \n  "));

        Parser p = new Parser("print 1;");
        p.parse();
        p.parse();
        igual("parser: chamar parse() duas vezes não duplica a saída",
                posfixa("push 1", "print"), p.output());
    }

    private static void testesErrosDeSintaxe() {
        erro("sintaxe: falta ';' no fim", () -> traduz("let a = 1"),
                "esperado ';', mas encontrado fim da entrada");
        erro("sintaxe: falta o identificador", () -> traduz("let = 1;"),
                "esperado um identificador, mas encontrado '='");
        erro("sintaxe: falta o '='", () -> traduz("let a 1;"),
                "esperado '=', mas encontrado número 1");
        erro("sintaxe: print sem expressão", () -> traduz("print ;"),
                "esperado número ou identificador, mas encontrado ';'");
        erro("sintaxe: operador sem operando", () -> traduz("print 1 + ;"),
                "esperado número ou identificador");
        erro("sintaxe: dois operadores seguidos", () -> traduz("print 1 +* 2;"),
                "esperado número ou identificador, mas encontrado '*'");
        erro("sintaxe: dois operandos seguidos", () -> traduz("print 1 2;"),
                "esperado ';', mas encontrado número 2");
        erro("sintaxe: expressão solta, sem let/print", () -> traduz("1 + 2;"),
                "esperado 'let', 'print' ou fim do programa");
        erro("sintaxe: palavra reservada como nome de variável", () -> traduz("let let = 1;"),
                "esperado um identificador, mas encontrado 'let'");
        erro("sintaxe: o erro informa a linha", () -> traduz("let a = 1;\nprint ;"),
                "linha 2");
    }

    // ------------------------------------------------------------------
    // Interpretador (programa completo: fonte -> pós-fixa -> resultado)
    // ------------------------------------------------------------------

    private static void testesInterpretador() {
        igual("exec: exemplo do enunciado", "53", executa("let a = 42 + 5; print a + 6;"));
        igual("exec: precedência (2 + 3 * 4)", "14", executa("print 2 + 3 * 4;"));
        igual("exec: precedência (10 - 2 * 3)", "4", executa("print 10 - 2 * 3;"));
        igual("exec: subtração associa à esquerda", "3", executa("print 10 - 4 - 3;"));
        igual("exec: divisão associa à esquerda", "10", executa("print 100 / 5 / 2;"));
        igual("exec: divisão é inteira", "3", executa("print 7 / 2;"));
        igual("exec: divisão inteira e depois multiplicação", "6", executa("print 7 / 2 * 2;"));
        igual("exec: resultado negativo", "-2", executa("print 3 - 5;"));
        igual("exec: números grandes", "123456789000", executa("print 123456789 * 1000;"));
        igual("exec: print de um número só", "7", executa("print 7;"));
        igual("exec: variáveis em cadeia", "20", executa("let a = 5; let b = a * a; print b - a;"));
        igual("exec: vários prints, na ordem", "1,2,3", executa("print 1; print 2; print 3;"));
        igual("exec: variável pode ser redefinida", "2", executa("let a = 1; let a = a + 1; print a;"));
        igual("exec: programa em várias linhas",
                "30,5",
                executa("let x = 10;\nlet y = 20;\nprint x + y;\n\nprint y / 4;\n"));
        igual("exec: programa vazio não imprime nada", "", executa(""));

        // o interpretador também guarda o valor final das variáveis
        Interpretador i = new Interpretador(traduz("let a = 2; let b = a * 3;"), new PrintStream(new ByteArrayOutputStream()));
        i.run();
        igual("exec: mapa de variáveis", "{a=2, b=6}", i.variables().toString());
    }

    private static void testesErrosDeExecucao() {
        erro("exec: variável não definida", () -> executa("print x;"),
                "variável 'x' não definida");
        erro("exec: divisão por zero", () -> executa("print 1 / 0;"),
                "divisão por zero");
        erro("exec: divisão por variável zero", () -> executa("let a = 0; print 5 / a;"),
                "divisão por zero");
        erro("exec: número fora do intervalo", () -> executa("print 99999999999999999999;"),
                "fora do intervalo");
        erro("exec: pilha vazia", () -> new Interpretador("add\n").run(),
                "pilha vazia");
        erro("exec: comando desconhecido", () -> new Interpretador("foo\n").run(),
                "comando desconhecido 'foo'");
        erro("exec: push sem argumento", () -> new Interpretador("push\n").run(),
                "requer um argumento");
        erro("exec: add com argumento", () -> new Interpretador("add 3\n").run(),
                "não aceita argumento");
    }

    private static void testesCommand() {
        igual("command: push", "push 42", Command.parse("push 42").toString());
        igual("command: ignora espaços extras e maiúsculas", "add", Command.parse("  ADD  ").toString());
        igual("command: pop com variável", "pop total", Command.parse("pop total").toString());
    }

    // ------------------------------------------------------------------
    // Utilitários dos testes
    // ------------------------------------------------------------------

    /** Lista os tokens como "LET IDENT(a) EQ ... EOF". */
    private static String tokens(String fonte) {
        Scanner scanner = new Scanner(fonte);
        List<String> lista = new ArrayList<>();
        Token t;
        do {
            t = scanner.nextToken();
            boolean comTexto = t.type == TokenType.NUMBER || t.type == TokenType.IDENT;
            lista.add(comTexto ? t.type + "(" + t.lexeme + ")" : t.type.toString());
        } while (t.type != TokenType.EOF);
        return String.join(" ", lista);
    }

    private static String traduz(String fonte) {
        return new Parser(fonte).output();
    }

    /** Junta os comandos pós-fixos, um por linha, como o Parser os produz. */
    private static String posfixa(String... comandos) {
        StringBuilder sb = new StringBuilder();
        for (String c : comandos) {
            sb.append(c).append('\n');
        }
        return sb.toString();
    }

    /** Traduz, executa e devolve o que foi impresso, separado por vírgulas. */
    private static String executa(String fonte) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        new Interpretador(traduz(fonte), new PrintStream(buffer)).run();
        String texto = buffer.toString().trim();
        return texto.isEmpty() ? "" : texto.replaceAll("\\s*\\R\\s*", ",");
    }

    private static void igual(String nome, Object esperado, Object obtido) {
        if (esperado.equals(obtido)) {
            passou++;
            System.out.println("  ok   " + nome);
        } else {
            falhou++;
            System.out.println("  FALHOU " + nome);
            System.out.println("         esperado: " + mostra(esperado));
            System.out.println("         obtido:   " + mostra(obtido));
        }
    }

    /** Espera que a ação lance TradutorException cuja mensagem contenha o trecho dado. */
    private static void erro(String nome, Runnable acao, String trechoDaMensagem) {
        try {
            acao.run();
            falhou++;
            System.out.println("  FALHOU " + nome + " (nenhum erro foi lançado)");
        } catch (TradutorException e) {
            if (e.getMessage().contains(trechoDaMensagem)) {
                passou++;
                System.out.println("  ok   " + nome);
            } else {
                falhou++;
                System.out.println("  FALHOU " + nome);
                System.out.println("         esperado trecho: " + trechoDaMensagem);
                System.out.println("         mensagem:        " + e.getMessage());
            }
        }
    }

    private static String mostra(Object o) {
        return String.valueOf(o).replace("\n", "\\n");
    }
}
