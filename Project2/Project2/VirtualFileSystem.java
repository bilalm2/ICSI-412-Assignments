import java.io.IOException;

public class VirtualFileSystem implements Device {
    private static final int MAX_DEVICES = 10;
    private Device[] devices = new Device[MAX_DEVICES];
    private int[] deviceIds = new int[MAX_DEVICES];

    public VirtualFileSystem() {
        // Initialize the device arrays
        for (int i = 0; i < MAX_DEVICES; i++) {
            devices[i] = null;
            deviceIds[i] = -1;
        }
    }

    @Override
    public int open(String s) throws IOException {
        if (s == null || s.isEmpty()) {
            return -1; // Invalid input
        }

        String[] parts = s.split(" ", 2);
        String deviceType = parts[0];
        String deviceParam = (parts.length > 1) ? parts[1] : "";

        Device device;
        if ("random".equalsIgnoreCase(deviceType)) {
            device = new RandomDevice();
        } else if ("file".equalsIgnoreCase(deviceType)) {
            device = new FakeFileSystem();
        } else {
            return -1; // Unsupported device type
        }

        int deviceId = device.open(deviceParam);
        if (deviceId == -1) {
            return -1; // Failed to open the device
        }

        for (int i = 0; i < MAX_DEVICES; i++) {
            if (devices[i] == null) {
                devices[i] = device;
                deviceIds[i] = deviceId;
                return i; // Return the index as the handle for the device
            }
        }

        // If no slots are available, close the device and return an error
        device.close(deviceId);
        return -1;
    }

    @Override
    public void close(int vfsId) throws IOException {
        if (vfsId < 0 || vfsId >= MAX_DEVICES || devices[vfsId] == null) {
            throw new IOException("Invalid VFS ID");
        }

        // Close the actual device
        int deviceId = deviceIds[vfsId];
        devices[vfsId].close(deviceId);

        // Remove the device and deviceId from the arrays
        devices[vfsId] = null;
        deviceIds[vfsId] = -1;
    }

    @Override
    public byte[] read(int vfsId, int size) {
        if (vfsId < 0 || vfsId >= MAX_DEVICES || devices[vfsId] == null) {
            return null; // Invalid VFS ID
        }

        int deviceId = deviceIds[vfsId];
        return devices[vfsId].read(deviceId, size);
    }

    @Override
    public void seek(int vfsId, int to) {
        if (vfsId < 0 || vfsId >= MAX_DEVICES || devices[vfsId] == null) {
            return; // Invalid VFS ID
        }

        int deviceId = deviceIds[vfsId];
        devices[vfsId].seek(deviceId, to);
    }

    @Override
    public int write(int vfsId, byte[] data) {
        if (vfsId < 0 || vfsId >= MAX_DEVICES || devices[vfsId] == null) {
            return -1; // Invalid VFS ID
        }

        int deviceId = deviceIds[vfsId];
        return devices[vfsId].write(deviceId, data);
    }
}
