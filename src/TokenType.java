/**
 * Categorias de tokens reconhecidas pelo Scanner (passo 7).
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

    // pontuação
    EQ,         // =
    SEMICOLON,  // ;

    EOF         // fim da entrada
}
