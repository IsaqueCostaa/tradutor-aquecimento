/**
 * Passo 2: mostra os tokens produzidos pelo Scanner.
 *   java -cp bin Main            (usa "9 - 5 + 2")
 *   java -cp bin Main "3 + 4"
 */
public class Main {
    public static void main(String[] args) {
        String expressao = args.length > 0 ? args[0] : "9 - 5 + 2";
        System.out.println("Expressão: " + expressao);
        try {
            Scanner scanner = new Scanner(expressao);
            Token token;
            do {
                token = scanner.nextToken();
                System.out.println(token);
            } while (token.type != TokenType.EOF);
        } catch (TradutorException e) {
            System.err.println(e.getMessage());
            System.exit(1);
        }
    }
}
