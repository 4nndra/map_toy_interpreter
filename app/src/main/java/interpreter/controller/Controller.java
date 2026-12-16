package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.repository.IRepository;

import java.util.Optional;

public class Controller {
    private final IRepository repository;

    public Controller(IRepository repository) {
        this.repository = repository;
    }

    // Pops and executes exactly one statement from the execution stack.
    public Optional<PrgState> oneStep(PrgState state) throws MyException {
        if (state == null) {
            throw new StatementException("Program execution stack is empty");
        }
        return state.oneStep();
    }

    // Logs the complete execution: the initial state and every state after one step.
    public void allStep() throws MyException {
        var programs = repository.getPrgList();
        if (programs.isEmpty()) {
            throw new StatementException("No program state available");
        }
        PrgState state = programs.get(0);

        repository.logPrgStateExec(state);

        System.out.println("Initial state:");
        System.out.println(state);

        while (!state.getExeStack().isEmpty()) {
            // Pops and executes exactly one statement from the execution stack.
            oneStep(state);

            // Log the just-executed state before removing unreachable heap entries.
            repository.logPrgStateExec(state);
            state.getHeap().setContent(GarbageCollector.safeGarbageCollector(
                    GarbageCollector.getAddrFromSymTable(
                            state.getSymTable().toMap().values()
                    ),
                    state.getHeap().getContent()
            ));
            // Log again so the effects of garbage collection are visible.
            repository.logPrgStateExec(state);

            System.out.println("\nState after step:");
            System.out.println(state);
        }
    }
}
