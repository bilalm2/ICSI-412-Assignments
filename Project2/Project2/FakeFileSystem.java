import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.RandomAccessFile;

public class FakeFileSystem implements Device {
    private RandomAccessFile[] files = new RandomAccessFile[10];

    @Override
    public int open(String s) {
        for (int i = 0; i < files.length; i++) {
            if (files[i] == null) {
                try {
                    files[i] = new RandomAccessFile(s, "rw");
                    return i;
                } catch (FileNotFoundException e) {
                    return -1;
                }
            }
        }
        return -1; // No available slots
    }

    @Override
    public void close(int id) throws IOException {
        files[id].close();
        files[id] = null;
    }

    @Override
    public byte[] read(int id, int size) {
        if (id >= 0 && id < files.length && files[id] != null) {
            byte[] buffer = new byte[size];
            try {
                int bytesRead = files[id].read(buffer);
                if (bytesRead < size) {
                    // If fewer bytes are read, trim the array
                    byte[] result = new byte[bytesRead];
                    System.arraycopy(buffer, 0, result, 0, bytesRead);
                    return result;
                }
                return buffer;
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        throw new IllegalArgumentException("Invalid file ID.");
    }

    @Override
    public int write(int id, byte[] data) {
        if (id >= 0 && id < files.length && files[id] != null) {
            try {
                files[id].write(data);
                return data.length;
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        throw new IllegalArgumentException("Invalid file ID.");
    }

    @Override
    public void seek(int id, int position) {
        if (id >= 0 && id < files.length && files[id] != null) {
            try {
                files[id].seek(position);
            } catch (IOException e) {
                e.printStackTrace();
            }
        } else {
            throw new IllegalArgumentException("Invalid file ID.");
        }
    }
}
