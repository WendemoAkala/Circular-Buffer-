package tests;

import buffer.BufferOverflowException;
import buffer.BufferUnderflowException;
import buffer.CyclicBuffer;
import buffer.InvalidMessageException;
import messages.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class TestCircularBuffer {

    // הודעות בדיקה גלובליות לשימוש ב-Buffer וב-Factory
    private Message m1, m2, m3, m4;

    @BeforeEach
    void setUp() throws InvalidMessageException {
        // יצירת הודעות באמצעות המפעל לבדיקות Buffer
        // m1: 001TEL50
        m1 = MessageFactory.parse("001TEL50");
        // m2: 002GPS10.0,20.0
        m2 = MessageFactory.parse("002GPS10.0,20.0");
        // m3: 003SET0,5
        m3 = MessageFactory.parse("003SET0,5");
        // m4: 004TEL100
        m4 = MessageFactory.parse("004TEL100");
    }

    // =============================================================
    // בדיקות MessageFactory ו-Message Validation
    // =============================================================

    @Test
    void testValidMessages() throws InvalidMessageException {
        // 1. בדיקת GPS
        Message msg1 = MessageFactory.parse("001GPS-73.994454,40.750042");
        assertInstanceOf(LocationMessage.class, msg1);
        LocationMessage lm = (LocationMessage) msg1;
        assertEquals(1, lm.getSensorId());
        assertEquals(-73.994454, lm.getLongitude(), 0.000001);
        assertEquals(40.750042, lm.getLatitude(), 0.000001);

        // 2. בדיקת TEL
        Message msg2 = MessageFactory.parse("042TEL85");
        assertInstanceOf(TelemetryMessage.class, msg2);
        TelemetryMessage tm = (TelemetryMessage) msg2;
        assertEquals(85, tm.getBatteryStatus());

        // 3. בדיקת SET
        Message msg3 = MessageFactory.parse("123SET1,10");
        assertInstanceOf(SettingsMessage.class, msg3);
        SettingsMessage sm = (SettingsMessage) msg3;
        assertTrue(sm.isOn()); // 1 = true
        assertEquals(10, sm.getMsgsPerSecond());
    }

    @Test
    void testInvalidMessages() {
        // 1. Type לא קיים
        assertThrows(InvalidMessageException.class, () -> {
            MessageFactory.parse("001XXXDATA");
        });

        // 2. נתוני GPS לא תקינים (Longitude מחוץ לטווח)
        assertThrows(InvalidMessageException.class, () -> {
            MessageFactory.parse("001GPS-181.0,40.0");
        });

        // 3. נתוני TEL לא תקינים (פורמט לא נומרי)
        assertThrows(InvalidMessageException.class, () -> {
            MessageFactory.parse("042TELAB");
        });

        // 4. נתוני SET לא תקינים (Rate מחוץ לטווח)
        assertThrows(InvalidMessageException.class, () -> {
            MessageFactory.parse("123SET1,1001");
        });
    }

    // =============================================================
    // בדיקות CyclicBuffer
    // =============================================================

    @Test
    void testFIFOOOrdering() throws BufferOverflowException, BufferUnderflowException {
        // בדיקת סדר FIFO בסיסי
        CyclicBuffer cb = new CyclicBuffer(3, false);
        cb.push(m1);
        cb.push(m2);

        assertEquals(m1, cb.pop(), "FIFO: First In should be First Out");
        assertEquals(m2, cb.pop());
        assertTrue(cb.isEmpty());
    }

    @Test
    void testUnderflow() {
        // בדיקת תת-גלישה וחריגה
        CyclicBuffer cb = new CyclicBuffer(2, false);
        assertTrue(cb.isEmpty());

        // pop() מחוצץ ריק צריך להשליך חריגה
        assertThrows(BufferUnderflowException.class, cb::pop);
        assertTrue(cb.getUnderflowFlag(), "Underflow flag should be set.");

        // בדיקה עם popOrNull
        assertNull(cb.popOrNull());
        assertTrue(cb.getUnderflowFlag(), "Underflow flag should be set again.");
    }

    @Test
    void testOverflowNoOverwrite() throws BufferOverflowException {
        // בדיקת גלישה ללא דריסה (הגדרת Flag והשלכת Exception)
        CyclicBuffer cb = new CyclicBuffer(2, false);
        cb.push(m1);
        cb.push(m2);
        assertTrue(cb.isFull());

        // ניסיון push נוסף - גלישה
        assertThrows(BufferOverflowException.class, () -> cb.push(m3));

        assertTrue(cb.getOverflowFlag(), "Overflow flag should be set.");
        assertEquals(2, cb.getSize(), "Size should remain 2 after overflow.");
    }

    @Test
    void testOverflowWithOverwrite() throws BufferOverflowException, BufferUnderflowException {
        // בדיקת גלישה עם דריסה
        CyclicBuffer cb = new CyclicBuffer(2, true);
        cb.push(m1); // Oldest (will be overwritten)
        cb.push(m2);

        // Push נוסף - דריסת m1
        cb.push(m3); // m3 replaces m1

        assertEquals(2, cb.getSize());
        assertFalse(cb.getOverflowFlag(), "Overflow flag should NOT be set with overwrite.");

        assertEquals(m2, cb.pop(), "m2 should be the oldest now (FIFO).");
        assertEquals(m3, cb.pop());
        assertTrue(cb.isEmpty());
    }

    @Test
    void testDynamicResizeIncrease() throws BufferOverflowException, BufferUnderflowException {
        // הגדלת קיבולת
        CyclicBuffer cb = new CyclicBuffer(2, false);
        cb.push(m1);
        cb.push(m2);

        cb.resize(5); // הגדלה ל-5

        assertEquals(5, cb.getMaxSize());
        assertEquals(2, cb.getSize());
        assertFalse(cb.getDataLossResizeFlag());

        // בדיקת המשך פעולת FIFO לאחר resize
        cb.push(m3);
        assertEquals(m1, cb.pop());
        assertEquals(m2, cb.pop());
        assertEquals(m3, cb.pop());
    }

    @Test
    void testDynamicResizeDecreaseNoLoss() throws BufferOverflowException, BufferUnderflowException {
        // הקטנת קיבולת ללא אובדן נתונים
        CyclicBuffer cb = new CyclicBuffer(5, false);
        cb.push(m1);
        cb.push(m2);
        assertEquals(2, cb.getSize());

        cb.resize(3); // מ-5 ל-3 (Size=2 <= New Capacity=3)

        assertEquals(3, cb.getMaxSize());
        assertEquals(2, cb.getSize());
        assertFalse(cb.getDataLossResizeFlag());
        assertEquals(m1, cb.pop());
        assertEquals(m2, cb.pop());
    }

    @Test
    void testDynamicResizeDecreaseWithLossRejected() throws BufferOverflowException {
        // הקטנת קיבולת עם אובדן נתונים (Overwrite=False -> דחייה)
        CyclicBuffer cb = new CyclicBuffer(5, false);
        cb.push(m1);
        cb.push(m2);
        cb.push(m3); // Size=3

        // resize לא מחזיר False, הוא פשוט עוצר את השיטה ומדפיס הודעה.
        // נוודא שהמצב לא השתנה.
        cb.resize(2); // הקטנה ל-2 (Size=3 > New Capacity=2)

        assertEquals(5, cb.getMaxSize(), "Capacity should remain unchanged.");
        assertEquals(3, cb.getSize(), "Contents should remain unchanged.");
        assertFalse(cb.getDataLossResizeFlag());
    }

    @Test
    void testDynamicResizeDecreaseWithLossAccepted() throws BufferOverflowException, BufferUnderflowException {
        // הקטנת קיבולת עם אובדן נתונים (Overwrite=True -> קבלה)
        CyclicBuffer cb = new CyclicBuffer(5, true);
        cb.push(m1); // יזרק (Oldest)
        cb.push(m2); // יזרק
        cb.push(m3); // ישמר (New Oldest)
        cb.push(m4); // ישמר
        assertEquals(4, cb.getSize());

        cb.resize(2); // Size=4 -> קטן ל-2. זורק את m1 ו-m2 (2 הפריטים הישנים ביותר)

        assertEquals(2, cb.getMaxSize());
        assertEquals(2, cb.getSize());
        assertTrue(cb.getDataLossResizeFlag(), "Data loss flag should be set.");

        // רק m3, m4 צריכים להישאר, בסדר זה
        assertEquals(m3, cb.pop());
        assertEquals(m4, cb.pop());
        assertTrue(cb.isEmpty());
    }
}