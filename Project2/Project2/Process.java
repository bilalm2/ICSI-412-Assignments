import java.io.IOException;
import java.util.concurrent.Semaphore;
import java.lang.Thread;

public abstract class Process implements Runnable {
    private Thread thread;
    private static Semaphore semaphore = new Semaphore(0);
    private boolean quantumExpired = false;

    public Process() {
        thread = new Thread(this);
        thread.start();
    }

    //Stop thread
    void requestStop() {
        quantumExpired = true;
    }

    //Abstract main implementation
    abstract void main() throws InterruptedException, IOException;

    //Is thread stopped or not
    boolean isStopped() {
        return semaphore.availablePermits() == 0;
    }

    //Is thread alive
    boolean isDone() {
        return !thread.isAlive();
    }

    //Start thread
    void start() {
        semaphore.release();
    }

    //Stop thread
    static void stop() {
        try {
            semaphore.acquire();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    //Run thread
    public void run() {
        try {
            semaphore.acquire();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        try {
            main();
        } catch (InterruptedException | IOException e) {
            throw new RuntimeException(e);
        }
    }

    //Cooperate with OS, switch to Kernel
    public void cooperate() throws InterruptedException {
        if (quantumExpired) {
            quantumExpired = false;
            OS.switchToKernel();
        }
    }

}
