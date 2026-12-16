package interpreter.controller;

import interpreter.model.PrgState;
import interpreter.model.exp.ReadHeapExp;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.stmt.CompStmt;
import interpreter.model.stmt.ForkStmt;
import interpreter.model.stmt.NewStmt;
import interpreter.model.stmt.NopStmt;
import interpreter.model.stmt.PrintStmt;
import interpreter.model.stmt.VarDeclStmt;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IntValue;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SchedulerTest {
    @TempDir
    Path tempDir;

    @Test
    void removeCompletedPrgKeepsOnlyStatesWithWorkRemaining() throws Exception {
        PrgState active = PrgState.of(new NopStmt());
        PrgState completed = PrgState.of(new NopStmt());
        completed.getExeStack().pop();

        assertEquals(List.of(active), new Controller(new Repository(
                active, tempDir.resolve("states.log").toString()
        )).removeCompletedPrg(List.of(active, completed)));
    }

    @Test
    void example11RunsBothThreadsAndLogsTheirIds() throws Exception {
        PrgState main = Examples.example11();
        Path logPath = tempDir.resolve("example11.log");
        Controller controller = new Controller(new Repository(main, logPath.toString()));

        controller.allStep();

        assertEquals(
                List.of(new IntValue(10), new IntValue(30), new IntValue(32), new IntValue(30)),
                main.getOut().toList()
        );
        assertEquals(new IntValue(30), main.getHeap().get(1));
        String log = Files.readString(logPath);
        assertTrue(log.contains("Id: " + main.getId() + "\n"));
        assertTrue(log.split("Id: ").length - 1 >= 2);
    }

    @Test
    void garbageCollectionKeepsAHeapReferenceOwnedOnlyByChildThread() throws Exception {
        PrgState main = PrgState.of(new ForkStmt(new CompStmt(
                new VarDeclStmt("childRef", new RefType(new IntType())),
                new CompStmt(
                        new NewStmt("childRef", new ValueExp(new IntValue(42))),
                        new PrintStmt(new ReadHeapExp(new VarExp("childRef")))
                )
        )));
        Controller controller = new Controller(new Repository(
                main, tempDir.resolve("child-root.log").toString()
        ));

        controller.allStep();

        assertEquals(List.of(new IntValue(42)), main.getOut().toList());
        assertEquals(new IntValue(42), main.getHeap().get(1));
    }
}
