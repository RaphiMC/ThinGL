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
import net.raphimc.thingl.gl.resource.image.texture.impl.Texture2D;
import net.raphimc.thingl.implementation.application.GLFWApplicationRunner;
import org.joml.Matrix4fStack;

import java.io.IOException;

public class BlurExample extends GLFWApplicationRunner {

    private Texture2D texture;

    public BlurExample() {
        super(new Configuration().setWindowTitle("ThinGL Example - Blur").setExtendedDebugMode(true));
    }

    void main() {
        this.run();
    }

    @Override
    protected void init() {
        super.init();
        try {
            final byte[] imageBytes = BlurExample.class.getResourceAsStream("/images/triangles-1430105_640.png").readAllBytes();
            this.texture = Texture2D.fromImage(imageBytes);
        } catch (final IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    protected void render(final Matrix4fStack positionMatrix) {
        ThinGL.renderer2D().texture(positionMatrix, this.texture, 50, 50);

        final float x = (System.currentTimeMillis() % 5000) / 5000F * (this.texture.getWidth() * 1.25F);
        ThinGL.programs().getGaussianBlur().bindInput();
        ThinGL.renderer2D().filledCircle(positionMatrix, x, 200, 75, Color.RED);
        ThinGL.programs().getGaussianBlur().unbindInput();
        ThinGL.programs().getGaussianBlur().configureParameters(10); // Configure the blur radius
        ThinGL.programs().getGaussianBlur().render(50, 50, 50 + this.texture.getWidth(), 50 + this.texture.getHeight());
        ThinGL.programs().getGaussianBlur().clearInput();
    }

}
