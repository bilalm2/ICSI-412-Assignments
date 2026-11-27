import java.util.Random;

public class RandomDevice implements Device {
    private final Random[] randomDevices = new Random[10];

    @Override
    public int open(String s) {
        for (int i = 0; i < randomDevices.length; i++) {
            if (randomDevices[i] == null) {
                if (s != null && !s.isEmpty()) {
                    int seed = Integer.parseInt(s);
                    randomDevices[i] = new Random(seed);
                } else {
                    randomDevices[i] = new Random();
                }
                return i;
            }
        }
        return -1; // No available slots
    }

    @Override
    public void close(int id) {
        randomDevices[id] = null; // Close the device
    }

    @Override
    public byte[] read(int id, int size) {
        byte[] data = new byte[size];
        randomDevices[id].nextBytes(data);
        return data;
    }

    @Override
    public int write(int id, byte[] data) {
        return 0; // Writing to a random device does nothing
    }

    @Override
    public void seek(int id, int position) {
        byte[] temp = new byte[position];
        randomDevices[id].nextBytes(temp);
    }
}
