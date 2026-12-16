package interpreter.model.adt;

import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SharedAdtsConcurrencyTest {
    private static final int TASK_COUNT = 10_000;

    @Test
    void concurrentHeapAllocationsGetDistinctAddresses() throws Exception {
        MyHeap heap = new MyHeap();
        var tasks = IntStream.range(0, TASK_COUNT)
                .<Callable<Integer>>mapToObj(i -> () -> heap.allocate(new IntValue(i)))
                .toList();

        try (var executor = Executors.newFixedThreadPool(8)) {
            var results = executor.invokeAll(tasks);
            var addresses = new ArrayList<Integer>(TASK_COUNT);
            for (var result : results) {
                addresses.add(result.get());
            }

            assertEquals(TASK_COUNT, new HashSet<>(addresses).size());
            assertEquals(TASK_COUNT, heap.getContent().size());
        }
    }

    @Test
    void concurrentOutputAndDictionaryWritesAreNotLost() throws Exception {
        MyList<Integer> output = new MyList<>();
        MyDictionary<Integer, Integer> dictionary = new MyDictionary<>();
        var tasks = IntStream.range(0, TASK_COUNT)
                .<Callable<Void>>mapToObj(i -> () -> {
                    output.add(i);
                    dictionary.put(i, i);
                    return null;
                })
                .toList();

        try (var executor = Executors.newFixedThreadPool(8)) {
            for (var result : executor.invokeAll(tasks)) {
                result.get();
            }
        }

        assertEquals(TASK_COUNT, output.size());
        assertEquals(TASK_COUNT, dictionary.toMap().size());
    }
}
