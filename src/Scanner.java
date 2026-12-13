import java.nio.charset.StandardCharsets;

/**
 * Passo 4 — Suportando o tipo de token NUMBER.
 *
 * O Scanner agora agrupa todos os dígitos seguidos em um único token NUMBER
 * (por exemplo, "1234" vira <NUMBER, 1234>), em vez de um token por dígito.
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

        if (isDigit(ch)) {
            return number();
        }

        advance();
        switch (ch) {
            case '+': return new Token(TokenType.PLUS, "+", line);
            case '-': return new Token(TokenType.MINUS, "-", line);
            default:
                throw new TradutorException(
                        "Erro léxico (linha " + line + "): caractere inesperado '" + ch + "'");
        }
    }

    // number -> digit+
    private Token number() {
        int start = current;
        while (!isAtEnd() && isDigit(peek())) {
            advance();
        }
        return new Token(TokenType.NUMBER, source.substring(start, current), line);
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
