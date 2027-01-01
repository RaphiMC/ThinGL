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
package net.raphimc.thingl.rendering.bufferbuilder.impl;

import net.raphimc.thingl.memory.MemoryBuffer;
import net.raphimc.thingl.rendering.bufferbuilder.StdShaderBufferBuilder;

import java.util.function.Function;

public class Std430ShaderBufferBuilder extends StdShaderBufferBuilder {

    public static final Function<MemoryBuffer, Std430ShaderBufferBuilder> SUPPLIER = Std430ShaderBufferBuilder::new;

    public Std430ShaderBufferBuilder(final MemoryBuffer memoryBuffer) {
        super(memoryBuffer);
    }

    @Override
    protected int getStructAlignment(final int maxMemberAlignment) {
        return maxMemberAlignment;
    }

}
