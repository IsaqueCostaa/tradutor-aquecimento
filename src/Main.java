/**
 * Passo 5: tradução de expressões com números de vários dígitos.
 *   java -cp bin Main            (usa "42 - 5 + 123")
 *   java -cp bin Main "1000 + 2000 - 3"
 */
public class Main {
    public static void main(String[] args) {
        String expressao = args.length > 0 ? args[0] : "42 - 5 + 123";
        System.out.println("Expressão: " + expressao);
        try {
            System.out.print(new Parser(expressao).output());
        } catch (TradutorException e) {
            System.err.println(e.getMessage());
            System.exit(1);
        }
    }
}
