/**
 * Categorias de tokens reconhecidas pelo Scanner (passo 4).
 */
public enum TokenType {
    NUMBER,  // um ou mais dígitos: 7, 42, 1234
    DIGIT,   // dígito isolado (deixa de ser usado; sai no passo 5, quando o Parser passar a usar NUMBER)
    PLUS,    // +
    MINUS,   // -
    EOF      // fim da entrada
}
