import java.io.IOException;

public interface Device {
    int open(String s) throws IOException;
    void close(int id) throws IOException;
    byte[] read(int id, int size);
    void seek(int id, int to);
    int write(int id, byte[] data);
}
