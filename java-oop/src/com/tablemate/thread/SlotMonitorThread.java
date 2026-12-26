package com.tablemate.thread;

import com.tablemate.enums.BookingStatus;
import com.tablemate.model.Reservation;
import com.tablemate.storage.DataStore;
import java.util.Iterator;

/**
 * Background Thread subclass periodically summarizing active reservations and
 * ensuring snapshot consistency (Unit 4: Thread subclass, priority, synchronized, isAlive/join).
 */
public class SlotMonitorThread extends Thread {
    private final DataStore store;
    private volatile boolean active = true;

    public SlotMonitorThread(DataStore store) {
        super("Tablemate-SlotMonitor");
        this.store = store;
        this.setPriority(Thread.MIN_PRIORITY + 1);
    }

    public void stopMonitor() {
        this.active = false;
        this.interrupt();
    }

    @Override
    public void run() {
        while (active) {
            try {
                Thread.sleep(15000L);
                int confirmed = countConfirmedBookings();
                if (confirmed > 0) {
                    store.logActivity("SlotMonitor check: " + confirmed + " confirmed bookings active.");
                }
            } catch (InterruptedException ex) {
                break;
            }
        }
    }

    private int countConfirmedBookings() {
        synchronized (store) {
            int count = 0;
            Iterator<Reservation> it = store.getReservations().findAllSorted().iterator();
            while (it.hasNext()) {
                if (it.next().getStatus() == BookingStatus.CONFIRMED) {
                    count++;
                }
            }
            return count;
        }
    }
}
