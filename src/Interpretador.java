import java.io.PrintStream;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Executa o código pós-fixo gerado pelo Parser, usando
 *   - uma pilha de valores, e
 *   - um mapa de variáveis (nome -> valor).
 * Cada comando print escreve o valor do topo da pilha em uma linha.
 *
 * Os números são inteiros (long) e a divisão é inteira (7 / 2 = 3).
 */
public class Interpretador {

    private final String code;
    private final PrintStream out;
    private final Deque<Long> stack = new ArrayDeque<>();
    private final Map<String, Long> variables = new LinkedHashMap<>();

    public Interpretador(String code) {
        this(code, System.out);
    }

    public Interpretador(String code, PrintStream out) {
        this.code = code;
        this.out = out;
    }

    /** Executa o programa, um comando por linha. */
    public void run() {
        for (String line : code.split("\\R")) {
            if (line.trim().isEmpty()) {
                continue;
            }
            execute(Command.parse(line));
        }
    }

    /** Valor final de cada variável (somente leitura). */
    public Map<String, Long> variables() {
        return Collections.unmodifiableMap(variables);
    }

    private void execute(Command cmd) {
        switch (cmd.op) {
            case PUSH:
                stack.push(valueOf(cmd.arg));
                break;
            case POP:
                variables.put(cmd.arg, pop());
                break;
            case ADD: {
                long b = pop();
                long a = pop();
                stack.push(a + b);
                break;
            }
            case SUB: {
                long b = pop();
                long a = pop();
                stack.push(a - b);
                break;
            }
            case MUL: {
                long b = pop();
                long a = pop();
                stack.push(a * b);
                break;
            }
            case DIV: {
                long b = pop();
                long a = pop();
                if (b == 0) {
                    throw new TradutorException("Erro de execução: divisão por zero");
                }
                stack.push(a / b);
                break;
            }
            case PRINT:
                out.println(pop());
                break;
        }
    }

    /** O argumento de push é um número ou o nome de uma variável. */
    private long valueOf(String operand) {
        char first = operand.charAt(0);
        if ((first >= '0' && first <= '9') || first == '-') {
            try {
                return Long.parseLong(operand);
            } catch (NumberFormatException e) {
                throw new TradutorException(
                        "Erro de execução: o número " + operand + " está fora do intervalo permitido");
            }
        }
        Long value = variables.get(operand);
        if (value == null) {
            throw new TradutorException("Erro de execução: variável '" + operand + "' não definida");
        }
        return value;
    }

    private long pop() {
        if (stack.isEmpty()) {
            throw new TradutorException("Erro de execução: pilha vazia");
        }
        return stack.pop();
    }
}
