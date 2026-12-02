
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

// ClientTask implements Runnable
class ClientTask implements Runnable {

    private final int clientId;

    private final AtomicInteger completedClients;
    private final Set<Integer> activeClients;

    public ClientTask(
            int clientId,
            AtomicInteger completedClients,
            Set<Integer> activeClients) {

        this.clientId = clientId;
        this.completedClients = completedClients;
        this.activeClients = activeClients;
    }

    @Override
    public void run() {

        String worker = Thread.currentThread().getName();

        // Register active client
        activeClients.add(clientId);

        System.out.println(
            worker + " | Client " + clientId + " | STARTED"
        );

        try {

            // Simulate client processing
            Thread.sleep(1000);

            System.out.println(
                worker + " | Client " + clientId + " | PROCESSING"
            );

            Thread.sleep(1000);

            // Increase completed count safely
            int completed = completedClients.incrementAndGet();

            System.out.println(
                worker + " | Client " + clientId
                + " | COMPLETED | Total: " + completed
            );

        } catch (InterruptedException e) {

            System.out.println(
                worker + " | Client " + clientId + " | INTERRUPTED"
            );

            Thread.currentThread().interrupt();

        } finally {

            // Remove client from active collection
            activeClients.remove(clientId);

        }
    }
}

// Main Class
public class MultiClientTaskSimulator {

    public static void main(String[] args) {

        System.out.println("======================================");
        System.out.println("     MULTI-CLIENT TASK SIMULATOR");
        System.out.println("======================================");

        int totalClients = 20;
        int threadCount = 4;

        // Thread-safe completed counter
        AtomicInteger completedClients = new AtomicInteger(0);

        // Thread-safe active client collection
        Set<Integer> activeClients =
            ConcurrentHashMap.newKeySet();

        // Fixed Thread Pool
        ExecutorService executor =
            Executors.newFixedThreadPool(threadCount);

        // Submit 20 client tasks
        for (int i = 1; i <= totalClients; i++) {

            ClientTask task = new ClientTask(
                i,
                completedClients,
                activeClients
            );

            executor.submit(task);
        }

        // Orderly shutdown
        executor.shutdown();

        try {

            // Wait for all tasks to finish
            if (!executor.awaitTermination(60, TimeUnit.SECONDS)) {

                System.out.println(
                    "Timeout! Forcing shutdown..."
                );

                executor.shutdownNow();

                if (!executor.awaitTermination(
                        10, TimeUnit.SECONDS)) {

                    System.out.println(
                        "Some tasks did not terminate."
                    );
                }
            }

        } catch (InterruptedException e) {

            System.out.println(
                "Main thread interrupted!"
            );

            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }

        // Final Results
        System.out.println("\n======================================");
        System.out.println("          FINAL RESULTS");
        System.out.println("======================================");

        System.out.println(
            "Total Clients: " + totalClients
        );

        System.out.println(
            "Completed Clients: " + completedClients.get()
        );

        System.out.println(
            "Active Clients: " + activeClients
        );

        System.out.println(
            "Executor Terminated: " + executor.isTerminated()
        );

        System.out.println("Simulation Finished!");
    }
}
