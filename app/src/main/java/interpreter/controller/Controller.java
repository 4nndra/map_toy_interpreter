package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.adt.IHeap;
import interpreter.repository.IRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

public class Controller {
    private final IRepository repository;
    private ExecutorService executor;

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

    List<PrgState> removeCompletedPrg(List<PrgState> programs) {
        return programs.stream()
                .filter(PrgState::isNotCompleted)
                .collect(Collectors.toList());
    }

    void oneStepForAllPrg(List<PrgState> programs)
            throws MyException, InterruptedException {
        for (PrgState program : programs) {
            repository.logPrgStateExec(program);
        }

        List<Callable<Optional<PrgState>>> tasks = programs.stream()
                .<Callable<Optional<PrgState>>>map(program -> program::oneStep)
                .toList();
        List<PrgState> children = new ArrayList<>();
        for (Future<Optional<PrgState>> future : executor.invokeAll(tasks)) {
            try {
                future.get().ifPresent(children::add);
            } catch (ExecutionException e) {
                Throwable cause = e.getCause();
                if (cause instanceof MyException myException) {
                    throw myException;
                }
                throw new MyException("unexpected error: " + cause);
            }
        }
        programs.addAll(children);

        for (PrgState program : programs) {
            repository.logPrgStateExec(program);
        }
        repository.setPrgList(programs);
    }

    private void collectGarbage(List<PrgState> programs) {
        var roots = GarbageCollector.getAddrFromSymTable(programs.stream()
                .flatMap(program -> program.getSymTable().toMap().values().stream())
                .toList());
        IHeap heap = programs.getFirst().getHeap();
        heap.setContent(GarbageCollector.safeGarbageCollector(roots, heap.getContent()));
    }

    public void allStep() throws MyException, InterruptedException {
        executor = Executors.newFixedThreadPool(2);
        try {
            List<PrgState> programs = removeCompletedPrg(repository.getPrgList());
            if (programs.isEmpty()) {
                throw new StatementException("No program state available");
            }

            System.out.println("Initial states:");
            programs.forEach(System.out::println);
            while (!programs.isEmpty()) {
                collectGarbage(programs);
                oneStepForAllPrg(programs);
                programs = removeCompletedPrg(repository.getPrgList());
                System.out.println("\nStates after round:");
                programs.forEach(System.out::println);
            }
        } finally {
            executor.shutdownNow();
            executor = null;
        }
    }
}
