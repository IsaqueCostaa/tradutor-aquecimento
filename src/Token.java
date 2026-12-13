/**
 * Um token: a categoria (type), o texto original (lexeme) e a linha em que apareceu.
 */
public class Token {
    public final TokenType type;
    public final String lexeme;
    public final int line;

    public Token(TokenType type, String lexeme, int line) {
        this.type = type;
        this.lexeme = lexeme;
        this.line = line;
    }

    @Override
    public String toString() {
        if (type == TokenType.EOF) {
            return "<EOF>";
        }
        return "<" + type + ", " + lexeme + ">";
    }
}
