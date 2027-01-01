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
package net.raphimc.thingl.gl.util.pool;

import it.unimi.dsi.fastutil.objects.Object2ReferenceMap;
import it.unimi.dsi.fastutil.objects.Object2ReferenceOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2LongMap;
import it.unimi.dsi.fastutil.objects.Reference2LongOpenHashMap;
import net.raphimc.thingl.ThinGL;
import net.raphimc.thingl.gl.resource.buffer.impl.MutableBuffer;
import net.raphimc.thingl.gl.resource.vertexarray.VertexArray;
import net.raphimc.thingl.gl.util.BufferUtil;
import net.raphimc.thingl.rendering.vertex.VertexDataLayout;
import org.lwjgl.opengl.GL15C;

public class ImmediateVertexArrays {

    private final Object2ReferenceMap<CacheKey, VertexArray> vertexArrayCache = new Object2ReferenceOpenHashMap<>();
    private final Reference2LongMap<VertexArray> vertexArrayAccessTime = new Reference2LongOpenHashMap<>();
    private final VertexArray postProcessingVao;

    public ImmediateVertexArrays() {
        ThinGL.get().addFrameFinishedCallback(() -> {
            if (this.vertexArrayCache.size() > 64) {
                ThinGL.LOGGER.warn("Immediate vertex array cache has grown to " + this.vertexArrayCache.size() + " entries. Clearing the cache to prevent excessive memory usage.");
                this.vertexArrayCache.values().forEach(VertexArray::freeFully);
                this.vertexArrayCache.clear();
                this.vertexArrayAccessTime.clear();
            }
            this.vertexArrayAccessTime.reference2LongEntrySet().removeIf(entry -> {
                if (System.nanoTime() - entry.getLongValue() > 60_000_000_000L) {
                    if (this.vertexArrayCache.containsValue(entry.getKey())) {
                        this.vertexArrayCache.values().remove(entry.getKey());
                        entry.getKey().freeFully();
                    }
                    return true;
                }
                return false;
            });
        });
        this.postProcessingVao = new VertexArray();
        this.postProcessingVao.setDebugName("Post-Processing VAO");
    }

    public VertexArray getVertexArray(final VertexDataLayout vertexDataLayout, final VertexDataLayout instanceVertexDataLayout) {
        ThinGL.get().assertOnRenderThread();
        final CacheKey cacheKey = new CacheKey(vertexDataLayout, instanceVertexDataLayout);
        final VertexArray vertexArray = this.vertexArrayCache.computeIfAbsent(cacheKey, this::createVertexArray);
        this.vertexArrayAccessTime.put(vertexArray, System.nanoTime());
        return vertexArray;
    }

    public int getSize() {
        return this.vertexArrayCache.size();
    }

    public VertexArray getPostProcessingVao() {
        return this.postProcessingVao;
    }

    public void free() {
        this.vertexArrayCache.values().forEach(VertexArray::freeFully);
        this.postProcessingVao.free();
    }

    private VertexArray createVertexArray(final CacheKey cacheKey) {
        final VertexArray vertexArray = new VertexArray();
        vertexArray.setDebugName("Immediate Vertex Array " + vertexArray.getGlId());
        final MutableBuffer vertexBuffer = new MutableBuffer(BufferUtil.DEFAULT_BUFFER_SIZE, GL15C.GL_DYNAMIC_DRAW);
        vertexBuffer.setDebugName("Immediate Vertex Buffer " + vertexBuffer.getGlId());
        vertexArray.setVertexBuffer(0, vertexBuffer, 0, cacheKey.vertexDataLayout.getSize());
        vertexArray.configureVertexDataLayout(0, 0, cacheKey.vertexDataLayout, 0);
        if (cacheKey.instanceVertexDataLayout != null) {
            final MutableBuffer instanceVertexBuffer = new MutableBuffer(BufferUtil.DEFAULT_BUFFER_SIZE, GL15C.GL_DYNAMIC_DRAW);
            instanceVertexBuffer.setDebugName("Immediate Instance Vertex Buffer " + instanceVertexBuffer.getGlId());
            vertexArray.setVertexBuffer(1, instanceVertexBuffer, 0, cacheKey.instanceVertexDataLayout.getSize());
            vertexArray.configureVertexDataLayout(1, cacheKey.vertexDataLayout.getElements().length, cacheKey.instanceVertexDataLayout, 1);
        }
        return vertexArray;
    }

    private record CacheKey(VertexDataLayout vertexDataLayout, VertexDataLayout instanceVertexDataLayout) {
    }

}
