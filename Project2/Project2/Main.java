import java.io.IOException;

public class Main {
    public static void main(String[] args) throws InterruptedException, IOException {
        // Create init process with interactive priority
        Init initProcess = new Init();
        OS.Startup(initProcess);

        Scheduler scheduler = new Scheduler();

        // Open test devices
        System.out.println("Opening test devices...");
        int randomDeviceId = OS.open("random 7");
        System.out.println("Random device id: " + randomDeviceId);
        int fileDeviceId = OS.open("file device1");

        // Write to the devices
        System.out.println("Writing to random device...");
        byte[] dataToWrite = "Hello from random device!".getBytes();
        OS.write(randomDeviceId, dataToWrite);

        System.out.println("Writing to file device...");
        byte[] fileData = "Hello from file device!".getBytes();
        OS.write(fileDeviceId, fileData);

        // Read from the devices
        System.out.println("Reading from random device...");
        byte[] randomReadData = OS.read(randomDeviceId, dataToWrite.length);
        System.out.println("Data read from random device: " + new String(randomReadData));

        System.out.println("Reading from file device...");
        byte[] fileReadData = OS.read(fileDeviceId, fileData.length);
        System.out.println("Data read from file device: " + new String(fileReadData));

        // Seek within the devices
        System.out.println("Seeking in file device...");
        OS.seek(fileDeviceId, 0); // Seek to the beginning
        System.out.println("Seek completed.");

        // Close the devices
        System.out.println("Closing devices...");
        OS.close(randomDeviceId);
        OS.close(fileDeviceId);

        scheduler.checkForProcessCompletion();

        while (true) {
            scheduler.SwitchProcess();
            Thread.sleep(20000); // Adjust timing for testing
        }
    }
}
