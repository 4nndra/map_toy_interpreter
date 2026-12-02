package interpreter.model.stmt;

import java.util.Optional;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IValue;

public class IfStmt implements IStmt {
    private final IExp condition;
    private final IStmt thenStmt;
    private final IStmt elseStmt;

    public IfStmt(IExp condition, IStmt thenStmt, IStmt elseStmt) {
        this.condition = condition;
        this.thenStmt = thenStmt;
        this.elseStmt = elseStmt;
    }

    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        IValue value = condition.eval(state.getSymTable(), state.getHeap());

        if (!(value instanceof BoolValue boolValue)) {
            throw new StatementException(
                    "If condition must be Boolean"
            );
        }

        if (boolValue.getValue()) {
            state.getExeStack().push(thenStmt);
        } else {
            state.getExeStack().push(elseStmt);
        }

        return Optional.empty();
    }

    @Override
    public String toString() {
        return "if (" + condition + ") then (" + thenStmt
                + ") else (" + elseStmt + ")";
    }
}
