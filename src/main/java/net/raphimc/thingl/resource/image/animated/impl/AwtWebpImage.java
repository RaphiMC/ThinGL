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
package net.raphimc.thingl.resource.image.animated.impl;

import com.twelvemonkeys.imageio.plugins.webp.WebPImageReaderSpi;
import net.raphimc.thingl.implementation.Capabilities;
import net.raphimc.thingl.resource.image.animated.AnimatedImage;
import net.raphimc.thingl.resource.image.impl.AwtByteImage2D;
import net.raphimc.thingl.resource.image.impl.ByteImage2D;
import net.raphimc.thingl.util.ReflectionUtil;
import org.lwjgl.opengl.GL12C;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.function.Function;

public class AwtWebpImage extends AnimatedImage {

    static {
        Capabilities.assertTwelveMonkeysWebpReaderAvailable();
    }

    private final InputStream imageStream;
    private final ImageInputStream imageInputStream;
    private final ImageReader webpReader;
    private final List<?> frames;
    private final Function<Object, Object> frameBoundsGetter;
    private final Function<Object, Object> frameDurationGetter;
    private final Function<Object, Object> frameBlendGetter;
    private final Function<Object, Object> frameDisposeGetter;
    private final ByteImage2D compositeImage;
    private int currentFrameIndex = -1;

    public AwtWebpImage(final byte[] imageBytes) throws IOException {
        this(new ByteArrayInputStream(imageBytes));
    }

    public AwtWebpImage(final InputStream imageStream) throws IOException {
        this.imageStream = imageStream;
        final ImageInputStream imageInputStream = this.imageInputStream = ImageIO.createImageInputStream(imageStream);
        final ImageReader webpReader = this.webpReader = new WebPImageReaderSpi().createReaderInstance();
        webpReader.setInput(imageInputStream);
        webpReader.getNumImages(false); // Force read the header
        final Object header = ReflectionUtil.createGetter("com.twelvemonkeys.imageio.plugins.webp.WebPImageReader", "header").apply(webpReader);
        final int width = (int) ReflectionUtil.createGetter("com.twelvemonkeys.imageio.plugins.webp.VP8xChunk", "width").apply(header);
        final int height = (int) ReflectionUtil.createGetter("com.twelvemonkeys.imageio.plugins.webp.VP8xChunk", "height").apply(header);
        final boolean isAnimated = (boolean) ReflectionUtil.createGetter("com.twelvemonkeys.imageio.plugins.webp.VP8xChunk", "containsANIM").apply(header);
        if (!isAnimated) {
            throw new UnsupportedOperationException("WebP image is not animated");
        }
        super(width, height, webpReader.getNumImages(true), GL12C.GL_BGRA);
        this.frames = (List<?>) ReflectionUtil.createGetter("com.twelvemonkeys.imageio.plugins.webp.WebPImageReader", "frames").apply(this.webpReader);
        this.frameBoundsGetter = ReflectionUtil.createGetter("com.twelvemonkeys.imageio.plugins.webp.AnimationFrame", "bounds");
        this.frameDurationGetter = ReflectionUtil.createGetter("com.twelvemonkeys.imageio.plugins.webp.AnimationFrame", "duration");
        this.frameBlendGetter = ReflectionUtil.createGetter("com.twelvemonkeys.imageio.plugins.webp.AnimationFrame", "blend");
        this.frameDisposeGetter = ReflectionUtil.createGetter("com.twelvemonkeys.imageio.plugins.webp.AnimationFrame", "dispose");
        this.compositeImage = new ByteImage2D(this.getWidth(), this.getHeight(), GL12C.GL_BGRA);
        this.compositeImage.clear();
    }

    @Override
    public int loadNextFrame() {
        this.currentFrameIndex++;

        try {
            final BufferedImage frame = this.webpReader.read(this.currentFrameIndex);
            final Object animationFrame = this.frames.get(this.currentFrameIndex);
            final Rectangle bounds = (Rectangle) this.frameBoundsGetter.apply(animationFrame);
            final int duration = (int) this.frameDurationGetter.apply(animationFrame);
            final boolean blend = (boolean) this.frameBlendGetter.apply(animationFrame);
            final boolean dispose = (boolean) this.frameDisposeGetter.apply(animationFrame);

            this.compositeImage.getPixels().copyTo(this.getPixels());
            final ByteImage2D image = new AwtByteImage2D(frame);
            try {
                this.drawImage(image, bounds.x, bounds.y, blend ? TransparencyMode.ALPHA_BLENDED : TransparencyMode.OPAQUE);
            } finally {
                image.free();
            }
            if (dispose) {
                this.compositeImage.clear(bounds.x, bounds.y, frame.getWidth(), frame.getHeight());
            } else {
                this.getPixels().copyTo(this.compositeImage.getPixels());
            }

            return duration;
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public boolean hasMoreFrames() {
        return this.currentFrameIndex + 1 < this.getFrameCount();
    }

    @Override
    protected void free0() {
        this.compositeImage.free();
        this.webpReader.dispose();
        try {
            this.imageInputStream.close();
        } catch (final IOException _) {
        }
        try {
            this.imageStream.close();
        } catch (final IOException _) {
        }
        super.free0();
    }

}
