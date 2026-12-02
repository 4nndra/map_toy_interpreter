package interpreter.model.stmt;

import java.util.Optional;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.value.IValue;

public class PrintStmt implements IStmt {
    private final interpreter.model.exp.IExp expression;

    public PrintStmt(interpreter.model.exp.IExp expression) {
        this.expression = expression;
    }

    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        IValue value = expression.eval(state.getSymTable(), state.getHeap());
        state.getOut().add(value);
        return Optional.empty();
    }

    @Override
    public String toString() {
        return "print(" + expression + ")";
    }
}
