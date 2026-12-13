/**
 * Passo 5 — Atualizando o Parser para suportar NUMBER.
 *
 * O operando deixa de ser um dígito isolado e passa a ser um número de
 * qualquer tamanho.
 *
 * Gramática:
 *
 *   expr   -> number oper
 *   oper   -> '+' number { add } oper
 *           | '-' number { sub } oper
 *           | ε
 *   number -> NUMBER                    { push NUMBER }
 */
public class Parser {

    private final Scanner scan;
    private Token currentToken;
    private final StringBuilder output = new StringBuilder();
    private boolean parsed = false;

    public Parser(byte[] input) {
        this.scan = new Scanner(input);
    }

    public Parser(String input) {
        this.scan = new Scanner(input);
    }

    /** Executa a análise e a tradução (só faz o trabalho na primeira chamada). */
    public void parse() {
        if (parsed) {
            return;
        }
        nextToken();
        expr();
        if (!check(TokenType.EOF)) {
            throw error("esperado '+', '-' ou fim da entrada");
        }
        parsed = true;
    }

    /** Código pós-fixo gerado, um comando por linha. */
    public String output() {
        parse();
        return output.toString();
    }

    // expr -> number oper
    private void expr() {
        number();
        oper();
    }

    // oper -> '+' number { add } oper | '-' number { sub } oper | ε
    private void oper() {
        if (check(TokenType.PLUS)) {
            match(TokenType.PLUS);
            number();
            emit("add");
            oper();
        } else if (check(TokenType.MINUS)) {
            match(TokenType.MINUS);
            number();
            emit("sub");
            oper();
        }
        // ε: nada a fazer
    }

    // number -> NUMBER { push NUMBER }
    private void number() {
        if (check(TokenType.NUMBER)) {
            emit("push " + currentToken.lexeme);
            nextToken();
        } else {
            throw error("esperado um número");
        }
    }

    // ---- utilitários ----

    private void nextToken() {
        currentToken = scan.nextToken();
    }

    private boolean check(TokenType type) {
        return currentToken.type == type;
    }

    private void match(TokenType expected) {
        if (check(expected)) {
            nextToken();
        } else {
            throw error("esperado " + describe(expected));
        }
    }

    private void emit(String command) {
        output.append(command).append('\n');
    }

    private TradutorException error(String expected) {
        return new TradutorException("Erro de sintaxe (linha " + currentToken.line + "): "
                + expected + ", mas encontrado " + describeFound(currentToken));
    }

    private static String describe(TokenType type) {
        switch (type) {
            case NUMBER: return "um número";
            case PLUS:   return "'+'";
            case MINUS:  return "'-'";
            default:     return "fim da entrada";
        }
    }

    private static String describeFound(Token token) {
        switch (token.type) {
            case EOF:    return "fim da entrada";
            case NUMBER: return "número " + token.lexeme;
            default:     return "'" + token.lexeme + "'";
        }
    }
}
