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
package net.raphimc.thingl.gl.resource.image;

public interface ImageStorage {

    default void copyTo(final ImageStorage target, final int srcX, final int srcY, final int srcZ, final int dstX, final int dstY, final int dstZ, final int width, final int height, final int depth) {
        this.copyTo(target, 0, srcX, srcY, srcZ, 0, dstX, dstY, dstZ, width, height, depth);
    }

    void copyTo(final ImageStorage target, final int srcLevel, final int srcX, final int srcY, final int srcZ, final int dstLevel, final int dstX, final int dstY, final int dstZ, final int width, final int height, final int depth);

    int getGlType();

    int getGlId();

    int getTarget();

    int getInternalFormat();

    int getWidth();

    int getHeight();

    void free();

}
