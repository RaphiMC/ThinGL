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
package net.raphimc.thingl.text.shaping.impl;

import net.raphimc.thingl.resource.font.instance.FontInstance;
import net.raphimc.thingl.text.TextRun;
import net.raphimc.thingl.text.TextSegment;
import net.raphimc.thingl.text.shaping.ShapedTextRun;
import net.raphimc.thingl.text.shaping.ShapedTextSegment;
import net.raphimc.thingl.text.shaping.TextShaper;

import java.util.ArrayList;
import java.util.List;

public class BasicTextShaper extends TextShaper {

    public static final BasicTextShaper INSTANCE = new BasicTextShaper();

    @Override
    public ShapedTextRun shape(final TextRun textRun) {
        final FontInstance font = textRun.font();
        float x = 0F;
        final List<ShapedTextSegment> shapedTextSegments = new ArrayList<>(textRun.segments().size());
        for (TextSegment textSegment : textRun.segments()) {
            final String text = textSegment.text();
            final List<Glyph> glyphs = new ArrayList<>(text.length());
            for (int i = 0; i < text.length(); ) {
                final int codePoint = text.codePointAt(i);
                final int glyphIndex = font.getFace().getGlyphIndex(codePoint);
                glyphs.add(new Glyph(glyphIndex, x, 0F));
                x += font.getGlyphMetrics(glyphIndex).xAdvance();
                i += Character.charCount(codePoint);
            }
            shapedTextSegments.add(new ShapedTextSegment(font, glyphs, textSegment.style()));
        }
        return new ShapedTextRun(font, shapedTextSegments);
    }

}
