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
package net.raphimc.thingl.gl.resource.image.texture;

import net.raphimc.thingl.gl.resource.image.MultisampleImageStorage;
import org.lwjgl.opengl.GL32C;

public abstract class MultisampleTexture extends ImageTexture implements MultisampleImageStorage {

    public MultisampleTexture(final int target) {
        super(target);
    }

    protected MultisampleTexture(final int glId, final Object unused) {
        super(glId, unused);
    }

    @Override
    public int getSamples() {
        return this.getLevelParameterInt(0, GL32C.GL_TEXTURE_SAMPLES);
    }

}
