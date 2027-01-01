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
package net.raphimc.thingl.gl.program.post;

import net.raphimc.thingl.ThinGL;
import net.raphimc.thingl.gl.framebuffer.impl.TextureFramebuffer;
import net.raphimc.thingl.gl.program.PostProcessingProgram;
import net.raphimc.thingl.gl.resource.shader.Shader;
import net.raphimc.thingl.gl.wrapper.Blending;
import net.raphimc.thingl.util.RenderMathUtil;
import org.joml.Matrix4fc;
import org.lwjgl.opengl.GL11C;

public abstract class AuxInputPostProcessingProgram extends PostProcessingProgram {

    protected TextureFramebuffer inputFramebuffer;

    public AuxInputPostProcessingProgram(final Shader vertexShader, final Shader fragmentShader) {
        super(vertexShader, fragmentShader);
    }

    public void bindInput() {
        if (this.inputFramebuffer == null) {
            this.inputFramebuffer = ThinGL.framebufferPool().borrowFramebuffer(GL11C.GL_LINEAR);
        }
        ThinGL.glStateStack().push();
        ThinGL.glStateStack().disable(GL11C.GL_DEPTH_TEST);
        ThinGL.glStateStack().disable(GL11C.GL_STENCIL_TEST);
        ThinGL.glStateStack().pushBlendFunc();
        Blending.alphaWithAdditiveAlphaBlending();
        ThinGL.glStateStack().pushFramebuffer();
        this.inputFramebuffer.bind();
    }

    public void unbindInput() {
        ThinGL.glStateStack().popFramebuffer();
        ThinGL.glStateStack().popBlendFunc();
        ThinGL.glStateStack().pop();
    }

    public void renderInput() {
        this.renderInput(RenderMathUtil.getIdentityMatrix());
    }

    public void renderInput(final Matrix4fc positionMatrix) {
        ThinGL.glStateStack().pushBlendFunc();
        Blending.premultipliedAlphaBlending();
        this.inputFramebuffer.render(positionMatrix, 0, 0, this.inputFramebuffer.getWidth(), this.inputFramebuffer.getHeight());
        ThinGL.glStateStack().popBlendFunc();
    }

    public void clearInput() {
        if (this.inputFramebuffer != null) {
            ThinGL.framebufferPool().returnFramebuffer(this.inputFramebuffer);
            this.inputFramebuffer = null;
        }
    }

    @Override
    public void bind() {
        super.bind();
        this.setUniformSampler("u_Input", this.inputFramebuffer);
    }

    @Override
    protected void prepareAndRenderInternal(final float xtl, final float ytl, final float xbr, final float ybr) {
        ThinGL.glStateStack().pushViewport();
        this.inputFramebuffer.configureViewport();
        super.prepareAndRenderInternal(xtl, ytl, xbr, ybr);
        ThinGL.glStateStack().popViewport();
    }

}
