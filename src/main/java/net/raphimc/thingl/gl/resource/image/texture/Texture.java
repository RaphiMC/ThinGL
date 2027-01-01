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
package net.raphimc.thingl.gl.resource.image.texture;

import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.raphimc.thingl.ThinGL;
import net.raphimc.thingl.gl.resource.GLObject;
import net.raphimc.thingl.gl.resource.image.texture.impl.BufferTexture;
import net.raphimc.thingl.gl.resource.image.texture.impl.CubeMapArrayTexture;
import net.raphimc.thingl.gl.resource.image.texture.impl.CubeMapTexture;
import net.raphimc.thingl.gl.resource.image.texture.impl.MultisampleTexture2D;
import net.raphimc.thingl.gl.resource.image.texture.impl.MultisampleTexture2DArray;
import net.raphimc.thingl.gl.resource.image.texture.impl.Texture1D;
import net.raphimc.thingl.gl.resource.image.texture.impl.Texture1DArray;
import net.raphimc.thingl.gl.resource.image.texture.impl.Texture2D;
import net.raphimc.thingl.gl.resource.image.texture.impl.Texture2DArray;
import net.raphimc.thingl.gl.resource.image.texture.impl.Texture3D;
import org.lwjgl.opengl.GL11C;
import org.lwjgl.opengl.GL12C;
import org.lwjgl.opengl.GL13C;
import org.lwjgl.opengl.GL30C;
import org.lwjgl.opengl.GL31C;
import org.lwjgl.opengl.GL32C;
import org.lwjgl.opengl.GL40C;
import org.lwjgl.opengl.GL45C;

public abstract class Texture extends GLObject {

    protected final Int2ObjectMap<Int2IntMap> levelParameters = new Int2ObjectOpenHashMap<>();

    public Texture(final int target) {
        super(ThinGL.glBackend().createTexture(target));
    }

    protected Texture(final int glId, final Object unused) {
        super(glId);
    }

    public static Texture fromGlId(final int glId) {
        if (!ThinGL.glBackend().isTexture(glId)) {
            throw new IllegalArgumentException("Not a texture object");
        }
        return fromGlIdUnsafe(glId);
    }

    public static Texture fromGlIdUnsafe(final int glId) {
        final int target = ThinGL.glBackend().getTextureParameteri(glId, GL45C.GL_TEXTURE_TARGET);
        return switch (target) {
            case GL11C.GL_TEXTURE_1D -> Texture1D.fromGlIdUnsafe(glId);
            case GL30C.GL_TEXTURE_1D_ARRAY -> Texture1DArray.fromGlIdUnsafe(glId);
            case GL11C.GL_TEXTURE_2D -> Texture2D.fromGlIdUnsafe(glId);
            case GL30C.GL_TEXTURE_2D_ARRAY -> Texture2DArray.fromGlIdUnsafe(glId);
            case GL32C.GL_TEXTURE_2D_MULTISAMPLE -> MultisampleTexture2D.fromGlIdUnsafe(glId);
            case GL32C.GL_TEXTURE_2D_MULTISAMPLE_ARRAY -> MultisampleTexture2DArray.fromGlIdUnsafe(glId);
            case GL12C.GL_TEXTURE_3D -> Texture3D.fromGlIdUnsafe(glId);
            case GL13C.GL_TEXTURE_CUBE_MAP -> CubeMapTexture.fromGlIdUnsafe(glId);
            case GL40C.GL_TEXTURE_CUBE_MAP_ARRAY -> CubeMapArrayTexture.fromGlIdUnsafe(glId);
            case GL31C.GL_TEXTURE_BUFFER -> BufferTexture.fromGlIdUnsafe(glId);
            default -> throw new IllegalArgumentException("Unsupported texture target: " + target);
        };
    }

    @Override
    protected void free0() {
        ThinGL.glBackend().deleteTexture(this.getGlId());
    }

    @Override
    public final int getGlType() {
        return GL11C.GL_TEXTURE;
    }

    public int getLevelParameterInt(final int level, final int parameter) {
        Int2IntMap parameters = this.levelParameters.get(level);
        if (parameters == null) {
            parameters = new Int2IntOpenHashMap();
            this.levelParameters.put(level, parameters);
        }
        if (!parameters.containsKey(parameter)) {
            parameters.put(parameter, ThinGL.glBackend().getTextureLevelParameteri(this.getGlId(), level, parameter));
        }
        return parameters.get(parameter);
    }

    public abstract int getTarget();

    public int getInternalFormat() {
        return this.getInternalFormat(0);
    }

    public int getInternalFormat(final int level) {
        return this.getLevelParameterInt(level, GL11C.GL_TEXTURE_INTERNAL_FORMAT);
    }

    public int getWidth() {
        return this.getWidth(0);
    }

    public int getWidth(final int level) {
        return this.getLevelParameterInt(level, GL11C.GL_TEXTURE_WIDTH);
    }

    public int getHeight() {
        return this.getHeight(0);
    }

    public int getHeight(final int level) {
        return this.getLevelParameterInt(level, GL11C.GL_TEXTURE_HEIGHT);
    }

    public int getDepth() {
        return this.getDepth(0);
    }

    public int getDepth(final int level) {
        return this.getLevelParameterInt(level, GL12C.GL_TEXTURE_DEPTH);
    }

}
