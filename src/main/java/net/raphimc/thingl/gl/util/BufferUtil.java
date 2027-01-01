/*
 * This file is part of ThinGL - https://github.com/RaphiMC/ThinGL
 * Copyright (C) 2024-2027 RK_01/RaphiMC and contributors
 *
 * SPDX-License-Identifier: LGPL-3.0-or-later
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package net.raphimc.thingl.gl.util;

import net.raphimc.thingl.gl.resource.buffer.Buffer;
import net.raphimc.thingl.gl.resource.buffer.impl.ImmutableBuffer;
import net.raphimc.thingl.gl.resource.buffer.impl.MutableBuffer;
import net.raphimc.thingl.resource.memory.Memory;

public final class BufferUtil {

    public static final long DEFAULT_BUFFER_SIZE = 256 * 1024L;

    private BufferUtil() {
    }

    public static Buffer uploadResizing(Buffer buffer, final Memory dataBuffer) {
        buffer = ensureSize(buffer, dataBuffer.getSize());
        buffer.upload(dataBuffer);
        return buffer;
    }

    public static Buffer resize(final Buffer buffer, final long size) {
        if (buffer.getSize() >= size) {
            return buffer;
        }

        if (buffer instanceof ImmutableBuffer immutableBuffer) {
            final ImmutableBuffer newBuffer = new ImmutableBuffer(size, immutableBuffer.getFlags());
            newBuffer.setDebugName(immutableBuffer.getDebugName());
            immutableBuffer.copyTo(newBuffer, 0, 0, immutableBuffer.getSize());
            immutableBuffer.free();
            return newBuffer;
        } else if (buffer instanceof MutableBuffer mutableBuffer) {
            final MutableBuffer newBuffer = new MutableBuffer(size, mutableBuffer.getUsage());
            newBuffer.setDebugName(mutableBuffer.getDebugName());
            mutableBuffer.copyTo(newBuffer, 0, 0, mutableBuffer.getSize());
            mutableBuffer.free();
            return newBuffer;
        } else {
            throw new IllegalArgumentException("Unsupported buffer type " + buffer.getClass().getSimpleName());
        }
    }

    private static Buffer ensureSize(final Buffer buffer, final long size) {
        if (buffer instanceof ImmutableBuffer immutableBuffer) {
            if (immutableBuffer.getSize() < size) {
                final String debugName = immutableBuffer.getDebugName();
                final int flags = immutableBuffer.getFlags();
                immutableBuffer.free();
                final ImmutableBuffer newBuffer = new ImmutableBuffer(size, flags);
                newBuffer.setDebugName(debugName);
                return newBuffer;
            }
            return immutableBuffer;
        } else if (buffer instanceof MutableBuffer mutableBuffer) {
            mutableBuffer.ensureSize(size);
            return mutableBuffer;
        } else {
            throw new IllegalArgumentException("Unsupported buffer type " + buffer.getClass().getSimpleName());
        }
    }

}
