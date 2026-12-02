package interpreter.model.stmt;

import java.util.Optional;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.value.IValue;
import interpreter.model.value.RefValue;

// Writes a type-compatible value into a referenced heap location.
public class WriteHeapStmt implements IStmt {
    private final String varName;
    private final IExp exp;

    // Creates a heap-write statement for a reference variable and value expression.
    public WriteHeapStmt(String varName, IExp exp) {
        this.varName = varName;
        this.exp = exp;
    }

    // Checks the reference, address and value type before updating the heap.
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        // The target variable must exist before its value can be used.
        if (!state.getSymTable().isDefined(varName)) {
            throw new StatementException("wH: " + varName + " is not declared");
        }

        IValue currentValue = state.getSymTable().lookup(varName);
        // Only a reference value provides a heap address and expected location type.
        if (!(currentValue instanceof RefValue reference)) {
            throw new StatementException("wH: " + varName + " is not a reference");
        }

        // Reject null or stale references that do not identify an allocated location.
        if (!state.getHeap().isDefined(reference.getAddress())) {
            throw new StatementException(
                    "wH: address " + reference.getAddress() + " is not in the heap"
            );
        }

        IValue value = exp.eval(state.getSymTable(), state.getHeap());
        // A heap location may only be updated with a value of its declared location type.
        if (!value.getType().equals(reference.getLocationType())) {
            throw new StatementException(
                    "wH: " + exp + " has type " + value.getType()
                            + ", expected " + reference.getLocationType()
            );
        }

        state.getHeap().update(reference.getAddress(), value);
        return Optional.empty();
    }

    @Override
    public String toString() {
        return "wH(" + varName + ", " + exp + ")";
    }
}
