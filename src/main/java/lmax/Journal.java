package lmax;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

/**
 * Appends every input event to a file before the business logic sees it. After a crash, replaying the file rebuilds the
 * same state, so the business logic needs no database.
 */
public class Journal implements EventHandler, AutoCloseable {
    private final FileOutputStream file;
    private final DataOutputStream out;

    public Journal(File path) throws IOException {
        file = new FileOutputStream(path, true);
        out = new DataOutputStream(new BufferedOutputStream(file));
    }

    @Override
    public void onEvent(OrderEvent event, boolean endOfBatch) throws IOException {
        out.writeUTF(event.instrument);
        out.writeLong(event.quantity);
        if (endOfBatch) {
            // one disk sync for the whole batch, because the sync is the slow part
            out.flush();
            file.getFD().sync();
        }
    }

    public static void replay(File path, PositionService service) throws IOException {
        OrderEvent event = new OrderEvent();
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(new FileInputStream(path)))) {
            while (true) {
                event.set(in.readUTF(), in.readLong());
                service.onEvent(event, false);
            }
        } catch (EOFException endOfJournal) {
            // every event has been replayed
        }
    }

    @Override
    public void close() throws IOException {
        out.close();
    }
}
