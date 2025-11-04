import buffer.*;
import messages.*;

public class Main {
    public static void main(String[] args) {
        try {
            CyclicBuffer buffer = new CyclicBuffer(3, true);

            Message m1 = MessageFactory.parse("001GPS-73.994454,40.750042");
            Message m2 = MessageFactory.parse("042TEL85");
            Message m3 = MessageFactory.parse("123SET1,10");

            buffer.push(m2);
            buffer.push(m3);
            buffer.push(m1);

            System.out.println("Buffer: " + buffer);

            buffer.push(MessageFactory.parse("555TEL99")); // overwrite oldest
            System.out.println("After overwrite: " + buffer);

            System.out.println("Pop: " + buffer.pop());
            System.out.println("Pop: " + buffer.pop());

            buffer.resize(2);
            System.out.println("After resize: " + buffer);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
