/**
 * Analisador sintático descendente recursivo com tradução dirigida pela sintaxe.
 *
 * Consome os tokens do Scanner e, ao reconhecer cada construção da linguagem,
 * emite os comandos da notação pós-fixa (push, pop, add, sub, mul, div, print).
 *
 * Gramática (já sem recursão à esquerda). Entre chaves, a ação de tradução:
 *
 *   program        -> statements EOF
 *   statements     -> statement statements | ε
 *   statement      -> letStatement | printStatement
 *
 *   letStatement   -> 'let' IDENT '=' expr ';'      { pop IDENT }
 *   printStatement -> 'print' expr ';'              { print }
 *
 *   expr           -> term oper
 *   oper           -> '+' term { add } oper
 *                   | '-' term { sub } oper
 *                   | ε
 *
 *   term           -> factor termOper
 *   termOper       -> '*' factor { mul } termOper
 *                   | '/' factor { div } termOper
 *                   | ε
 *
 *   factor         -> NUMBER { push NUMBER }
 *                   | IDENT  { push IDENT }
 *
 * A separação em expr/term/factor é o que dá a precedência correta: * e / "grudam"
 * mais forte que + e -, e todos os operadores associam da esquerda para a direita.
 *
 * Cada não-terminal é um método. Um Parser traduz um único programa (uso único).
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

    // ------------------------------------------------------------------
    // Não-terminais da gramática
    // ------------------------------------------------------------------

    // program -> statements EOF
    private void program() {
        statements();
        if (!check(TokenType.EOF)) {
            throw error("esperado 'let', 'print' ou fim do programa");
        }
    }

    // statements -> statement statements | ε
    private void statements() {
        if (check(TokenType.LET) || check(TokenType.PRINT)) {
            statement();
            statements();
        }
    }

    // statement -> letStatement | printStatement
    private void statement() {
        if (check(TokenType.LET)) {
            letStatement();
        } else {
            printStatement();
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

    // printStatement -> 'print' expr ';'   { print }
    private void printStatement() {
        match(TokenType.PRINT);
        expr();
        match(TokenType.SEMICOLON);
        emit("print");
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

    // term -> factor termOper
    private void term() {
        factor();
        termOper();
    }

    // termOper -> '*' factor { mul } termOper | '/' factor { div } termOper | ε
    private void termOper() {
        if (check(TokenType.STAR)) {
            match(TokenType.STAR);
            factor();
            emit("mul");
            termOper();
        } else if (check(TokenType.SLASH)) {
            match(TokenType.SLASH);
            factor();
            emit("div");
            termOper();
        }
        // ε: nada a fazer
    }

    // factor -> NUMBER { push NUMBER } | IDENT { push IDENT }
    private void factor() {
        if (check(TokenType.NUMBER) || check(TokenType.IDENT)) {
            emit("push " + currentToken.lexeme);
            nextToken();
        } else {
            throw error("esperado número ou identificador");
        }
    }

    // ------------------------------------------------------------------
    // Utilitários
    // ------------------------------------------------------------------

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
            case PRINT:     return "'print'";
            case PLUS:      return "'+'";
            case MINUS:     return "'-'";
            case STAR:      return "'*'";
            case SLASH:     return "'/'";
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
