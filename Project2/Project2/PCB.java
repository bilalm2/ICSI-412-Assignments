import java.io.IOException;

public class PCB {

    static int nextpid = 1;

    int pid;
    UserlandProcess process;

    Priority priority;

    int[] ids = new int[10];

    public PCB(UserlandProcess up, Priority priority) {
        this.process = up;
        this.priority = priority;
        this.pid = nextpid++;
        for (int i = 0; i < 10; i++) {
            ids[i] = -1;
        }
        new Thread(up).start();
    }

    public void stop() throws InterruptedException {
        process.stop();
        if (!process.isStopped()) {
            Thread.sleep(10);
        }
    }

    public boolean isDone() {
        return process.isDone();
    }

    public void start() {
        process.start();
    }

    public Priority getPriority() {
        return this.priority;
    }

    public int[] getIds() {
        return ids;
    }
    public void closeAllDevices(VirtualFileSystem vfs) throws IOException {
        for (int i = 0; i < ids.length; i++) {
            if (ids[i] != -1) {
                vfs.close(ids[i]);
                ids[i] = -1; // Mark as closed
            }
        }
    }
}
