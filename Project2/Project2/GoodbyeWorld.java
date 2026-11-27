public class GoodbyeWorld extends UserlandProcess {
    @Override
    public void main() throws InterruptedException {
        while (true) {
            System.out.println("Goodbye World");
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            cooperate();
        }
    }
}