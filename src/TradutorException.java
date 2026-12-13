/**
 * Erro lançado pelo tradutor: léxico (Scanner), sintático (Parser)
 * ou de execução (Interpretador). A mensagem já vem pronta para ser exibida.
 */
public class TradutorException extends RuntimeException {
    public TradutorException(String message) {
        super(message);
    }
}
