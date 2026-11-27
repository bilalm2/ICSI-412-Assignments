public class Init extends UserlandProcess {
    @Override
    public void main() throws InterruptedException {
        // Create HelloWorld with Interactive priority
        OS.CreateProcess(new HelloWorld(), Priority.INTERACTIVE);

        // Simulate Sleep call
        OS.sleep(10000000);  // Sleep for 1 second before creating another process
        // Create GoodbyeWorld with Background priority
        OS.CreateProcess(new GoodbyeWorld(), Priority.BACKGROUND);
    }
}
