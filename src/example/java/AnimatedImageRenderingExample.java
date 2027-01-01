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

import net.raphimc.thingl.ThinGL;
import net.raphimc.thingl.gl.texture.animated.SequencedTexture;
import net.raphimc.thingl.implementation.application.GLFWApplicationRunner;
import net.raphimc.thingl.resource.image.animated.impl.AwtGifImage;
import org.joml.Matrix4fStack;

import java.io.IOException;

public class AnimatedImageRenderingExample extends GLFWApplicationRunner {

    private SequencedTexture texture;
    private long startTime;

    public AnimatedImageRenderingExample() {
        super(new Configuration().setWindowTitle("ThinGL Example - Animated Image rendering").setExtendedDebugMode(true));
    }

    void main() {
        this.run();
    }

    @Override
    protected void init() {
        super.init();
        try {
            final byte[] imageBytes = AnimatedImageRenderingExample.class.getResourceAsStream("/images/hand.gif").readAllBytes();
            this.texture = new SequencedTexture(new AwtGifImage(imageBytes));
            // this.texture = new SequencedTexture(new GifImage(imageBytes)); // Alternative method which uses a library. This is faster than using AWT
            // this.texture = new SequencedTexture(new AwtWebpImage(imageBytes)); // WebP is also supported, but requires a library
            this.startTime = System.currentTimeMillis();
        } catch (final IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    protected void render(final Matrix4fStack positionMatrix) {
        final int time = (int) (System.currentTimeMillis() - this.startTime);
        ThinGL.renderer2D().textureArrayLayer(positionMatrix, this.texture, this.texture.getFrameIndex(time), 50, 50);
    }

}
