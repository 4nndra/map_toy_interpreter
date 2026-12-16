package interpreter.model.stmt;

import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

class ForkStmtTest {

    @Test
    void forkCreatesIndependentSymbolTableAndSharesProgramStructures() throws Exception {
        IStmt childProgram = new CompStmt(
                new AssignStmt("v", new ValueExp(new IntValue(32))),
                new PrintStmt(new ValueExp(new IntValue(99)))
        );
        PrgState parent = PrgState.of(new ForkStmt(childProgram));
        parent.getSymTable().put("v", new IntValue(10));

        PrgState child = parent.oneStep().orElseThrow();

        assertNotEquals(parent.getId(), child.getId());
        assertNotSame(parent.getExeStack(), child.getExeStack());
        assertNotSame(parent.getSymTable(), child.getSymTable());
        assertSame(parent.getOut(), child.getOut());
        assertSame(parent.getFileTable(), child.getFileTable());
        assertSame(parent.getHeap(), child.getHeap());

        assertEquals(10, ((IntValue) parent.getSymTable().lookup("v")).getValue());
        assertEquals(10, ((IntValue) child.getSymTable().lookup("v")).getValue());

        child.oneStep();
        child.oneStep();
        child.oneStep();

        assertEquals(10, ((IntValue) parent.getSymTable().lookup("v")).getValue());
        assertEquals(32, ((IntValue) child.getSymTable().lookup("v")).getValue());
        assertEquals(java.util.List.of(new IntValue(99)), parent.getOut().toList());
    }

    @Test
    void forkRendersItsBody() {
        ForkStmt fork = new ForkStmt(new NopStmt());

        assertEquals("fork(nop)", fork.toString());
    }
}
