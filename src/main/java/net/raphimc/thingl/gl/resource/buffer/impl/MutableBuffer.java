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
package net.raphimc.thingl.gl.resource.buffer.impl;

import net.raphimc.thingl.ThinGL;
import net.raphimc.thingl.gl.resource.buffer.Buffer;
import net.raphimc.thingl.resource.memory.Memory;
import org.lwjgl.opengl.GL15C;

public class MutableBuffer extends Buffer {

    public MutableBuffer(final long size, final int usage) {
        this.initialize(size, usage);
    }

    public MutableBuffer(final Memory data, final int usage) {
        this.initialize(data, usage);
    }

    protected MutableBuffer(final int glId) {
        super(glId);
    }

    public static MutableBuffer fromGlIdUnsafe(final int glId) {
        return new MutableBuffer(glId);
    }

    public void initialize(final long size, final int usage) {
        this.parameters.clear();
        ThinGL.glBackend().namedBufferData(this.getGlId(), size, usage);
    }

    public void initialize(final Memory data, final int usage) {
        this.parameters.clear();
        ThinGL.glBackend().namedBufferData(this.getGlId(), data.getSize(), data.getAddress(), usage);
    }

    public void ensureSize(final long size) {
        if (this.getSize() < size) {
            this.setSize(size);
        }
    }

    public void setSize(final long size) {
        this.initialize(size, this.getUsage());
    }

    public int getUsage() {
        return this.getParameterInt(GL15C.GL_BUFFER_USAGE);
    }

}
