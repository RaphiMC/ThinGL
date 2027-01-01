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
package net.raphimc.thingl.gl.wrapper;

import net.raphimc.thingl.ThinGL;
import org.lwjgl.opengl.GL11C;

import java.util.Stack;

public class StencilStack {

    private static final int[] STENCIL_CLEAR_VALUE = {0};

    private final Stack<Mode> stack = new Stack<>();

    public StencilStack() {
        ThinGL.get().addFrameFinishedCallback(() -> {
            if (!this.stack.isEmpty()) {
                ThinGL.LOGGER.warn("StencilStack was not empty at the end of the frame!");
                while (!this.stack.isEmpty()) {
                    this.pop();
                }
            }
        });
    }

    public void push(final Mode mode) {
        if (this.stack.isEmpty()) {
            this.clear();
            ThinGL.glStateStack().push();
            ThinGL.glStateStack().enable(GL11C.GL_STENCIL_TEST);
            ThinGL.glStateStack().pushColorMask();
        }
        ThinGL.glStateManager().setColorMask(false, false, false, false);
        this.stack.push(mode).begin(this.stack.size());
    }

    public void set() {
        ThinGL.glStateManager().setColorMask(true, true, true, true);
        this.stack.peek().end(this.stack.size());
    }

    public void pop() {
        this.stack.pop();
        if (this.stack.isEmpty()) {
            ThinGL.glStateStack().popColorMask();
            ThinGL.glStateStack().pop();
            this.clear();
        } else {
            this.set();
        }
    }

    private void clear() {
        ThinGL.glBackend().clearBufferiv(GL11C.GL_STENCIL, 0, STENCIL_CLEAR_VALUE);
    }

    public enum Mode {
        EQUAL_INTERSECTION {
            @Override
            protected void begin(final int stackSize) {
                ThinGL.glBackend().stencilFunc(GL11C.GL_EQUAL, stackSize - 1, 0xFF);
                ThinGL.glBackend().stencilOp(GL11C.GL_KEEP, GL11C.GL_KEEP, GL11C.GL_INCR);
            }

            @Override
            protected void end(final int stackSize) {
                ThinGL.glBackend().stencilFunc(GL11C.GL_LEQUAL, stackSize, 0xFF);
                ThinGL.glBackend().stencilOp(GL11C.GL_KEEP, GL11C.GL_KEEP, GL11C.GL_KEEP);
            }
        },
        NOT_EQUAL {
            @Override
            protected void begin(final int stackSize) {
                ThinGL.glBackend().stencilFunc(GL11C.GL_ALWAYS, 1, 0xFF);
                ThinGL.glBackend().stencilOp(GL11C.GL_REPLACE, GL11C.GL_REPLACE, GL11C.GL_REPLACE);
            }

            @Override
            protected void end(final int stackSize) {
                ThinGL.glBackend().stencilFunc(GL11C.GL_EQUAL, 0, 0xFF);
                ThinGL.glBackend().stencilOp(GL11C.GL_KEEP, GL11C.GL_KEEP, GL11C.GL_KEEP);
            }
        },
        OVERLAP {
            @Override
            protected void begin(final int stackSize) {
                ThinGL.glBackend().stencilFunc(GL11C.GL_NEVER, 0, 0xFF);
                ThinGL.glBackend().stencilOp(GL11C.GL_INCR, GL11C.GL_INCR, GL11C.GL_INCR);
            }

            @Override
            protected void end(final int stackSize) {
                ThinGL.glBackend().stencilFunc(GL11C.GL_LEQUAL, stackSize + 1, 0xFF);
                ThinGL.glBackend().stencilOp(GL11C.GL_KEEP, GL11C.GL_KEEP, GL11C.GL_KEEP);
            }
        };

        protected abstract void begin(final int stackSize);

        protected abstract void end(final int stackSize);
    }

}
