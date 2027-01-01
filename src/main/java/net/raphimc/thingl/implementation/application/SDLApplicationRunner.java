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
package net.raphimc.thingl.implementation.application;

import net.raphimc.thingl.implementation.util.sdl.SdlException;
import net.raphimc.thingl.implementation.util.sdl.SdlLogOutputFunctionImpl;
import net.raphimc.thingl.implementation.window.SDLWindowInterface;
import org.lwjgl.sdl.SDLEvents;
import org.lwjgl.sdl.SDLInit;
import org.lwjgl.sdl.SDLLog;
import org.lwjgl.sdl.SDLProperties;
import org.lwjgl.sdl.SDLVideo;
import org.lwjgl.sdl.SDL_Event;
import org.lwjgl.sdl.SDL_LogOutputFunction;
import org.lwjgl.system.MemoryStack;

public abstract class SDLApplicationRunner extends ApplicationRunner {

    private SDL_LogOutputFunction logOutputFunction;
    protected long window;
    protected int windowId;
    protected long glContext;

    public SDLApplicationRunner(final Configuration configuration) {
        super(configuration);
    }

    @Override
    protected void launchWindowSystem() {
        this.initSDL();
        this.setGLAttributes();
        this.createWindow();
    }

    protected void initSDL() {
        this.logOutputFunction = new SdlLogOutputFunctionImpl();
        SDLLog.SDL_SetLogOutputFunction(this.logOutputFunction, 0L);
        SDLLog.SDL_SetLogPriorities(SDLLog.SDL_LOG_PRIORITY_WARN);
        SdlException.check(SDLInit.SDL_Init(SDLInit.SDL_INIT_VIDEO | SDLInit.SDL_INIT_EVENTS), "Failed to initialize SDL");
    }

    protected void createWindow() {
        final int properties = SdlException.check(SDLProperties.SDL_CreateProperties(), "Failed to create SDL properties");
        try {
            this.setWindowProperties(properties);
            this.window = SdlException.check(SDLVideo.SDL_CreateWindowWithProperties(properties), "Failed to create window");
            this.windowId = SdlException.check(SDLVideo.SDL_GetWindowID(this.window), "Failed to get window id");
        } finally {
            SDLProperties.SDL_DestroyProperties(properties);
        }
        this.windowInterface = new SDLWindowInterface(this.window);
    }

    protected void setGLAttributes() {
        SdlException.check(SDLVideo.SDL_GL_SetAttribute(SDLVideo.SDL_GL_CONTEXT_MAJOR_VERSION, this.configuration.getOpenGLMajorVersion()));
        SdlException.check(SDLVideo.SDL_GL_SetAttribute(SDLVideo.SDL_GL_CONTEXT_MINOR_VERSION, this.configuration.getOpenGLMinorVersion()));
        SdlException.check(SDLVideo.SDL_GL_SetAttribute(SDLVideo.SDL_GL_CONTEXT_PROFILE_MASK, SDLVideo.SDL_GL_CONTEXT_PROFILE_CORE));
        SdlException.check(SDLVideo.SDL_GL_SetAttribute(SDLVideo.SDL_GL_CONTEXT_FLAGS, SDLVideo.SDL_GL_CONTEXT_FORWARD_COMPATIBLE_FLAG));
    }

    protected void setWindowProperties(final int properties) {
        SdlException.check(SDLProperties.SDL_SetBooleanProperty(properties, SDLVideo.SDL_PROP_WINDOW_CREATE_OPENGL_BOOLEAN, true));
        SdlException.check(SDLProperties.SDL_SetBooleanProperty(properties, SDLVideo.SDL_PROP_WINDOW_CREATE_RESIZABLE_BOOLEAN, true));
        SdlException.check(SDLProperties.SDL_SetBooleanProperty(properties, SDLVideo.SDL_PROP_WINDOW_CREATE_HIGH_PIXEL_DENSITY_BOOLEAN, true));
        SdlException.check(SDLProperties.SDL_SetStringProperty(properties, SDLVideo.SDL_PROP_WINDOW_CREATE_TITLE_STRING, this.configuration.getWindowTitle()));
        SdlException.check(SDLProperties.SDL_SetNumberProperty(properties, SDLVideo.SDL_PROP_WINDOW_CREATE_WIDTH_NUMBER, this.configuration.getWindowWidth()));
        SdlException.check(SDLProperties.SDL_SetNumberProperty(properties, SDLVideo.SDL_PROP_WINDOW_CREATE_HEIGHT_NUMBER, this.configuration.getWindowHeight()));
        if (this.configuration.isWindowCentered()) {
            SdlException.check(SDLProperties.SDL_SetNumberProperty(properties, SDLVideo.SDL_PROP_WINDOW_CREATE_X_NUMBER, SDLVideo.SDL_WINDOWPOS_CENTERED));
            SdlException.check(SDLProperties.SDL_SetNumberProperty(properties, SDLVideo.SDL_PROP_WINDOW_CREATE_Y_NUMBER, SDLVideo.SDL_WINDOWPOS_CENTERED));
        }
    }

    @Override
    protected void configureGLContext() {
        this.glContext = SdlException.check(SDLVideo.SDL_GL_CreateContext(this.window), "Failed to create OpenGL context");
        SdlException.check(SDLVideo.SDL_GL_SetSwapInterval(this.configuration.shouldUseVSync() ? 1 : 0), "Failed to set swap interval");
    }

    @Override
    protected void pollWindowEvents() {
        try (MemoryStack memoryStack = MemoryStack.stackPush()) {
            final SDL_Event event = SDL_Event.calloc(memoryStack);
            while (SDLEvents.SDL_PollEvent(event)) {
                this.handleWindowEvent(event);
            }
        }
    }

    protected void handleWindowEvent(final SDL_Event event) {
        if (event.type() == SDLEvents.SDL_EVENT_WINDOW_CLOSE_REQUESTED && event.window().windowID() == this.windowId) {
            this.close(false);
        }
    }

    @Override
    protected void swapWindowBuffers() {
        SdlException.check(SDLVideo.SDL_GL_SwapWindow(this.window), "Failed to swap buffers");
    }

    @Override
    protected void freeWindowSystem() {
        this.freeWindow();
        this.freeSDL();
    }

    protected void freeWindow() {
        if (this.windowInterface != null) {
            this.windowInterface.free();
            this.windowInterface = null;
        }
        if (this.glContext != 0L) {
            SDLVideo.SDL_GL_DestroyContext(this.glContext);
            this.glContext = 0L;
        }
        if (this.window != 0L) {
            SDLVideo.SDL_DestroyWindow(this.window);
            this.window = 0L;
        }
    }

    protected void freeSDL() {
        SDLInit.SDL_Quit();
        SDLLog.nSDL_SetLogOutputFunction(SDLLog.SDL_GetDefaultLogOutputFunction(), 0L);
        if (this.logOutputFunction != null) {
            this.logOutputFunction.free();
            this.logOutputFunction = null;
        }
    }

}
