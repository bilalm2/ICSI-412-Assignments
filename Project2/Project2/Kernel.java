import java.io.IOException;
import java.util.Arrays;

public class Kernel extends Process implements Device {

    //Create scheduler instance
    private Scheduler scheduler = new Scheduler();
    private VirtualFileSystem vfs = new VirtualFileSystem();

    //Run process
    public void run() {
        try {
            main();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    //Main program
    public void main() throws IOException {
        while (true) {
            if (OS.currentCall == null) {
                this.stop();
                continue;
            }
            switch (OS.currentCall) {
                case CreateProcess:
                    UserlandProcess x = (UserlandProcess) OS.parameters.get(0);
                    Priority priority = (Priority) OS.parameters.get(1);
                    PCB pcb = new PCB(x, priority);
                    OS.retVal = scheduler.CreateProcess(pcb);
                    break;
                case SwitchProcess:
                    scheduler.SwitchProcess();
                    break;
                case Sleep:
                    int milliseconds = (int) OS.parameters.get(0);
                    scheduler.sleep(milliseconds);
                case Exit:
                    scheduler.currentlyRunning = null;
                    scheduler.SwitchProcess();
                    break;
                case Open:
                    String fileName = (String) OS.parameters.get(0);
                    OS.retVal = open(fileName);
                    break;
                case Close:
                    int closeId = (int) OS.parameters.get(0);
                    close(closeId);
                    OS.retVal = null;
                    break;
                case Read:
                    int readId = (int) OS.parameters.get(0);
                    int size = (int) OS.parameters.get(1);
                    OS.retVal = read(readId, size);
                    break;
                case Write:
                    int writeId = (int) OS.parameters.get(0);
                    byte[] data = (byte[]) OS.parameters.get(1);
                    OS.retVal = write(writeId, data);
                    break;
                case Seek:
                    int seekId = (int) OS.parameters.get(0);
                    int position = (int) OS.parameters.get(1);
                    seek(seekId, position);
                    OS.retVal = null;
                    break;
            }
            scheduler.currentlyRunning.start();
            this.stop();
        }
    }

    public int open(String s) throws IOException {
        PCB pcb = scheduler.getCurrentlyRunning();
        int[] deviceIds = pcb.getIds();

        // Find an empty slot in the PCB array
        int index = -1;
        for (int i = 0; i < deviceIds.length; i++) {
            if (deviceIds[i] == -1) {
                index = i;
                break;
            }
        }

        // If no empty slot found, return -1 (failure)
        if (index == -1) {
            return -1;
        }

        // Call VFS open
        int vfsId = vfs.open(s);
        if (vfsId == -1) {
            return -1; // Failed to open in VFS
        }

        // Store VFS ID in the PCB array and return the array index
        deviceIds[index] = vfsId;
        return index;
    }

    @Override
    public byte[] read(int id, int size) {
        PCB pcb = scheduler.getCurrentlyRunning();
        int[] deviceIds = pcb.getIds();

        return vfs.read(deviceIds[id], size);
    }

    @Override
    public int write(int id, byte[] data) {
        System.out.println("Kernel write starting now");
        PCB pcb = scheduler.getCurrentlyRunning();
        int[] deviceIds = pcb.getIds();

        System.out.print("Device ids 1: " + deviceIds[0] + " ids 2: " + deviceIds[1] + " ids 3: " + deviceIds[3] + "\n");
        // Convert to VFS ID and write
        return vfs.write(deviceIds[id], data);
    }

    @Override
    public void seek(int id, int position) {
        PCB pcb = scheduler.getCurrentlyRunning();
        int[] deviceIds = pcb.getIds();

        // Convert to VFS ID and seek
        vfs.seek(deviceIds[id], position);
    }

    @Override
    public void close(int id) throws IOException {
        PCB pcb = scheduler.getCurrentlyRunning();
        int[] deviceIds = pcb.getIds();

        // Convert to VFS ID and close
        vfs.close(deviceIds[id]);
        deviceIds[id] = -1; // Mark as closed in the PCB array
    }
}