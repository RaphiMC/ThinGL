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

import net.raphimc.thingl.implementation.util.glfw.GlfwErrorCallbackImpl;
import net.raphimc.thingl.implementation.window.GLFWWindowInterface;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.glfw.GLFWVidMode;

public abstract class GLFWApplicationRunner extends ApplicationRunner {

    private GLFWErrorCallback errorCallback;
    private GLFWErrorCallback previousErrorCallback;
    protected long window;

    public GLFWApplicationRunner(final Configuration configuration) {
        super(configuration);
    }

    @Override
    protected void launchWindowSystem() {
        this.initGLFW();
        this.setWindowHints();
        this.createWindow();
    }

    protected void initGLFW() {
        this.errorCallback = new GlfwErrorCallbackImpl();
        this.previousErrorCallback = GLFW.glfwSetErrorCallback(this.errorCallback);
        if (!GLFW.glfwInit()) {
            throw new IllegalStateException("Failed to initialize GLFW");
        }
    }

    protected void setWindowHints() {
        GLFW.glfwDefaultWindowHints();
        GLFW.glfwWindowHint(GLFW.GLFW_CLIENT_API, GLFW.GLFW_OPENGL_API);
        GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_CREATION_API, GLFW.GLFW_NATIVE_CONTEXT_API);
        GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MAJOR, this.configuration.getOpenGLMajorVersion());
        GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MINOR, this.configuration.getOpenGLMinorVersion());
        GLFW.glfwWindowHint(GLFW.GLFW_OPENGL_PROFILE, GLFW.GLFW_OPENGL_CORE_PROFILE);
        GLFW.glfwWindowHint(GLFW.GLFW_OPENGL_FORWARD_COMPAT, GLFW.GLFW_TRUE);
    }

    protected void createWindow() {
        this.window = GLFW.glfwCreateWindow(this.configuration.getWindowWidth(), this.configuration.getWindowHeight(), this.configuration.getWindowTitle(), 0L, 0L);
        if (this.window == 0L) {
            if (GLFW.glfwGetError(null) == GLFW.GLFW_VERSION_UNAVAILABLE && this.configuration.getOpenGLMajorVersion() == 4 && this.configuration.getOpenGLMinorVersion() > 1) {
                this.configuration.setOpenGLMinorVersion(this.configuration.getOpenGLMinorVersion() - 1);
                GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MINOR, this.configuration.getOpenGLMinorVersion());
                this.createWindow();
                return;
            }

            throw new RuntimeException("Failed to create window");
        }
        if (this.configuration.isWindowCentered() && GLFW.glfwGetPlatform() != GLFW.GLFW_PLATFORM_WAYLAND) {
            final GLFWVidMode videoMode = GLFW.glfwGetVideoMode(GLFW.glfwGetPrimaryMonitor());
            if (videoMode != null) {
                GLFW.glfwSetWindowPos(this.window, (videoMode.width() - this.configuration.getWindowWidth()) / 2, (videoMode.height() - this.configuration.getWindowHeight()) / 2);
            }
        }
        this.windowInterface = new GLFWWindowInterface(this.window);
    }

    @Override
    protected void configureGLContext() {
        GLFW.glfwMakeContextCurrent(this.window);
        GLFW.glfwSwapInterval(this.configuration.shouldUseVSync() ? 1 : 0);
    }

    @Override
    protected void pollWindowEvents() {
        GLFW.glfwPollEvents();
        if (GLFW.glfwWindowShouldClose(this.window)) {
            this.close(false);
        }
    }

    @Override
    protected void swapWindowBuffers() {
        GLFW.glfwSwapBuffers(this.window);
    }

    @Override
    protected void freeWindowSystem() {
        this.freeWindow();
        this.freeGLFW();
    }

    protected void freeWindow() {
        if (this.windowInterface != null) {
            this.windowInterface.free();
            this.windowInterface = null;
        }
        if (this.window != 0L) {
            GLFW.glfwDestroyWindow(this.window);
            this.window = 0L;
        }
    }

    protected void freeGLFW() {
        GLFW.glfwTerminate();
        final GLFWErrorCallback previousErrorCallback = GLFW.glfwSetErrorCallback(this.previousErrorCallback);
        if (previousErrorCallback != this.errorCallback) {
            GLFW.glfwSetErrorCallback(previousErrorCallback);
        }
        if (this.errorCallback != null) {
            this.errorCallback.free();
            this.errorCallback = null;
        }
    }

}
