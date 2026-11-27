public class IdleClass extends UserlandProcess {
    @Override
    protected void main() throws InterruptedException {
        while (true) {
            cooperate(); // Allow OS to switch processes
            try {
                Thread.sleep(50); // Sleep for 50ms to simulate idle time
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}