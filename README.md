# Java OS Simulator

A simulated operating system written in Java, built across a series of operating-systems course assignments. It models the core pieces of a real OS: a kernel that handles system calls, a priority-based process scheduler, cooperative multitasking with a timer interrupt, and a virtual file system with pluggable devices.

Each "process" runs on its own Java thread, and a shared semaphore ensures only one thread (a userland process or the kernel) runs at any moment, mimicking a single-CPU machine.

---

## Features

### Assignment 1 — Kernel & Cooperative Multitasking
- **User/kernel separation:** Userland processes never touch the kernel directly. They go through the `OS` class, which records the call type and parameters, then switches to the kernel thread.
- **System call dispatch:** `Kernel` reads `OS.currentCall` and runs the matching handler (`CreateProcess`, `SwitchProcess`, `Sleep`, `Exit`, and the device calls).
- **Timer interrupt:** A `java.util.Timer` fires every **250 ms** and flags the running process's quantum as expired.
- **Cooperation:** Processes call `cooperate()` in their loops; if the quantum has expired, control returns to the kernel so another process can run.
- **Idle process:** `IdleClass` keeps the CPU busy when nothing else is ready.

### Assignment 2 — Priority Scheduling
- **Three priority levels:** `REAL_TIME`, `INTERACTIVE`, `BACKGROUND`, each with its own queue.
- **Process Control Blocks:** `PCB` wraps each process with a PID, a priority and its open-device table.
- **Demotion:** A process that uses its full quantum is demoted one level (Real-time → Interactive → Background).
- **Randomized queue selection:** The scheduler starts at a random queue and searches circularly, so lower-priority processes are not starved.
- **Sleep:** `OS.sleep(ms)` removes a process from the run queues until its wake-up time passes.

### Assignment 3 — Devices & Virtual File System
- **`Device` interface:** `open`, `close`, `read`, `write`, `seek`.
- **`VirtualFileSystem`:** Parses strings like `"random 7"` or `"file data.txt"`, routes the request to the right device and maps VFS IDs to device-local IDs.
- **`RandomDevice`:** Returns random bytes from a seeded `java.util.Random`. Writes are ignored; seeking skips ahead in the random stream.
- **`FakeFileSystem`:** Real file I/O backed by `RandomAccessFile`.
- **Per-process device tables:** Each `PCB` holds 10 slots that map process-local handles to VFS IDs, so processes can't see each other's open devices.
- **Cleanup:** `PCB.closeAllDevices()` releases a process's devices when it finishes.

---

## Architecture

```
 Userland process (HelloWorld, GoodbyeWorld, Init, IdleClass)
        │  OS.open(), OS.read(), OS.sleep(), cooperate() ...
        ▼
 OS  ── sets currentCall + parameters, switches to kernel
        │
        ▼
 Kernel ── dispatches the system call
        │
        ├── Scheduler ── priority queues, demotion, sleep, timer
        │
        └── VirtualFileSystem
                ├── RandomDevice
                └── FakeFileSystem
```

### System call flow
1. A process calls a method such as `OS.write(id, data)`.
2. `OS` clears `parameters`, adds the arguments and sets `currentCall = Write`.
3. `OS.switchToKernel()` starts the kernel and stops the current process.
4. `Kernel.main()` handles the call, stores any result in `OS.retVal`, and resumes the scheduled process.
5. The process reads `OS.retVal` and continues.

---

## Project Structure

| File | Purpose |
|------|---------|
| `Main.java` | Entry point: boots the OS and runs a device test (open, write, read, seek, close). |
| `OS.java` | System call interface used by userland code. |
| `Kernel.java` | Handles system calls and maps process handles to VFS IDs. |
| `Scheduler.java` | Priority queues, demotion, sleeping and the 250 ms timer. |
| `Process.java` | Base class: thread management, semaphore control, `cooperate()`. |
| `UserlandProcess.java` | Base class for all user programs. |
| `PCB.java` | Process Control Block: PID, priority, device table. |
| `Priority.java` | Enum of priority levels. |
| `Init.java` | First process; launches `HelloWorld` and `GoodbyeWorld`. |
| `HelloWorld.java` / `GoodbyeWorld.java` | Sample processes that print in a loop. |
| `IdleClass.java` | Idle process that runs when nothing else is ready. |
| `Device.java` | Interface shared by all devices. |
| `VirtualFileSystem.java` | Routes device requests by type. |
| `RandomDevice.java` | Random-number device. |
| `FakeFileSystem.java` | File-backed device using `RandomAccessFile`. |

---

## Getting Started

### Requirements
- Java 8 or newer (JDK)

### Build and run
```bash
javac *.java
java Main
```

### Expected behavior
- The device test in `Main` opens a random device (seed `7`) and a file called `device1`, writes to both, reads back, seeks, and closes them.
- `HelloWorld` and `GoodbyeWorld` print their messages roughly once a second, interleaved by the scheduler.
- Demotion messages appear as processes use up their quanta.

> Running the program creates a file named `device1` in the working directory.

---

## Usage Examples

**Creating a process**
```java
OS.CreateProcess(new HelloWorld(), Priority.INTERACTIVE);
```

**Writing a userland program**
```java
public class MyProcess extends UserlandProcess {
    @Override
    public void main() throws InterruptedException {
        while (true) {
            System.out.println("Working...");
            cooperate(); // yield if the quantum has expired
        }
    }
}
```

**Using devices**
```java
int rand = OS.open("random 42");       // seeded random device
byte[] bytes = OS.read(rand, 16);      // 16 random bytes
OS.close(rand);

int file = OS.open("file notes.txt");  // file-backed device
OS.write(file, "hello".getBytes());
OS.seek(file, 0);
byte[] back = OS.read(file, 5);
OS.close(file);
```

---

## Known Limitations

This is a teaching simulator, and a few rough edges remain:

- **Cooperative only:** A process that never calls `cooperate()` can't be preempted.
- **Single shared semaphore:** All processes share one static semaphore, so which waiting thread wakes next depends on the JVM.
- **Sleep wake-up:** Woken processes are added to a list the scheduler doesn't read from, so they may not be rescheduled. In `Kernel`, the `Sleep` case is also missing a `break` and falls through to `Exit`.
- **Fixed table sizes:** Each device type, the VFS and each PCB support at most 10 open handles.
- **Device creation:** The VFS creates a new device instance per `open`, so each instance only ever uses its first slot.
- **Debug output:** `Kernel.write()` still prints debug lines.

---

## License

Created for academic coursework. Check your course's academic-integrity policy before reusing this code.
