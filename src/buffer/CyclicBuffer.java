package buffer;

import messages.Message;

import java.util.Arrays;

public class CyclicBuffer {
    private Message[] buffer;
    private int head = 0;
    private int tail = 0;
    private int size = 0;
    private boolean overwrite;

    private boolean overflowFlag = false;
    private boolean underflowFlag = false;
    private boolean dataLossResizeFlag = false;

    public CyclicBuffer(int capacity, boolean overwrite) {
        if (capacity < 1 || capacity > 100)
            throw new IllegalArgumentException("Capacity must be 1–100");
        this.buffer = new Message[capacity];
        this.overwrite = overwrite;
    }

    public void push(Message msg) throws BufferOverflowException {
        if (isFull()) {

            if (!overwrite) {
                overflowFlag = true;

                throw new BufferOverflowException("Buffer full — overwrite disabled");
            }
            try {
                pop(); // remove oldest
            } catch (BufferUnderflowException e) {
                // Should never happen — safe to ignore or log
                System.err.println("Unexpected underflow while overwriting: " + e.getMessage());
            }
        }
        buffer[tail] = msg;
        tail = (tail + 1) % buffer.length;
        size++;
    }

    public Message pop() throws BufferUnderflowException {
        if (isEmpty()) {
            underflowFlag = true;
            throw new BufferUnderflowException("Buffer empty");
        }
        Message msg = buffer[head];
        buffer[head] = null;
        head = (head + 1) % buffer.length;
        size--;
        return msg;
    }

    public Message popOrNull() {
        if (isEmpty()) {
            underflowFlag = true;
            return null;
        }
        try {
            return pop();
        } catch (BufferUnderflowException e) {
            return null;
        }
    }

    public void resize(int newCapacity) {
        if (newCapacity < 1 || newCapacity > 100)
            throw new IllegalArgumentException("Invalid capacity");

        if (newCapacity == buffer.length) return;

        if (size > newCapacity) {
            if (overwrite) {
                int removeCount = size - newCapacity;
                for (int i = 0; i < removeCount; i++) popOrNull();
                dataLossResizeFlag = true;
            } else {
                System.out.println("Resize rejected: would lose data and overwrite=false");
                return;
            }
        }

        Message[] newBuffer = new Message[newCapacity];
        for (int i = 0; i < size; i++)
            newBuffer[i] = buffer[(head + i) % buffer.length];
        buffer = newBuffer;
        head = 0;
        tail = size % newCapacity;
    }

    public int getSize() {
        return size;
    }

    public int getMaxSize() {
        return buffer.length;
    }

    public boolean isFull() {
        return size == buffer.length;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public void clearFlags() {
        overflowFlag = false;
        underflowFlag = false;
        dataLossResizeFlag = false;
    }

    public boolean getOverflowFlag() {
        boolean temp = overflowFlag;
        overflowFlag = false;
        return temp;
    }

    public boolean getUnderflowFlag() {
        boolean temp = underflowFlag;
        underflowFlag = false;
        return temp;
    }

    public boolean getDataLossResizeFlag() {
        boolean temp = dataLossResizeFlag;
        dataLossResizeFlag = false;
        return temp;
    }

    @Override
    public String toString() {
        return Arrays.toString(buffer);
    }
}
