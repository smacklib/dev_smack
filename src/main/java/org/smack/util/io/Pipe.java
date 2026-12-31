/*
 * Smack Java @ https://github.com/smacklib/dev_smack
 *
 * Copyright © 2012-2026 Michael G. Binz
 */

/* Released under Gnu Public License */

package org.smack.util.io;

import java.io.InputStream;
import java.io.OutputStream;

/**
 * A simple pipe.  Write to the write end, read from the read end.
 *
 * @author Michael Binz
 */
public interface Pipe extends AutoCloseable
{
    /**
     * Get the Pipe's write end.
     *
     * @return The write end.
     */
    OutputStream getWriteEnd();

    /**
     * Get the pipes read end.
     *
     * @return The read end.
     */
    InputStream getReadEnd();

    /**
     * Close the pipe.
     */
    @Override
    void close();
}
