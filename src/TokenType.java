/**
 * Categorias de tokens reconhecidas pelo Scanner.
 */
public enum TokenType {
    // literais e nomes
    NUMBER,     // 0, 42, 1234
    IDENT,      // a, total, x_1

    // palavras reservadas
    LET,        // let
    PRINT,      // print

    // operadores aritméticos
    PLUS,       // +
    MINUS,      // -
    STAR,       // *
    SLASH,      // /

    // pontuação
    EQ,         // =
    SEMICOLON,  // ;

    EOF         // fim da entrada
}
