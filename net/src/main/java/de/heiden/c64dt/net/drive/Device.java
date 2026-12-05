package de.heiden.c64dt.net.drive;

import de.heiden.c64dt.charset.C64Charset;
import de.heiden.c64dt.net.drive.path.IPath;
import de.heiden.c64dt.net.drive.path.Path;
import de.heiden.c64dt.net.drive.stream.AbstractStream;
import de.heiden.c64dt.net.drive.stream.IStream;
import de.heiden.c64dt.net.drive.stream.NullStream;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;

import static com.github.cowwoc.requirements10.java.DefaultJavaValidators.requireThat;
import static java.util.Locale.ROOT;

/**
 * Simulated device.
 */
public class Device {
    private static final byte COMMAND_CHANNEL = 15;

    private final IStream[] streams;
    private byte[] error;
    private final IPath path;

    /**
     * Constructor.
     */
    public Device(File root) throws FileNotFoundException {
        requireThat(root.isDirectory(), "root.isDirectory()").isTrue();

        streams = new IStream[16];
        for (var i = 0; i < streams.length; i++) {
            streams[i] = new NullStream();
        }

        streams[COMMAND_CHANNEL] = new CommandStream();

        error = Error.OK.toBytes(0, 0);

        path = new Path(null, root);
    }

    public boolean isOpen(int channel) {
        assertValidChannel(channel);

        return streams[channel].isOpen();
    }

    public void open(int channel, byte[] file) throws DeviceException {
        assertValidChannel(channel);

        // Create new channel from path.
        if (channel != COMMAND_CHANNEL) {
            if (streams[channel].isOpen()) {
                close(channel);
            }

            try {
                streams[channel] = path.getFile(file);
            } catch (FileNotFoundException e) {
                error = Error.NOTFOUND.toBytes(0, 0);
                throw new DeviceException(Error.NOTFOUND);
            }
        }

        streams[channel].open(file);
    }

    public void incrementPosition(int channel, int increment) throws DeviceException {
        assertOpen(channel);

        streams[channel].incrementPosition(increment);
    }

    public byte[] read(int channel, int length) throws DeviceException {
        assertOpen(channel);

        try {
            return streams[channel].read(length);
        } catch (IOException e) {
            throw new DeviceException(Error.NOTFOUND);
        }
    }

    public void write(int channel, byte[] data) throws DeviceException {
        assertOpen(channel);

        try {
            streams[channel].write(data);
        } catch (IOException e) {
            throw new DeviceException(Error.NOTFOUND);
        }
    }

    public void close(int channel) throws DeviceException {
        assertValidChannel(channel);

        streams[channel].close();
    }

    protected final void assertValidChannel(int channel) {
        requireThat(channel, "channel").isBetween(0, 15 + 1);
    }

    protected final void assertOpen(int channel) throws DeviceException {
        if (!isOpen(channel)) {
            throw new DeviceException(Error.FILENOTOPEN);
        }
    }

    /**
     * Stream for handling commands.
     */
    private class CommandStream extends AbstractStream {
        @Override
        public boolean isOpen() {
            // The command channel is always open.
            return true;
        }

        @Override
        // The path is not used yet.
        @SuppressWarnings("UnusedVariable")
        public void open(byte[] data) {
            var command = C64Charset.LOWER.toString(data);
            if (command.toLowerCase(ROOT).startsWith("cd:")) {
                var path = command.substring(3);
                // TODO Change path.
            }
        }

        @Override
        public byte[] doRead(int length) {
            // Reset error to OK when last error has been completely read.
            if (getPosition() >= error.length) {
                error = Error.OK.toBytes(0, 0);
                return new byte[0];
            }

            // Read current error.
            length = Math.min(length, error.length - getPosition());
            var result = new byte[length];
            System.arraycopy(error, getPosition(), result, 0, length);

            return result;
        }

        @Override
        public void doWrite(byte[] data) {
            // Nothing to do.
        }
    }
}
