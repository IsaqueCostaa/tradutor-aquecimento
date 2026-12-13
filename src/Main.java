/**
 * Passo 1: traduz uma expressão de dígitos isolados, sem espaços.
 *   java -cp bin Main            (usa 9-5+2)
 *   java -cp bin Main 3+4-1
 */
public class Main {
    public static void main(String[] args) {
        String expressao = args.length > 0 ? args[0] : "9-5+2";
        System.out.println("Expressão: " + expressao);
        try {
            System.out.print(new Parser(expressao).output());
        } catch (TradutorException e) {
            System.err.println(e.getMessage());
            System.exit(1);
        }
    }
}
