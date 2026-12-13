import java.nio.charset.StandardCharsets;

/**
 * Passo 2 — Analisador léxico (Scanner).
 *
 * Transforma o texto da entrada em uma sequência de tokens.
 * Neste passo reconhece apenas dígitos isolados (0..9) e os símbolos + e -,
 * e ignora espaços em branco.
 */
public class Scanner {

    private final String source;
    private int current = 0;   // posição do próximo caractere a ser lido
    private int line = 1;      // linha atual (usada nas mensagens de erro)

    public Scanner(byte[] input) {
        this(new String(input, StandardCharsets.UTF_8));
    }

    public Scanner(String input) {
        this.source = input;
    }

    /** Devolve o próximo token. No fim da entrada devolve EOF (quantas vezes for pedido). */
    public Token nextToken() {
        skipWhitespace();

        if (isAtEnd()) {
            return new Token(TokenType.EOF, "", line);
        }

        char ch = peek();
        advance();

        if (isDigit(ch)) {
            return new Token(TokenType.DIGIT, String.valueOf(ch), line);
        }

        switch (ch) {
            case '+': return new Token(TokenType.PLUS, "+", line);
            case '-': return new Token(TokenType.MINUS, "-", line);
            default:
                throw new TradutorException(
                        "Erro léxico (linha " + line + "): caractere inesperado '" + ch + "'");
        }
    }

    private void skipWhitespace() {
        while (!isAtEnd()) {
            char ch = peek();
            if (ch == '\n') {
                line++;
                advance();
            } else if (Character.isWhitespace(ch)
                    || ch == '\u00A0'      // espaço "não separável" (comum ao colar texto)
                    || ch == '\uFEFF') {   // BOM no início de arquivos salvos como UTF-8 com BOM
                advance();
            } else {
                break;
            }
        }
    }

    private boolean isAtEnd() {
        return current >= source.length();
    }

    private char peek() {
        return source.charAt(current);
    }

    private char advance() {
        return source.charAt(current++);
    }

    private static boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }
}
