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

import net.raphimc.thingl.text.TextBlock;
import net.raphimc.thingl.text.TextLine;
import net.raphimc.thingl.text.TextRun;

import java.util.ArrayList;
import java.util.List;

public abstract class TextShaper {

    public ShapedTextBlock shape(final TextBlock textBlock) {
        final List<ShapedTextLine> shapedTextLines = new ArrayList<>(textBlock.lines().size());
        for (TextLine textLine : textBlock.lines()) {
            shapedTextLines.add(this.shape(textLine));
        }
        return new ShapedTextBlock(shapedTextLines);
    }

    public ShapedTextLine shape(final TextLine textLine) {
        final List<ShapedTextRun> shapedTextRuns = new ArrayList<>(textLine.runs().size());
        for (TextRun textRun : textLine.runs()) {
            shapedTextRuns.add(this.shape(textRun));
        }
        return new ShapedTextLine(shapedTextRuns);
    }

    public abstract ShapedTextRun shape(final TextRun textRun);

    public record Glyph(int index, float x, float y) {
    }

}
