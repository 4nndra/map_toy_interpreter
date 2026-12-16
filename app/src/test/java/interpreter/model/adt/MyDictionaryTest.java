package interpreter.model.adt;

import interpreter.exceptions.ADTException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MyDictionaryTest {

    @Test
    void testPutAndLookup() throws ADTException {
        MyDictionary<String, Integer> dictionary = new MyDictionary<>();

        dictionary.put("x", 10);

        assertTrue(dictionary.isDefined("x"));
        assertEquals(10, dictionary.lookup("x"));
    }

    @Test
    void testUpdate() throws ADTException {
        MyDictionary<String, Integer> dictionary = new MyDictionary<>();

        dictionary.put("x", 10);
        dictionary.update("x", 20);

        assertEquals(20, dictionary.lookup("x"));
    }

    @Test
    void testLookupMissingKey() {
        MyDictionary<String, Integer> dictionary = new MyDictionary<>();

        assertThrows(ADTException.class, () -> dictionary.lookup("missing"));
    }

    @Test
    void testUpdateMissingKey() {
        MyDictionary<String, Integer> dictionary = new MyDictionary<>();

        assertThrows(ADTException.class, () -> dictionary.update("missing", 10));
    }

    @Test
    void copyHasIndependentEntries() throws ADTException {
        MyDictionary<String, Integer> original = new MyDictionary<>();
        original.put("x", 10);

        IDictionary<String, Integer> copy = original.copy();
        copy.update("x", 20);
        copy.put("y", 30);

        assertEquals(10, original.lookup("x"));
        assertFalse(original.isDefined("y"));
    }
}
