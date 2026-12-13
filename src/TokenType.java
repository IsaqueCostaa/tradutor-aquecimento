/**
 * Categorias de tokens reconhecidas pelo Scanner (passo 2).
 */
public enum TokenType {
    DIGIT,   // 0..9, um único dígito (no passo 4 isto vira NUMBER)
    PLUS,    // +
    MINUS,   // -
    EOF      // fim da entrada
}
