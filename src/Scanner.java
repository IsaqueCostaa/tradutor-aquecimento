import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Analisador léxico: transforma o texto do programa em uma sequência de tokens.
 *
 * Reconhece:
 *   - números de um ou mais dígitos             (42, 1234)
 *   - identificadores                           (a, total, x_1)
 *   - palavras reservadas                       (let, print)
 *   - símbolos                                  (+ - * / = ;)
 * e ignora espaços em branco (espaço, tab, quebras de linha).
 */
public class Scanner {

    // Tabela de palavras reservadas: um identificador que esteja aqui vira palavra-chave.
    private static final Map<String, TokenType> keywords = new HashMap<>();

    static {
        keywords.put("let", TokenType.LET);
        keywords.put("print", TokenType.PRINT);
    }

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
        if (isAlpha(ch)) {
            return identifier();
        }

        advance();
        switch (ch) {
            case '+': return new Token(TokenType.PLUS, "+", line);
            case '-': return new Token(TokenType.MINUS, "-", line);
            case '*': return new Token(TokenType.STAR, "*", line);
            case '/': return new Token(TokenType.SLASH, "/", line);
            case '=': return new Token(TokenType.EQ, "=", line);
            case ';': return new Token(TokenType.SEMICOLON, ";", line);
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

    // identifier -> (letter | '_') (letter | digit | '_')*
    // Se o texto estiver na tabela de palavras reservadas, o token é a palavra-chave.
    private Token identifier() {
        int start = current;
        while (!isAtEnd() && isAlphaNumeric(peek())) {
            advance();
        }
        String text = source.substring(start, current);
        TokenType type = keywords.containsKey(text) ? keywords.get(text) : TokenType.IDENT;
        return new Token(type, text, line);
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

    private static boolean isAlpha(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || c == '_';
    }

    private static boolean isAlphaNumeric(char c) {
        return isAlpha(c) || isDigit(c);
    }
}
