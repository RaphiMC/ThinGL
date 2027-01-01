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
package net.raphimc.thingl.text.markup.handler;

import net.raphimc.thingl.resource.font.instance.FontInstance;
import net.raphimc.thingl.text.TextRun;
import net.raphimc.thingl.text.TextSegment;
import net.raphimc.thingl.text.TextStyle;

public class TextRunMarkupHandler extends TextMarkupHandler {

    private final TextRun textRun;

    public TextRunMarkupHandler(final FontInstance font, final TextStyle baseStyle) {
        super(baseStyle);
        this.textRun = new TextRun(font);
    }

    @Override
    protected void handleStyledText(final String text, final TextStyle style) {
        this.textRun.add(new TextSegment(text, style));
    }

    public TextRun getTextRun() {
        return this.textRun;
    }

}
