/**
 * Passo 3 — Refatorando o tradutor: agora o Parser usa o Scanner.
 *
 * Em vez de olhar caractere a caractere, o Parser consome tokens. Com isso os
 * espaços em branco deixam de ser problema (o Scanner já os descarta).
 *
 * Gramática (a mesma do passo 1, mas os terminais agora são tokens):
 *
 *   expr  -> digit oper
 *   oper  -> '+' digit { add } oper
 *          | '-' digit { sub } oper
 *          | ε
 *   digit -> DIGIT                      { push DIGIT }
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

    // expr -> digit oper
    private void expr() {
        digit();
        oper();
    }

    // oper -> '+' digit { add } oper | '-' digit { sub } oper | ε
    private void oper() {
        if (check(TokenType.PLUS)) {
            match(TokenType.PLUS);
            digit();
            emit("add");
            oper();
        } else if (check(TokenType.MINUS)) {
            match(TokenType.MINUS);
            digit();
            emit("sub");
            oper();
        }
        // ε: nada a fazer
    }

    // digit -> DIGIT { push DIGIT }
    private void digit() {
        if (check(TokenType.DIGIT)) {
            emit("push " + currentToken.lexeme);
            nextToken();
        } else {
            throw error("esperado um dígito");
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
            case DIGIT: return "um dígito";
            case PLUS:  return "'+'";
            case MINUS: return "'-'";
            default:    return "fim da entrada";
        }
    }

    private static String describeFound(Token token) {
        switch (token.type) {
            case EOF:   return "fim da entrada";
            case DIGIT: return "dígito " + token.lexeme;
            default:    return "'" + token.lexeme + "'";
        }
    }
}
