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

import it.unimi.dsi.fastutil.booleans.BooleanArrayList;
import it.unimi.dsi.fastutil.booleans.BooleanStack;
import it.unimi.dsi.fastutil.ints.Int2BooleanMap;
import it.unimi.dsi.fastutil.ints.Int2BooleanOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntStack;
import net.raphimc.thingl.ThinGL;
import net.raphimc.thingl.gl.resource.framebuffer.Framebuffer;

import java.util.Stack;

public class GLStateStack {

    private final Stack<Int2BooleanMap> capabilitiesStack = new Stack<>();
    private final Stack<GLStateManager.BlendFunc> blendFuncStack = new Stack<>();
    private final IntStack depthFuncStack = new IntArrayList();
    private final Stack<GLStateManager.BlendEquation> blendEquationStack = new Stack<>();
    private final Stack<GLStateManager.ColorMask> colorMaskStack = new Stack<>();
    private final BooleanStack depthMaskStack = new BooleanArrayList();
    private final Stack<GLStateManager.StencilMask> stencilMaskStack = new Stack<>();
    private final Stack<GLStateManager.Scissor> scissorStack = new Stack<>();
    private final Stack<GLStateManager.Viewport> viewportStack = new Stack<>();
    private final IntStack cullFaceStack = new IntArrayList();
    private final IntStack frontFaceStack = new IntArrayList();
    private final IntStack logicOpStack = new IntArrayList();
    private final Stack<GLStateManager.PolygonOffset> polygonOffsetStack = new Stack<>();
    private final Stack<Int2IntMap> pixelStoresStack = new Stack<>();
    private final Stack<Framebuffer> framebufferStack = new Stack<>();
    private final IntStack programStack = new IntArrayList();
    private final IntStack vertexArrayStack = new IntArrayList();

