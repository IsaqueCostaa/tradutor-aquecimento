/**
 * Passo 4: o Scanner agora reconhece números com vários dígitos.
 * (O Parser ainda espera DIGIT; ele só é atualizado no passo 5.)
 *   java -cp bin Main            (usa "42 - 5 + 123")
 */
public class Main {
    public static void main(String[] args) {
        String expressao = args.length > 0 ? args[0] : "42 - 5 + 123";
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
