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
package net.raphimc.thingl.gl.program.post.impl;

import net.raphimc.thingl.ThinGL;
import net.raphimc.thingl.gl.program.post.MultiPassAuxInputPostProcessingProgram;
import net.raphimc.thingl.gl.resource.shader.Shader;
import net.raphimc.thingl.gl.wrapper.GLStateManager;

public class KawaseBlurProgram extends MultiPassAuxInputPostProcessingProgram {

    public KawaseBlurProgram(final Shader vertexShader, final Shader fragmentShader) {
        super(vertexShader, fragmentShader, 4, true);
    }

    public void configureParameters() {
        this.configureParameters(3F);
    }

    public void configureParameters(final float offset) {
        this.setUniformFloat("u_Offset", offset);
    }

    @Override
    protected void renderInternal(final float xtl, final float ytl, final float xbr, final float ybr) {
        final GLStateManager.Viewport viewport = ThinGL.glStateManager().getViewport();
        if (xtl == 0 && ytl == 0 && xbr == viewport.width() && ybr == viewport.height()) {
            super.renderInternal(xtl, ytl, xbr, ybr);
        } else {
            throw new UnsupportedOperationException("KawaseBlurProgram does not support rendering a sub-rectangle of the framebuffer. Call renderFullscreen instead.");
        }
    }

}
