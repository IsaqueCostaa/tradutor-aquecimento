import java.nio.charset.StandardCharsets;

/**
 * Passo 1 — Um simples tradutor.
 *
 * Traduz expressões infixas formadas por dígitos isolados e pelos operadores
 * + e - (por exemplo, 9-5+2) para comandos pós-fixos, lendo a entrada
 * caractere a caractere. Ainda não existe Scanner: o Parser olha direto
 * para os bytes da entrada.
 *
 * Gramática (sem recursão à esquerda). Entre chaves, a ação de tradução:
 *
 *   expr  -> digit oper
 *   oper  -> '+' digit { add } oper
 *          | '-' digit { sub } oper
 *          | ε
 *   digit -> '0' | '1' | ... | '9'      { push digit }
 */
public class Parser {

    private final byte[] input;
    private int current = 0;
    private final StringBuilder output = new StringBuilder();
    private boolean parsed = false;

    public Parser(byte[] input) {
        this.input = input;
    }

    public Parser(String input) {
        this(input.getBytes(StandardCharsets.UTF_8));
    }

    /** Executa a análise e a tradução (só faz o trabalho na primeira chamada). */
    public void parse() {
        if (parsed) {
            return;
        }
        expr();
        if (current < input.length) {
            throw new TradutorException("Erro de sintaxe: esperado '+', '-' ou fim da entrada, "
                    + "mas encontrado '" + peek() + "' (posição " + current + ")");
        }
        parsed = true;
    }

    /** Código pós-fixo gerado, um comando por linha. */
    public String output() {
        parse();
        return output.toString();
    }

    // expr -> digit oper
    private void expr() {
        digit();
        oper();
    }

    // oper -> '+' digit { add } oper | '-' digit { sub } oper | ε
    private void oper() {
        if (peek() == '+') {
            match('+');
            digit();
            emit("add");
            oper();
        } else if (peek() == '-') {
            match('-');
            digit();
            emit("sub");
            oper();
        }
        // ε: nada a fazer
    }

    // digit -> '0' | ... | '9'   { push digit }
    private void digit() {
        char c = peek();
        if (c >= '0' && c <= '9') {
            emit("push " + c);
            match(c);
        } else {
            throw new TradutorException("Erro de sintaxe: esperado um dígito, "
                    + "mas encontrado " + describe(c) + " (posição " + current + ")");
        }
    }

    // ---- utilitários ----

    /** Caractere atual, sem consumir; '\0' no fim da entrada. */
    private char peek() {
        return current < input.length ? (char) input[current] : '\0';
    }

    private void match(char expected) {
        if (peek() == expected) {
            current++;
        } else {
            throw new TradutorException("Erro de sintaxe: esperado '" + expected + "', "
                    + "mas encontrado " + describe(peek()) + " (posição " + current + ")");
        }
    }

    private void emit(String command) {
        output.append(command).append('\n');
    }

    private static String describe(char c) {
        return c == '\0' ? "fim da entrada" : "'" + c + "'";
    }
}
