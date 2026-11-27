import java.io.IOException;
import java.time.Clock;
import java.time.Instant;
import java.util.LinkedList;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;

public class Scheduler {
    private LinkedList<UserlandProcess> processes = new LinkedList<>();
    private LinkedList<PCB> realTimeProcesses = new LinkedList<>();
    private LinkedList<PCB> backgroundProcesses = new LinkedList<>();
    private LinkedList<PCB> interactiveProcesses = new LinkedList<>();

    private LinkedList<UserlandProcess> sleepingProcesses = new LinkedList<>();

    private LinkedList<Instant> wakeUpTimes = new LinkedList<>();
    private Timer timer;

    private Random random;
    static UserlandProcess currentlyRunning;

    PCB currentPCB = new PCB(currentlyRunning, Priority.INTERACTIVE);

    Clock clock = Clock.systemUTC();

    private Kernel kernel;

    //Create timer instance with interrupt every 250ms
    public Scheduler() {
        timer = new Timer();
        random = new Random();
        timer.schedule(new TimerTask() {
            public void run() {
                if (currentlyRunning != null) {
                    currentlyRunning.requestStop();
                }
            }
        }, 250, 250);
    }

    //Create process based off what's currently running
    public int CreateProcess(PCB up) {
        addProcessToQueue(up);
        if (currentlyRunning == null) {
            SwitchProcess();
        }
        return up.pid;
    }

    // Switch process logic with demotion and random selection of next process
    public void SwitchProcess() {
        // Remove the current process if it's done
        if (currentlyRunning != null && currentPCB.isDone()) {
            removeProcessFromQueue(currentPCB);
        }

        // If the currently running process still exists, demote it and add it back to the correct queue
        if (currentlyRunning != null && !currentPCB.isDone()) {
            demoteProcess(currentPCB);
            addProcessToQueue(currentPCB);
        }

        // Wake up any sleeping processes if their time is up
        wakeUpSleepingProcesses();

        // Select the next process
        PCB nextPCB = getNextProcess();
        if (nextPCB != null) {
            currentPCB = nextPCB;
            currentlyRunning = currentPCB.process;
        } else {
            currentlyRunning = null; // No process available to run
        }
    }

    public void sleep(int milliseconds) {
        Instant wakeUpTime = clock.instant().plusMillis(milliseconds);
        sleepingProcesses.add(currentlyRunning);
        wakeUpTimes.add(wakeUpTime);
        currentlyRunning = null;
        SwitchProcess();
    }

    private void wakeUpSleepingProcesses() {
        Instant now = clock.instant();
        LinkedList<UserlandProcess> readyToWake = new LinkedList<>();

        for (int i = 0; i < sleepingProcesses.size(); i++) {
            if (now.isAfter(wakeUpTimes.get(i)) || now.equals(wakeUpTimes.get(i))) {
                readyToWake.add(sleepingProcesses.get(i));
            }
        }
        // Remove woken-up processes from the sleep lists
        for (UserlandProcess process : readyToWake) {
            int index = sleepingProcesses.indexOf(process);
            sleepingProcesses.remove(index);
            wakeUpTimes.remove(index);
            processes.addLast(process);  // Move back to the ready queue
        }
    }

    public void addProcessToQueue(PCB process) {
        switch (process.priority) {
            case INTERACTIVE:
                interactiveProcesses.add(process);
                break;
            case BACKGROUND:
                backgroundProcesses.add(process);
                break;
            case REAL_TIME:
                realTimeProcesses.add(process);
                break;
        }
    }

    // Select the next process randomly from available queues based on priority
    private PCB getNextProcess() {
        // Array of priority queues
        LinkedList<PCB>[] queues = new LinkedList[]{
                realTimeProcesses,
                interactiveProcesses,
                backgroundProcesses
        };

        // Randomly select a queue index to start from
        int startQueueIndex = random.nextInt(queues.length);

        // Attempt to find a process in the queues, starting from the random index
        for (int i = 0; i < queues.length; i++) {
            // Calculate the current index in a circular manner
            int currentQueueIndex = (startQueueIndex + i) % queues.length;
            LinkedList<PCB> selectedQueue = queues[currentQueueIndex];

            // If the selected queue has processes, return one
            if (!selectedQueue.isEmpty()) {
                return selectedQueue.poll(); // Get and remove the process from the queue
            }
        }

        // If all queues are empty, return null
        return null;
    }

    // Helper method to demote a process
    private void demoteProcess(PCB pcb) {
        switch (pcb.priority) {
            case REAL_TIME:
                pcb.priority = Priority.INTERACTIVE;
                System.out.println(pcb.process + " demoted from Real time to Interactive");
                break;
            case INTERACTIVE:
                pcb.priority = Priority.BACKGROUND;
                System.out.println(pcb.process + " demoted from Interactive to Background");
                break;
            case BACKGROUND:
                break;  // No further demotion for background processes
        }
    }

    // Helper method to remove the current process from the correct queue
    private void removeProcessFromQueue(PCB pcb) {
        if (pcb != null) {
            switch (pcb.priority) {
                case REAL_TIME:
                    realTimeProcesses.remove(pcb);
                    break;
                case INTERACTIVE:
                    interactiveProcesses.remove(pcb);
                    break;
                case BACKGROUND:
                    backgroundProcesses.remove(pcb);
                    break;
            }
        }
    }

    PCB getCurrentlyRunning() {
        return currentPCB;
    }

    public void checkForProcessCompletion() throws IOException {
        if (currentPCB.isDone()) {
            for (int id : currentPCB.ids) {
                if (id != -1) {
                    System.out.println("Closing all devices");
                    kernel.close(id); // Close all open devices
                }
            }
        }
    }
}
