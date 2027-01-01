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
package net.raphimc.thingl.gl.framebuffer;

import it.unimi.dsi.fastutil.ints.IntIntBiConsumer;
import net.raphimc.thingl.ThinGL;
import net.raphimc.thingl.gl.resource.framebuffer.Framebuffer;
import net.raphimc.thingl.gl.resource.image.ImageStorage;
import org.lwjgl.opengl.GL30C;

import java.util.function.BiFunction;

public abstract class ResizingFramebuffer extends Framebuffer {

    private final BiFunction<Integer, Integer, ImageStorage> colorAttachmentSupplier;
    private final BiFunction<Integer, Integer, ImageStorage> depthAttachmentSupplier;
    private final BiFunction<Integer, Integer, ImageStorage> stencilAttachmentSupplier;
    private final IntIntBiConsumer framebufferResizeCallback = this::resize;

    protected ResizingFramebuffer(final BiFunction<Integer, Integer, ImageStorage> colorAttachmentSupplier) {
        this(colorAttachmentSupplier, null, null);
    }

    protected ResizingFramebuffer(final BiFunction<Integer, Integer, ImageStorage> colorAttachmentSupplier, final BiFunction<Integer, Integer, ImageStorage> depthStencilAttachmentSupplier) {
        this(colorAttachmentSupplier, depthStencilAttachmentSupplier, depthStencilAttachmentSupplier);
    }

    protected ResizingFramebuffer(final BiFunction<Integer, Integer, ImageStorage> colorAttachmentSupplier, final BiFunction<Integer, Integer, ImageStorage> depthAttachmentSupplier, final BiFunction<Integer, Integer, ImageStorage> stencilAttachmentSupplier) {
        this.colorAttachmentSupplier = colorAttachmentSupplier;
        this.depthAttachmentSupplier = depthAttachmentSupplier;
        this.stencilAttachmentSupplier = stencilAttachmentSupplier;
        ThinGL.windowInterface().addRenderThreadFramebufferResizeCallback(this.framebufferResizeCallback);
        this.resize(ThinGL.windowInterface().getFramebufferWidth(), ThinGL.windowInterface().getFramebufferHeight());
    }

    @Override
    protected void free0() {
        ThinGL.windowInterface().removeFramebufferResizeCallback(this.framebufferResizeCallback);
        super.free0();
        this.freeContainingObjects();
    }

    private void resize(final int width, final int height) {
        try {
            this.freeContainingObjects();
            this.setAttachment(GL30C.GL_COLOR_ATTACHMENT0, this.colorAttachmentSupplier.apply(width, height));
            if (this.depthAttachmentSupplier == this.stencilAttachmentSupplier && this.depthAttachmentSupplier != null) {
                this.setAttachment(GL30C.GL_DEPTH_STENCIL_ATTACHMENT, this.depthAttachmentSupplier.apply(width, height));
            } else {
                if (this.depthAttachmentSupplier != null) {
                    this.setAttachment(GL30C.GL_DEPTH_ATTACHMENT, this.depthAttachmentSupplier.apply(width, height));
                }
                if (this.stencilAttachmentSupplier != null) {
                    this.setAttachment(GL30C.GL_STENCIL_ATTACHMENT, this.stencilAttachmentSupplier.apply(width, height));
                }
            }
            this.checkStatus();
            this.clear();
        } catch (final Throwable e) {
            this.freeFully();
            throw e;
        }
    }

}