    public GLStateStack() {
        ThinGL.get().addFrameFinishedCallback(() -> {
            if (!this.capabilitiesStack.isEmpty()) {
                ThinGL.LOGGER.warn("GLStateStack capabilities stack was not empty at the end of the frame!");
                while (!this.capabilitiesStack.isEmpty()) {
                    this.pop();
                }
            }
            if (!this.blendFuncStack.isEmpty()) {
                ThinGL.LOGGER.warn("GLStateStack blend func stack was not empty at the end of the frame!");
                while (!this.blendFuncStack.isEmpty()) {
                    this.popBlendFunc();
                }
            }
            if (!this.depthFuncStack.isEmpty()) {
                ThinGL.LOGGER.warn("GLStateStack depth func stack was not empty at the end of the frame!");
                while (!this.depthFuncStack.isEmpty()) {
                    this.popDepthFunc();
                }
            }
            if (!this.blendEquationStack.isEmpty()) {
                ThinGL.LOGGER.warn("GLStateStack blend equation stack was not empty at the end of the frame!");
                while (!this.blendEquationStack.isEmpty()) {
                    this.popBlendEquation();
                }
            }
            if (!this.colorMaskStack.isEmpty()) {
                ThinGL.LOGGER.warn("GLStateStack color mask stack was not empty at the end of the frame!");
                while (!this.colorMaskStack.isEmpty()) {
                    this.popColorMask();
                }
            }
            if (!this.depthMaskStack.isEmpty()) {
                ThinGL.LOGGER.warn("GLStateStack depth mask stack was not empty at the end of the frame!");
                while (!this.depthMaskStack.isEmpty()) {
                    this.popDepthMask();
                }
            }
            if (!this.stencilMaskStack.isEmpty()) {
                ThinGL.LOGGER.warn("GLStateStack stencil mask stack was not empty at the end of the frame!");
                while (!this.stencilMaskStack.isEmpty()) {
                    this.popStencilMask();
                }
            }
            if (!this.scissorStack.isEmpty()) {
                ThinGL.LOGGER.warn("GLStateStack scissor stack was not empty at the end of the frame!");
                while (!this.scissorStack.isEmpty()) {
                    this.popScissor();
                }
            }
            if (!this.viewportStack.isEmpty()) {
                ThinGL.LOGGER.warn("GLStateStack viewport stack was not empty at the end of the frame!");
                while (!this.viewportStack.isEmpty()) {
                    this.popViewport();
                }
            }
            if (!this.cullFaceStack.isEmpty()) {
                ThinGL.LOGGER.warn("GLStateStack cull face stack was not empty at the end of the frame!");
                while (!this.cullFaceStack.isEmpty()) {
                    this.popCullFace();
                }
            }
            if (!this.frontFaceStack.isEmpty()) {
                ThinGL.LOGGER.warn("GLStateStack front face stack was not empty at the end of the frame!");
                while (!this.frontFaceStack.isEmpty()) {
                    this.popFrontFace();
                }
            }
            if (!this.logicOpStack.isEmpty()) {
                ThinGL.LOGGER.warn("GLStateStack logic op stack was not empty at the end of the frame!");
                while (!this.logicOpStack.isEmpty()) {
                    this.popLogicOp();
                }
            }
            if (!this.polygonOffsetStack.isEmpty()) {
                ThinGL.LOGGER.warn("GLStateStack polygon offset stack was not empty at the end of the frame!");
                while (!this.polygonOffsetStack.isEmpty()) {
                    this.popPolygonOffset();
                }
            }
            if (!this.pixelStoresStack.isEmpty()) {
                ThinGL.LOGGER.warn("GLStateStack pixel stores stack was not empty at the end of the frame!");
                while (!this.pixelStoresStack.isEmpty()) {
                    this.popPixelStore();
                }
            }
            if (!this.framebufferStack.isEmpty()) {
                ThinGL.LOGGER.warn("GLStateStack framebuffer stack was not empty at the end of the frame!");
                while (!this.framebufferStack.isEmpty()) {
                    this.popFramebuffer();
                }
            }
            if (!this.programStack.isEmpty()) {
                ThinGL.LOGGER.warn("GLStateStack program stack was not empty at the end of the frame!");
                while (!this.programStack.isEmpty()) {
                    this.popProgram();
                }
            }
            if (!this.vertexArrayStack.isEmpty()) {
                ThinGL.LOGGER.warn("GLStateStack vertex array stack was not empty at the end of the frame!");
                while (!this.vertexArrayStack.isEmpty()) {
                    this.popVertexArray();
                }
            }
        });
    }

    public void push() {
        this.capabilitiesStack.push(new Int2BooleanOpenHashMap(6));
    }

    public void enable(final int capability) {
        this.set(capability, true);
    }

    public void disable(final int capability) {
        this.set(capability, false);
    }

    private void set(final int capability, final boolean state) {
        final boolean currentState = ThinGL.glStateManager().getCapability(capability);
        if (currentState != state) {
            this.capabilitiesStack.peek().put(capability, currentState);
            ThinGL.glStateManager().setCapability(capability, state);
        }
    }

    public void pop() {
        final Int2BooleanMap capabilities = this.capabilitiesStack.pop();
        for (Int2BooleanMap.Entry entry : capabilities.int2BooleanEntrySet()) {
            ThinGL.glStateManager().setCapability(entry.getIntKey(), entry.getBooleanValue());
        }
    }

    public void pushBlendFunc() {
        this.blendFuncStack.push(ThinGL.glStateManager().getBlendFunc());
    }

    public void popBlendFunc() {
        ThinGL.glStateManager().setBlendFunc(this.blendFuncStack.pop());
    }

    public void pushDepthFunc() {
        this.depthFuncStack.push(ThinGL.glStateManager().getDepthFunc());
    }

    public void popDepthFunc() {
        ThinGL.glStateManager().setDepthFunc(this.depthFuncStack.popInt());
    }

    public void pushBlendEquation() {
        this.blendEquationStack.push(ThinGL.glStateManager().getBlendEquation());
    }

