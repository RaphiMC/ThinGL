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
package net.raphimc.thingl.gl.resource.sync;

import net.raphimc.thingl.ThinGL;
import org.lwjgl.opengl.GL32C;

import java.util.Objects;

public abstract class GLSyncObject {

    private long pointer;

    protected GLSyncObject(final long pointer) {
        this.pointer = pointer;
    }

    public static GLSyncObject fromPointer(final long pointer) {
        if (!ThinGL.glBackend().isSync(pointer)) {
            throw new IllegalArgumentException("Not a sync object");
        }
        return fromPointerUnsafe(pointer);
    }

    public static GLSyncObject fromPointerUnsafe(final long pointer) {
        final int objectType = ThinGL.glBackend().getSynci(pointer, GL32C.GL_OBJECT_TYPE);
        return switch (objectType) {
            case GL32C.GL_SYNC_FENCE -> FenceSync.fromPointerUnsafe(pointer);
            default -> throw new IllegalArgumentException("Unsupported sync object type: " + objectType);
        };
    }

    public void free() {
        if (this.isAllocated()) {
            try {
                ThinGL.glBackend().deleteSync(this.pointer);
            } finally {
                this.pointer = 0L;
            }
        }
    }

    public boolean isAllocated() {
        return this.pointer != 0L;
    }

    public abstract int getGlType();

    public final long getPointer() {
        this.assertAllocated();
        return this.pointer;
    }

    @Override
    public final boolean equals(final Object o) {
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final GLSyncObject that = (GLSyncObject) o;
        return this.pointer == that.pointer;
    }

    @Override
    public final int hashCode() {
        return Objects.hashCode(this.pointer);
    }

    protected final void assertAllocated() {
        if (!this.isAllocated()) {
            throw new IllegalStateException("The OpenGL object is not allocated or has been freed");
        }
    }

}
