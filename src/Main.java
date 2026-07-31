import java.util.*;


interface Expression {
    int interpret();
    void accept(Visitor v);
}


class NumberExpr implements Expression {
    int value;
    NumberExpr(int value) { this.value = value; }
    public int interpret() { return value; }
    public void accept(Visitor v) { v.visit(this); }
}


interface OperationStrategy {
    int apply(int left, int right);
}
class AddStrategy implements OperationStrategy {
    public int apply(int left, int right) { return left + right; }
}
class MultiplyStrategy implements OperationStrategy {
    public int apply(int left, int right) { return left * right; }
}


class BinaryExpr implements Expression {
    Expression left, right;
    OperationStrategy strategy;
    char symbol;
    BinaryExpr(Expression left, char symbol, Expression right, OperationStrategy strategy) {
        this.left = left; this.right = right; this.symbol = symbol; this.strategy = strategy;
    }
    public int interpret() { return strategy.apply(left.interpret(), right.interpret()); }
    public void accept(Visitor v) { v.visit(this); }
}


interface Visitor {
    void visit(NumberExpr n);
    void visit(BinaryExpr b);
}
class PrintVisitor implements Visitor {
    public void visit(NumberExpr n) { System.out.print(n.value); }
    public void visit(BinaryExpr b) {
        System.out.print("(");
        b.left.accept(this);
        System.out.print(" " + b.symbol + " ");
        b.right.accept(this);
        System.out.print(")");
    }
}


class ExpressionFactory {
    static Expression createNumber(String token) {
        return new NumberExpr(Integer.parseInt(token));
    }
    static Expression createOperation(Expression left, char op, Expression right) {
        OperationStrategy strategy = switch (op) {
            case '+' -> new AddStrategy();
            case '*' -> new MultiplyStrategy();
            default -> throw new RuntimeException("Unsupported operator: " + op);
        };
        return new BinaryExpr(left, op, right, strategy);
    }
}


interface Command {
    void execute();
}
class EvaluateCommand implements Command {
    String label;
    Expression expression;
    EvaluateCommand(String label, Expression expression) {
        this.label = label; this.expression = expression;
    }
    public void execute() {
        PrintVisitor printer = new PrintVisitor();
        System.out.print(label + ": ");
        expression.accept(printer);
        System.out.println(" = " + expression.interpret());
    }
}

class VirtualMachine {
    List<Command> instructions = new ArrayList<>();
    void add(Command c) { instructions.add(c); }
    void run() {
        for (Command c : instructions) c.execute();
    }
}

public class Main {
    public static void main(String[] args) {

        Expression three = ExpressionFactory.createNumber("3");
        Expression four  = ExpressionFactory.createNumber("4");
        Expression two   = ExpressionFactory.createNumber("2");

        Expression multiplication = ExpressionFactory.createOperation(four, '*', two);
        Expression sum = ExpressionFactory.createOperation(three, '+', multiplication);

        VirtualMachine vm = new VirtualMachine();
        vm.add(new EvaluateCommand("Expression 1", sum));

        Expression another = ExpressionFactory.createOperation(
                ExpressionFactory.createNumber("10"), '+', ExpressionFactory.createNumber("5"));
        vm.add(new EvaluateCommand("Expression 2", another));

        vm.run();
    }
}