    public void popBlendEquation() {
        ThinGL.glStateManager().setBlendEquation(this.blendEquationStack.pop());
    }

    public void pushColorMask() {
        this.colorMaskStack.push(ThinGL.glStateManager().getColorMask());
    }

    public void popColorMask() {
        ThinGL.glStateManager().setColorMask(this.colorMaskStack.pop());
    }

    public void pushDepthMask() {
        this.depthMaskStack.push(ThinGL.glStateManager().getDepthMask());
    }

    public void popDepthMask() {
        ThinGL.glStateManager().setDepthMask(this.depthMaskStack.popBoolean());
    }

    public void pushStencilMask() {
        this.stencilMaskStack.push(ThinGL.glStateManager().getStencilMask());
    }

    public void popStencilMask() {
        ThinGL.glStateManager().setStencilMask(this.stencilMaskStack.pop());
    }

    public void pushScissor() {
        this.scissorStack.push(ThinGL.glStateManager().getScissor());
    }

    public void popScissor() {
        ThinGL.glStateManager().setScissor(this.scissorStack.pop());
    }

    public void pushViewport() {
        this.viewportStack.push(ThinGL.glStateManager().getViewport());
    }

    public void popViewport() {
        ThinGL.glStateManager().setViewport(this.viewportStack.pop());
    }

    public void pushCullFace() {
        this.cullFaceStack.push(ThinGL.glStateManager().getCullFace());
    }

    public void popCullFace() {
        ThinGL.glStateManager().setCullFace(this.cullFaceStack.popInt());
    }

    public void pushFrontFace() {
        this.frontFaceStack.push(ThinGL.glStateManager().getFrontFace());
    }

    public void popFrontFace() {
        ThinGL.glStateManager().setFrontFace(this.frontFaceStack.popInt());
    }

    public void pushLogicOp() {
        this.logicOpStack.push(ThinGL.glStateManager().getLogicOp());
    }

    public void popLogicOp() {
        ThinGL.glStateManager().setLogicOp(this.logicOpStack.popInt());
    }

    public void pushPolygonOffset() {
        this.polygonOffsetStack.push(ThinGL.glStateManager().getPolygonOffset());
    }

    public void popPolygonOffset() {
        ThinGL.glStateManager().setPolygonOffset(this.polygonOffsetStack.pop());
    }

    public void pushPixelStore() {
        this.pixelStoresStack.push(new Int2IntOpenHashMap(6));
    }

    public void pixelStore(final int parameter, final int value) {
        final int currentValue = ThinGL.glStateManager().getPixelStore(parameter);
        if (currentValue != value) {
            this.pixelStoresStack.peek().put(parameter, currentValue);
            ThinGL.glStateManager().setPixelStore(parameter, value);
        }
    }

    public void popPixelStore() {
        final Int2IntMap pixelStores = this.pixelStoresStack.pop();
        for (Int2IntMap.Entry entry : pixelStores.int2IntEntrySet()) {
            ThinGL.glStateManager().setPixelStore(entry.getIntKey(), entry.getIntValue());
        }
    }

    public void pushFramebuffer() {
        this.framebufferStack.push(ThinGL.glStateManager().getDrawFramebuffer());
    }

    public void popFramebuffer() {
        final Framebuffer framebuffer = this.framebufferStack.pop();
        if (framebuffer.isAllocated()) {
            framebuffer.bind();
        } else {
            throw new IllegalStateException("Framebuffer is no longer available");
        }
    }

    public void pushProgram() {
        this.programStack.push(ThinGL.glStateManager().getProgram());
    }

    public void popProgram() {
        ThinGL.glStateManager().setProgram(this.programStack.popInt());
    }

    public void pushVertexArray() {
        this.vertexArrayStack.push(ThinGL.glStateManager().getVertexArray());
    }

    public void popVertexArray() {
        ThinGL.glStateManager().setVertexArray(this.vertexArrayStack.popInt());
    }

}
