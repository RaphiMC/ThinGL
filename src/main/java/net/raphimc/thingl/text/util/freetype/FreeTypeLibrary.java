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
package net.raphimc.thingl.text.util.freetype;

import net.raphimc.thingl.gl.text.SDFTextRenderer;
import net.raphimc.thingl.implementation.Capabilities;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.freetype.FreeType;

import java.nio.ByteBuffer;

public class FreeTypeLibrary {

    static {
        Capabilities.assertFreeTypeAvailable();
    }

    private final long pointer;

    public FreeTypeLibrary() {
        try (MemoryStack memoryStack = MemoryStack.stackPush()) {
            final PointerBuffer instanceBuffer = memoryStack.mallocPointer(1);
            FreeTypeException.check(FreeType.FT_Init_FreeType(instanceBuffer), "Failed to initialize FreeType library");
            this.pointer = instanceBuffer.get(0);

            final ByteBuffer sdfSpreadPropertyBuffer = memoryStack.malloc(Integer.BYTES);
            sdfSpreadPropertyBuffer.putInt(0, SDFTextRenderer.DF_PX_RANGE);
            FreeTypeException.check(FreeType.FT_Property_Set(this.pointer, "sdf", "spread", sdfSpreadPropertyBuffer), "Failed to set SDF spread property");
            FreeTypeException.check(FreeType.FT_Property_Set(this.pointer, "bsdf", "spread", sdfSpreadPropertyBuffer), "Failed to set BSDF spread property");
        }
    }

    public long getPointer() {
        return this.pointer;
    }

    public void free() {
        FreeTypeException.check(FreeType.FT_Done_FreeType(this.pointer), "Failed to free FreeType library");
    }

}
