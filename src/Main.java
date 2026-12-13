import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * Liga as três etapas:  Scanner -> Parser -> Interpretador.
 *
 * Uso:
 *   java -cp bin Main              executa o exemplo do enunciado
 *   java -cp bin Main arquivo.txt  lê o programa de um arquivo
 *   java -cp bin Main -            lê o programa da entrada padrão
 */
public class Main {

    private static final String EXEMPLO = "let a = 42 + 5;\nprint a + 6;\n";

    public static void main(String[] args) {
        String source;
        try {
            source = readSource(args);
        } catch (IOException e) {
            System.err.println("Não foi possível ler a entrada: " + e.getMessage());
            System.exit(2);
            return;
        }

        System.out.println("=== Programa ===");
        System.out.print(source.endsWith("\n") ? source : source + "\n");

        try {
            String code = new Parser(source).output();
            System.out.println("=== Tradução (pós-fixa) ===");
            System.out.print(code);

            System.out.println("=== Execução ===");
            new Interpretador(code).run();
        } catch (TradutorException e) {
            System.err.println(e.getMessage());
            System.exit(1);
        }
    }

    private static String readSource(String[] args) throws IOException {
        if (args.length == 0) {
            return EXEMPLO;
        }
        if (args[0].equals("-")) {
            return readAll(System.in);
        }
        return new String(Files.readAllBytes(Paths.get(args[0])), StandardCharsets.UTF_8);
    }

    private static String readAll(InputStream in) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] chunk = new byte[4096];
        int n;
        while ((n = in.read(chunk)) != -1) {
            buffer.write(chunk, 0, n);
        }
        return new String(buffer.toByteArray(), StandardCharsets.UTF_8);
    }
}
