package boulderdash.utils;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ObservableTest {

    /** Exposes the protected notify method (accessible from the same package). */
    private static final class TestObservable extends Observable<String> {
        void fire(String notification) {
            notifyObservers(notification);
        }
    }

    @Test
    void notifiesAllRegisteredObserversInOrder() {
        TestObservable observable = new TestObservable();
        List<String> received = new ArrayList<>();
        observable.addObserver(n -> received.add("first:" + n));
        observable.addObserver(n -> received.add("second:" + n));

        observable.fire("hello");

        assertEquals(List.of("first:hello", "second:hello"), received);
    }

    @Test
    void removedObserverIsNoLongerNotified() {
        TestObservable observable = new TestObservable();
        List<String> received = new ArrayList<>();
        Observer<String> observer = received::add;
        observable.addObserver(observer);
        observable.removeObserver(observer);

        observable.fire("ignored");

        assertTrue(received.isEmpty());
    }

    @Test
    void observerMayUnregisterItselfDuringNotification() {
        TestObservable observable = new TestObservable();
        List<String> received = new ArrayList<>();
        Observer<String> selfRemoving = new Observer<>() {
            @Override
            public void update(String notification) {
                received.add(notification);
                observable.removeObserver(this);
            }
        };
        observable.addObserver(selfRemoving);

        observable.fire("a");
        observable.fire("b");

        assertEquals(List.of("a"), received);
    }
}
