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

import net.lenni0451.commons.color.Color;
import net.raphimc.thingl.ThinGL;
import net.raphimc.thingl.gl.renderer.impl.RendererText;
import net.raphimc.thingl.gl.text.BitmapTextRenderer;
import net.raphimc.thingl.gl.text.SDFTextRenderer;
import net.raphimc.thingl.implementation.application.GLFWApplicationRunner;
import net.raphimc.thingl.resource.font.face.impl.FreeTypeFontFace;
import net.raphimc.thingl.resource.font.instance.FontInstance;
import net.raphimc.thingl.text.TextRun;
import net.raphimc.thingl.text.TextSegment;
import net.raphimc.thingl.text.TextStyle;
import net.raphimc.thingl.text.shaping.ShapedTextRun;
import net.raphimc.thingl.text.shaping.impl.HarfBuzzTextShaper;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;

import java.io.IOException;

public class TextRenderingExample extends GLFWApplicationRunner {

    // Instead of creating a new RendererText instance, you can use ThinGL.rendererText() to get the default text renderer.
    private RendererText bitmapTextRenderer = new RendererText(new BitmapTextRenderer());
    private RendererText sdfTextRenderer = new RendererText(new SDFTextRenderer());
    private FontInstance robotoRegular;
    private ShapedTextRun multiColoredText;

    public TextRenderingExample() {
        super(new Configuration().setWindowTitle("ThinGL Example - Text rendering").setExtendedDebugMode(true));
    }

    void main() {
        this.run();
    }

    @Override
    protected void init() {
        super.init();
        try {
            final byte[] fontData = TextRenderingExample.class.getResourceAsStream("/fonts/Roboto-Regular.ttf").readAllBytes();
            this.robotoRegular = new FreeTypeFontFace(fontData).getInstance(32);

            // this.robotoRegular = new StbFontFace(fontData).getInstance(32); // Its also possible to use STB for font rendering, but it has less features than FreeType
            // this.robotoRegular = new AwtFontFace(new Font("Arial", Font.PLAIN, 32)).getInstance(32); // Or use AWT to load system fonts (AWT only work with the BitmapTextRenderer)
        } catch (final IOException e) {
            throw new RuntimeException(e);
        }

        // Example to select a custom charmap to use for resolving unicode characters
        // FreeTypeLibrary.checkError(FreeType.FT_Select_Charmap(font.getFontFace(), FreeType.FT_ENCODING_MS_SYMBOL), "Failed to select charmap");

        // Text run with multiple differently styled segments
        this.multiColoredText = new TextRun(this.robotoRegular, new TextSegment("Multi", Color.RED), new TextSegment("color ", Color.GREEN), new TextSegment("Text", Color.BLUE)).shape();
        // Same as above, but using the add method instead of the constructor
        this.multiColoredText = new TextRun(this.robotoRegular)
                .add(new TextSegment("Multi", Color.RED))
                .add(new TextSegment("color ", Color.GREEN))
                .add(new TextSegment("Text", Color.BLUE)).shape();

        // Optionally you can use HarfBuzz for better text shaping (Complex scripts, ligatures, kerning, ...)
        TextRun.fromString(this.robotoRegular, "text here").shape(HarfBuzzTextShaper.INSTANCE);
    }

    @Override
    protected void render(final Matrix4fStack positionMatrix) {
        positionMatrix.pushMatrix();
        { // Multi color text
            positionMatrix.translate(ThinGL.windowInterface().getFramebufferWidth() / 1.5F, 10, 0);
            this.sdfTextRenderer.textRun(positionMatrix, this.multiColoredText, 0, 0);
        }
        { // Text outline
            positionMatrix.translate(0, this.robotoRegular.getHeight(), 0);
            this.sdfTextRenderer.string(positionMatrix, this.robotoRegular, "Outlined Text", new TextStyle(Color.WHITE, 0, Color.RED), 0, 0);
        }
        { // Bold text
            positionMatrix.translate(0, this.robotoRegular.getHeight(), 0);
            this.sdfTextRenderer.string(positionMatrix, this.robotoRegular, "Bold Text", new TextStyle(Color.WHITE, TextStyle.BOLD_BIT), 0, 0);
        }
        { // Shadowed text
            positionMatrix.translate(0, this.robotoRegular.getHeight(), 0);
            this.sdfTextRenderer.string(positionMatrix, this.robotoRegular, "Shadowed Text", new TextStyle(Color.WHITE, TextStyle.SHADOW_BIT), 0, 0);
        }
        { // Italic text
            positionMatrix.translate(0, this.robotoRegular.getHeight(), 0);
            this.sdfTextRenderer.string(positionMatrix, this.robotoRegular, "Italic Text", new TextStyle(Color.WHITE, TextStyle.ITALIC_BIT), 0, 0);
        }
        { // Underline text
            positionMatrix.translate(0, this.robotoRegular.getHeight(), 0);
            this.sdfTextRenderer.string(positionMatrix, this.robotoRegular, "Underlined Text", new TextStyle(Color.WHITE, TextStyle.UNDERLINE_BIT), 0, 0);
        }
        { // Strikethrough text
            positionMatrix.translate(0, this.robotoRegular.getHeight(), 0);
            this.sdfTextRenderer.string(positionMatrix, this.robotoRegular, "Strikethrough Text", new TextStyle(Color.WHITE, TextStyle.STRIKETHROUGH_BIT), 0, 0);
        }
        { // Multiple styles text
            positionMatrix.translate(0, this.robotoRegular.getHeight(), 0);
            this.sdfTextRenderer.string(positionMatrix, this.robotoRegular, "Multiple Styles", new TextStyle(Color.WHITE, TextStyle.SHADOW_BIT | TextStyle.BOLD_BIT | TextStyle.ITALIC_BIT, Color.BLUE), 0, 0);
        }
        { // Markup text
            positionMatrix.translate(0, this.robotoRegular.getHeight(), 0);
            this.sdfTextRenderer.markupString(positionMatrix, this.robotoRegular, "<color rgb=#FF0000><u>Mark<i>up</i></u></color> <color value=blue><b>Text</b></color>", 0, 0);
        }
        positionMatrix.popMatrix();

        { // Bitmap text renderer
            positionMatrix.pushMatrix();
            this.animatedScale(positionMatrix);
            this.bitmapTextRenderer.string(positionMatrix, this.robotoRegular, "Bitmap Text", TextStyle.WHITE, 0, 0);
            positionMatrix.popMatrix();
        }

        positionMatrix.translate(0, ThinGL.windowInterface().getFramebufferHeight() / 2F, 0);

        { // SDF text renderer
            positionMatrix.pushMatrix();
            this.animatedScale(positionMatrix);
            this.sdfTextRenderer.string(positionMatrix, this.robotoRegular, "SDF Text!", TextStyle.WHITE, 0, 0);
            positionMatrix.popMatrix();
        }
    }

    private void animatedScale(final Matrix4f positionMatrix) {
        final float elapsedTime = (System.currentTimeMillis() % 20000) / 10000F;
        final float scale = 0.5F + 4.5F * Math.abs((float) Math.sin(Math.PI * elapsedTime));
        positionMatrix.scaleXY(scale, scale);
    }

}
