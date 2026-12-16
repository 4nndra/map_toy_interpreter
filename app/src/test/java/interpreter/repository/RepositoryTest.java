package interpreter.repository;

import interpreter.model.PrgState;
import interpreter.model.stmt.NopStmt;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RepositoryTest {

    @TempDir
    Path tempDir;

    @Test
    void repositoryCopiesProgramStateLists() {
        PrgState first = PrgState.of(new NopStmt());
        PrgState second = PrgState.of(new NopStmt());
        Repository repository = new Repository(first, tempDir.resolve("log.txt").toString());

        List<PrgState> retrieved = repository.getPrgList();
        assertNotSame(retrieved, repository.getPrgList());
        retrieved.add(second);
        assertEquals(List.of(first), repository.getPrgList());

        List<PrgState> replacement = new ArrayList<>(List.of(second));
        repository.setPrgList(replacement);
        replacement.clear();
        assertEquals(List.of(second), repository.getPrgList());
    }

    @Test
    void logsTheGivenProgramState() throws Exception {
        PrgState state = PrgState.of(new NopStmt());
        Path logPath = tempDir.resolve("log.txt");
        Repository repository = new Repository(state, logPath.toString());

        repository.logPrgStateExec(state);

        assertTrue(Files.readString(logPath).startsWith("Id: " + state.getId() + "\n"));
    }
}
