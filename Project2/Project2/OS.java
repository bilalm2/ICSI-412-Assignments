import java.util.ArrayList;

public class OS {
    private static Kernel kernel;

    public enum CallType {CreateProcess, SwitchProcess, Sleep, Exit, Open, Close, Read, Seek, Write}

    public static CallType currentCall;
    public static ArrayList<Object> parameters = new ArrayList<>();
    public static Object retVal;

    public static Scheduler scheduler;


    public static void CreateProcess(UserlandProcess up) throws InterruptedException {
        CreateProcess(up, Priority.INTERACTIVE);
    }

    //Create process in the kernel and return pid
    public static int CreateProcess(UserlandProcess up, Priority priority) throws InterruptedException {
        parameters.clear();
        parameters.add(up);
        parameters.add(priority);
        currentCall = CallType.CreateProcess;
        switchToKernel();
        while (retVal == null) {
            try {
                Thread.sleep(10);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        return (int) retVal;
    }

    //Start the process
    public static void Startup(UserlandProcess init) throws InterruptedException {
        kernel = new Kernel();
        CreateProcess(init);
        CreateProcess(new IdleClass());
    }

    //Switch to Kernel
    public static void switchToKernel() throws InterruptedException {
        kernel.start();
        if (scheduler != null && scheduler.currentlyRunning != null) {
            scheduler.currentlyRunning.stop();
        }
    }

    static void sleep(int milliseconds) throws InterruptedException {
        parameters.clear();
        parameters.add(milliseconds);
        currentCall = CallType.Sleep;
        switchToKernel();
    }
    // Exit method
    public static void exit() throws InterruptedException {
        currentCall = CallType.Exit;
        switchToKernel();
    }

    public static int open(String s) throws InterruptedException {
        parameters.clear();
        parameters.add(s);
        currentCall = CallType.Open;
        switchToKernel();
        while (retVal == null) {
            Thread.sleep(10);
        }
        return (int) retVal;
    }

    public static void close(int id) throws InterruptedException {
        parameters.clear();
        parameters.add(id);
        currentCall = CallType.Close;
        switchToKernel();
    }

    public static byte[] read(int id, int size) throws InterruptedException {
        parameters.clear();
        parameters.add(id);
        parameters.add(size);
        currentCall = CallType.Read;
        switchToKernel();
        while (retVal == null) {
            Thread.sleep(10);
        }
        return (byte[]) retVal;
    }

    public static void seek(int id, int position) throws InterruptedException {
        parameters.clear();
        parameters.add(id);
        parameters.add(position);
        currentCall = CallType.Seek;
        switchToKernel();
    }

    public static void write(int id, byte[] data) throws InterruptedException {
        parameters.clear();
        parameters.add(id);
        parameters.add(data);
        currentCall = CallType.Write;
        switchToKernel();
        while (retVal == null) {
            Thread.sleep(10);
        }
    }
}
