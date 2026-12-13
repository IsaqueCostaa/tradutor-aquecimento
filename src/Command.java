import java.util.Locale;

/**
 * Um comando da notação pós-fixa (máquina de pilha), como aparece na saída do Parser:
 *
 *   push x   empilha o número x, ou o valor da variável x
 *   pop x    desempilha o topo e guarda na variável x
 *   add      desempilha b e a, empilha a + b
 *   sub      desempilha b e a, empilha a - b
 *   mul      desempilha b e a, empilha a * b
 *   div      desempilha b e a, empilha a / b (divisão inteira)
 *   print    desempilha o topo e imprime
 */
public final class Command {

    public enum Op {
        PUSH(true), POP(true), ADD(false), SUB(false), MUL(false), DIV(false), PRINT(false);

        final boolean hasArg;

        Op(boolean hasArg) {
            this.hasArg = hasArg;
        }
    }

    public final Op op;
    public final String arg;   // null nos comandos sem argumento

    public Command(Op op, String arg) {
        this.op = op;
        this.arg = arg;
    }

    /** Lê um comando a partir de uma linha de texto, por exemplo "push 42" ou "add". */
    public static Command parse(String line) {
        String[] parts = line.trim().split("\\s+");
        String name = parts[0].toLowerCase(Locale.ROOT);

        Op op = null;
        for (Op candidate : Op.values()) {
            if (candidate.name().toLowerCase(Locale.ROOT).equals(name)) {
                op = candidate;
            }
        }
        if (op == null) {
            throw new TradutorException("Erro de execução: comando desconhecido '" + parts[0] + "'");
        }

        if (op.hasArg && parts.length != 2) {
            throw new TradutorException("Erro de execução: o comando '" + name + "' requer um argumento");
        }
        if (!op.hasArg && parts.length != 1) {
            throw new TradutorException("Erro de execução: o comando '" + name + "' não aceita argumento");
        }
        return new Command(op, op.hasArg ? parts[1] : null);
    }

    @Override
    public String toString() {
        String name = op.name().toLowerCase(Locale.ROOT);
        return arg == null ? name : name + " " + arg;
    }
}
