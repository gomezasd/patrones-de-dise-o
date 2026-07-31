import java.util.*;

// Contrato compartido por todos los nodos del árbol (patrón Composite).
// interpret() permite que cada nodo se evalúe a sí mismo (patrón Interpreter).
// accept() es el gancho para que un Visitor externo procese el nodo más adelante.
interface Expression {
    int interpret();
    void accept(Visitor v);
}

// Nodo hoja: representa un número simple.
// No tiene nada que calcular, solo devuelve su propio valor.
class NumberExpr implements Expression {
    int value; // el número que guarda este nodo

    NumberExpr(int value) {
        this.value = value; // se asigna el valor recibido
    }

    public int interpret() {
        return value; // un número se resuelve a sí mismo
    }

    public void accept(Visitor v) {
        v.visit(this); // se entrega al visitante que esté recorriendo el árbol
    }
}

// Patrón Strategy: contrato para "cómo se calcula" una operación entre dos números.
interface OperationStrategy {
    int apply(int left, int right);
}

// Estrategia concreta para la suma.
class AddStrategy implements OperationStrategy {
    public int apply(int left, int right) {
        return left + right;
    }
}

// Estrategia concreta para la multiplicación.
// Misma interfaz que AddStrategy, así que se pueden intercambiar sin problema.
class MultiplyStrategy implements OperationStrategy {
    public int apply(int left, int right) {
        return left * right;
    }
}

// Nodo rama del árbol (patrón Composite): une dos sub-expresiones.
class BinaryExpr implements Expression {
    Expression left, right;       // las dos ramas (pueden ser números u otras operaciones)
    OperationStrategy strategy;   // la estrategia que decide cómo calcular esta operación
    char symbol;                  // el símbolo del operador, solo para mostrarlo en pantalla

    BinaryExpr(Expression left, char symbol, Expression right, OperationStrategy strategy) {
        this.left = left;
        this.right = right;
        this.symbol = symbol;
        this.strategy = strategy;
    }

    public int interpret() {
        // Línea clave: primero se resuelven las dos ramas de forma recursiva
        // (Interpreter), y luego la estrategia inyectada decide la operación (Strategy).
        return strategy.apply(left.interpret(), right.interpret());
    }

    public void accept(Visitor v) {
        v.visit(this); // igual que en NumberExpr, se entrega al visitante
    }
}

// Patrón Visitor: un método "visit" por cada tipo de nodo.
// Esto es doble despacho: el nodo llama a accept(), y accept() llama
// de vuelta al método visit() correcto, sin necesitar ningún instanceof.
interface Visitor {
    void visit(NumberExpr n);
    void visit(BinaryExpr b);
}

// Visitante concreto: reconstruye la expresión como texto legible,
// recorriendo el árbol desde afuera, sin tocar las clases NumberExpr ni BinaryExpr.
class PrintVisitor implements Visitor {
    public void visit(NumberExpr n) {
        System.out.print(n.value); // un número se imprime directo
    }

    public void visit(BinaryExpr b) {
        System.out.print("(");
        b.left.accept(this);              // visita recursivamente la rama izquierda
        System.out.print(" " + b.symbol + " ");
        b.right.accept(this);             // visita recursivamente la rama derecha
        System.out.print(")");
    }
}

// Patrón Factory: el único lugar del programa donde se decide qué nodo construir.
class ExpressionFactory {

    // Convierte un token de texto (ej: "3") en un nodo NumberExpr.
    static Expression createNumber(String token) {
        return new NumberExpr(Integer.parseInt(token));
    }

    // Según el operador recibido, elige la estrategia correcta
    // y arma un BinaryExpr ya listo para usar.
    static Expression createOperation(Expression left, char op, Expression right) {
        OperationStrategy strategy = switch (op) {
            case '+' -> new AddStrategy();
            case '*' -> new MultiplyStrategy();
            default -> throw new RuntimeException("Operador no soportado: " + op);
        };
        return new BinaryExpr(left, op, right, strategy);
    }
}

// Patrón Command: contrato simple para "algo que se puede ejecutar".
interface Command {
    void execute();
}

// Empaqueta una expresión completa como una instrucción ejecutable,
// en vez de evaluarla al momento. Así se puede guardar y correr después.
class EvaluateCommand implements Command {
    String label;           // etiqueta para identificar la instrucción (ej: "Expression 1")
    Expression expression;  // la expresión que se va a evaluar

    EvaluateCommand(String label, Expression expression) {
        this.label = label;
        this.expression = expression;
    }

    public void execute() {
        PrintVisitor printer = new PrintVisitor();
        System.out.print(label + ": ");
        expression.accept(printer);                 // imprime la expresión como texto
        System.out.println(" = " + expression.interpret()); // imprime el resultado real
    }
}

// Pequeña "máquina virtual": guarda comandos y los ejecuta en orden,
// tal como lo haría un intérprete real con una secuencia de instrucciones.
class VirtualMachine {
    List<Command> instructions = new ArrayList<>();

    void add(Command c) {
        instructions.add(c); // agrega una instrucción a la cola
    }

    void run() {
        for (Command c : instructions) {
            c.execute(); // ejecuta cada instrucción, en el orden en que se agregó
        }
    }
}

public class Main {
    public static void main(String[] args) {

        // Se crean los nodos número usando la fábrica
        Expression three = ExpressionFactory.createNumber("3");
        Expression four  = ExpressionFactory.createNumber("4");
        Expression two   = ExpressionFactory.createNumber("2");

        // Se construye 4 * 2, y luego 3 + (4 * 2)
        // Anidar así respeta la precedencia del operador
        Expression multiplication = ExpressionFactory.createOperation(four, '*', two);
        Expression sum = ExpressionFactory.createOperation(three, '+', multiplication);

        // Se crea la máquina virtual y se agrega la primera instrucción
        VirtualMachine vm = new VirtualMachine();
        vm.add(new EvaluateCommand("Expression 1", sum));

        // Segunda expresión independiente: 10 + 5
        Expression another = ExpressionFactory.createOperation(
            ExpressionFactory.createNumber("10"), '+', ExpressionFactory.createNumber("5"));
        vm.add(new EvaluateCommand("Expression 2", another));

        // Se ejecutan todas las instrucciones guardadas, en orden
        vm.run();
    }
}
}
