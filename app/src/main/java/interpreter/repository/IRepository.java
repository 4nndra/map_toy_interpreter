package interpreter.repository;

import interpreter.exceptions.RepositoryException;
import interpreter.model.PrgState;

import java.util.List;

// Repository abstraction for accessing states and writing execution logs.
public interface IRepository {
    List<PrgState> getPrgList();

    void setPrgList(List<PrgState> states);

    void logPrgStateExec(PrgState state) throws RepositoryException;
}