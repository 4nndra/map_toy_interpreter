package interpreter.repository;

import interpreter.exceptions.RepositoryException;
import interpreter.model.PrgState;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

// Stores program states and persists each execution step to a log file.
public class Repository implements IRepository {
    private List<PrgState> programs;
    private final String logFilePath;

    public Repository(PrgState program, String logFilePath) {
        this.programs = new ArrayList<>();
        this.programs.add(program);
        this.logFilePath = logFilePath;
    }

    @Override
    public List<PrgState> getPrgList() {
        return new ArrayList<>(programs);
    }

    @Override
    public void setPrgList(List<PrgState> states) {
        this.programs = new ArrayList<>(states);
    }

    @Override
    public void logPrgStateExec(PrgState state) throws RepositoryException {
        try (BufferedWriter writer =
                     new BufferedWriter(new FileWriter(logFilePath, true))) {

            writer.write(state.toLogString());
            writer.write("\n");

        } catch (IOException e) {
            throw new RepositoryException(
                    "Could not write to log file: " + e.getMessage()
            );
        }
    }
}
