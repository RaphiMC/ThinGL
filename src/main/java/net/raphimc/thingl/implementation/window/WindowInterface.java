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
package net.raphimc.thingl.implementation.window;

import it.unimi.dsi.fastutil.ints.IntIntBiConsumer;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceMap;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;
import net.lenni0451.commons.threading.ThreadUtils;
import net.raphimc.thingl.ThinGL;
import net.raphimc.thingl.util.TimerHack;

import java.util.ArrayList;
import java.util.List;

public abstract class WindowInterface {

    private final Thread windowThread;
    private final List<IntIntBiConsumer> framebufferResizeCallbacks = new ArrayList<>();
    private final Reference2ReferenceMap<IntIntBiConsumer, IntIntBiConsumer> renderThreadFramebufferResizeCallbacksMap = new Reference2ReferenceOpenHashMap<>();
    private final List<Runnable> actions = new ArrayList<>();
    private int framebufferWidth;
    private int framebufferHeight;

    public WindowInterface() {
        this.windowThread = Thread.currentThread();
        this.addFramebufferResizeCallback((width, height) -> {
            this.framebufferWidth = width;
            this.framebufferHeight = height;
        });
    }

    public synchronized void runActions() {
        for (Runnable action : this.actions) {
            try {
                action.run();
            } catch (final Throwable e) {
                ThinGL.LOGGER.error("Exception while invoking action", e);
            }
        }
        this.actions.clear();
    }

    public synchronized void addRenderThreadFramebufferResizeCallback(final IntIntBiConsumer callback) {
        final ThinGL thinGL = ThinGL.get();
        final IntIntBiConsumer wrappedCallback = (width, height) -> thinGL.runOnRenderThread(() -> callback.accept(width, height));
        if (this.renderThreadFramebufferResizeCallbacksMap.containsKey(callback)) {
            throw new IllegalStateException("Render thread framebuffer resize callback already registered");
        }
        this.renderThreadFramebufferResizeCallbacksMap.put(callback, wrappedCallback);
        this.addFramebufferResizeCallback(wrappedCallback);
    }

    public synchronized void addFramebufferResizeCallback(final IntIntBiConsumer callback) {
        if (this.framebufferResizeCallbacks.contains(callback)) {
            throw new IllegalStateException("Framebuffer resize callback already registered");
        }
        this.framebufferResizeCallbacks.add(callback);
    }

    public synchronized void removeFramebufferResizeCallback(final IntIntBiConsumer callback) {
        if (!this.framebufferResizeCallbacks.remove(this.renderThreadFramebufferResizeCallbacksMap.getOrDefault(callback, callback))) {
            throw new IllegalStateException("Framebuffer resize callback not registered");
        }
        this.renderThreadFramebufferResizeCallbacksMap.remove(callback);
    }

    public void runOnWindowThread(final Runnable action) {
        if (this.isOnWindowThread()) {
            action.run();
        } else {
            synchronized (this) {
                this.actions.add(action);
            }
        }
    }

    public void responsiveSleep(final float millis) {
        TimerHack.ensureRunning();
        ThreadUtils.hybridSleep(millis);
    }

    public void assertOnWindowThread() {
        if (!this.isOnWindowThread()) {
            throw new AssertionError("Not on window thread");
        }
    }

    public boolean isOnWindowThread() {
        return Thread.currentThread() == this.windowThread;
    }

    public Thread getWindowThread() {
        return this.windowThread;
    }

    public int getFramebufferWidth() {
        return this.framebufferWidth;
    }

    public int getFramebufferHeight() {
        return this.framebufferHeight;
    }

    public abstract void free();

    protected synchronized void callFramebufferResizeCallbacks(final int width, final int height) {
        if (width <= 0 || height <= 0) {
            return;
        }
        for (IntIntBiConsumer callback : this.framebufferResizeCallbacks) {
            try {
                callback.accept(width, height);
            } catch (final Throwable e) {
                ThinGL.LOGGER.error("Exception while invoking framebuffer resize callback", e);
            }
        }
    }

}
