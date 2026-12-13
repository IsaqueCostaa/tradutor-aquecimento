/**
 * Passo 6: tradução de programas com variáveis (só o comando let, por enquanto).
 *   java -cp bin Main
 */
public class Main {

    private static final String EXEMPLO = "let a = 42 + 5;\nlet b = a - 6;\n";

    public static void main(String[] args) {
        System.out.println("=== Programa ===");
        System.out.print(EXEMPLO);
        try {
            System.out.println("=== Tradução (pós-fixa) ===");
            System.out.print(new Parser(EXEMPLO).output());
        } catch (TradutorException e) {
            System.err.println(e.getMessage());
            System.exit(1);
        }
    }
}
