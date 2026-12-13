/**
 * Passo 6 — Parser com variáveis: o comando let.
 *
 * Agora a entrada é um programa: uma sequência de comandos let, e os
 * operandos podem ser números ou variáveis.
 *
 * Gramática. Entre chaves, a ação de tradução:
 *
 *   program      -> statements EOF
 *   statements   -> letStatement statements | ε
 *   letStatement -> 'let' IDENT '=' expr ';'     { pop IDENT }
 *
 *   expr         -> term oper
 *   oper         -> '+' term { add } oper
 *                 | '-' term { sub } oper
 *                 | ε
 *   term         -> NUMBER { push NUMBER }
 *                 | IDENT  { push IDENT }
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
        program();
        parsed = true;
    }

    /** Código pós-fixo gerado, um comando por linha. */
    public String output() {
        parse();
        return output.toString();
    }

    // program -> statements EOF
    private void program() {
        statements();
        if (!check(TokenType.EOF)) {
            throw error("esperado 'let' ou fim do programa");
        }
    }

    // statements -> letStatement statements | ε
    private void statements() {
        if (check(TokenType.LET)) {
            letStatement();
            statements();
        }
    }

    // letStatement -> 'let' IDENT '=' expr ';'   { pop IDENT }
    private void letStatement() {
        match(TokenType.LET);
        String name = currentToken.lexeme;
        match(TokenType.IDENT);
        match(TokenType.EQ);
        expr();
        match(TokenType.SEMICOLON);
        emit("pop " + name);
    }

    // expr -> term oper
    private void expr() {
        term();
        oper();
    }

    // oper -> '+' term { add } oper | '-' term { sub } oper | ε
    private void oper() {
        if (check(TokenType.PLUS)) {
            match(TokenType.PLUS);
            term();
            emit("add");
            oper();
        } else if (check(TokenType.MINUS)) {
            match(TokenType.MINUS);
            term();
            emit("sub");
            oper();
        }
        // ε: nada a fazer
    }

    // term -> NUMBER { push NUMBER } | IDENT { push IDENT }
    private void term() {
        if (check(TokenType.NUMBER) || check(TokenType.IDENT)) {
            emit("push " + currentToken.lexeme);
            nextToken();
        } else {
            throw error("esperado número ou identificador");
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
            case NUMBER:    return "um número";
            case IDENT:     return "um identificador";
            case LET:       return "'let'";
            case PLUS:      return "'+'";
            case MINUS:     return "'-'";
            case EQ:        return "'='";
            case SEMICOLON: return "';'";
            default:        return "fim da entrada";
        }
    }

    private static String describeFound(Token token) {
        switch (token.type) {
            case EOF:    return "fim da entrada";
            case NUMBER: return "número " + token.lexeme;
            case IDENT:  return "identificador '" + token.lexeme + "'";
            default:     return "'" + token.lexeme + "'";
        }
    }
}
