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
package net.raphimc.thingl.util;

public final class MathUtil {

    public static final float PI = org.joml.Math.PI_f;
    public static final float TWO_PI = org.joml.Math.PI_TIMES_2_f;
    public static final float HALF_PI = org.joml.Math.PI_OVER_2_f;

    public static final float FIXED_16_16 = Math.powExact(2, 16);
    public static final float FIXED_26_6 = Math.powExact(2, 6);

    private MathUtil() {
    }

    /**
     * Encodes a float value into a half precision float (IEEE-754 fp16) value.
     *
     * @param v The float value to encode
     * @return The encoded half precision float
     */
    public static short encodeHalfFloat(final float v) {
        final int bits = Float.floatToRawIntBits(v);
        final int s = (bits >>> 16) & 0x8000;
        final int em = bits & 0x7FFFFFFF;

        int h = (em - (112 << 23) + (1 << 12)) >> 13;
        h = (em < (113 << 23)) ? 0 : h;
        h = (em >= (143 << 23)) ? 0x7C00 : h;
        h = (em > (255 << 23)) ? 0x7E00 : h;

        return (short) (s | h);
    }

    /**
     * Decodes a half precision float (IEEE-754 fp16) value into a float value.
     *
     * @param v The half precision float to decode
     * @return The decoded float value
     */
    public static float decodeHalfFloat(final short v) {
        final int s = (v & 0x8000) << 16;
        final int em = v & 0x7FFF;

        int r = (em + (112 << 10)) << 13;
        r = (em < (1 << 10)) ? 0 : r;
        r += (em >= (31 << 10)) ? (112 << 23) : 0;

        return Float.intBitsToFloat(s | r);
    }

}
