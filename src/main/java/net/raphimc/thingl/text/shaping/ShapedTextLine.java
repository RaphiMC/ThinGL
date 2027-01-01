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
package net.raphimc.thingl.text.shaping;

import org.joml.primitives.Rectanglef;

import java.util.List;

public record ShapedTextLine(List<ShapedTextRun> runs, Rectanglef visualBounds, Rectanglef logicalBounds) {

    public ShapedTextLine(final List<ShapedTextRun> runs) {
        this(runs, new Rectanglef(), new Rectanglef());
        this.calculateBounds();
    }

    public void calculateBounds() {
        if (this.runs.isEmpty()) {
            this.visualBounds.setMin(0F, 0F).setMax(0F, 0F);
            this.logicalBounds.setMin(0F, 0F).setMax(0F, 0F);
            return;
        }

        this.visualBounds.setMin(Float.MAX_VALUE, Float.MAX_VALUE).setMax(-Float.MAX_VALUE, -Float.MAX_VALUE);
        this.logicalBounds.setMin(Float.MAX_VALUE, Float.MAX_VALUE).setMax(-Float.MAX_VALUE, -Float.MAX_VALUE);
        float x = 0F;
        for (ShapedTextRun run : this.runs) {
            this.visualBounds.union(run.visualBounds().translate(x, 0F, new Rectanglef()));
            this.logicalBounds.union(run.logicalBounds().translate(x, 0F, new Rectanglef()));
            x += run.logicalBounds().lengthX();
        }
    }

}
