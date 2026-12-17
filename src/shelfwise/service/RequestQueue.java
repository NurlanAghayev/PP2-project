package shelfwise.service;

import shelfwise.model.LibraryRequest;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Objects;
import java.util.Queue;

public class RequestQueue {
    private final Queue<LibraryRequest> queue = new ArrayDeque<>();

    public synchronized void add(LibraryRequest request) {
        Objects.requireNonNull(request, "Request must not be null");
        queue.offer(request);
    }

    public synchronized LibraryRequest poll() {
        return queue.poll();
    }

    public synchronized LibraryRequest peek() {
        return queue.peek();
    }

    public synchronized boolean isEmpty() {
        return queue.isEmpty();
    }

    public synchronized int size() {
        return queue.size();
    }

    public synchronized List<LibraryRequest> getPendingRequests() {
        return List.copyOf(queue);
    }

    public synchronized void clear() {
        queue.clear();
    }

    public synchronized void replaceAll(List<LibraryRequest> requests) {
        Objects.requireNonNull(requests, "Requests list must not be null");
        queue.clear();
        for (LibraryRequest request : requests) {
            if (request != null) {
                queue.offer(request);
            }
        }
    }
}
