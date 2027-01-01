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
package net.raphimc.thingl.gl.resource.shader;

import net.raphimc.thingl.ThinGL;
import net.raphimc.thingl.gl.resource.GLObject;
import org.lwjgl.opengl.GL11C;
import org.lwjgl.opengl.GL20C;
import org.lwjgl.opengl.GL32C;
import org.lwjgl.opengl.GL40C;
import org.lwjgl.opengl.GL43C;
import org.lwjgl.opengl.NVMeshShader;

public class Shader extends GLObject {

    private Integer type;
    private String source;

    public Shader(final Type type, final String source) {
        super(ThinGL.glBackend().createShader(type.getGlType()));
        this.type = type.getGlType();
        try {
            this.setSource(source);
            this.compile();
        } catch (final Throwable e) {
            this.free();
            throw e;
        }
    }

    protected Shader(final int glId) {
        super(glId);
    }

    public static Shader fromGlId(final int glId) {
        if (!ThinGL.glBackend().isShader(glId)) {
            throw new IllegalArgumentException("Not a shader object");
        }
        return fromGlIdUnsafe(glId);
    }

    public static Shader fromGlIdUnsafe(final int glId) {
        return new Shader(glId);
    }

    public void compile() {
        ThinGL.glBackend().compileShader(this.getGlId());
        final String compileLog = ThinGL.glBackend().getShaderInfoLog(this.getGlId());
        if (ThinGL.glBackend().getShaderi(this.getGlId(), GL20C.GL_COMPILE_STATUS) == GL11C.GL_FALSE) {
            throw new IllegalStateException("Error compiling shader: " + compileLog);
        } else if (!compileLog.isBlank()) {
            ThinGL.LOGGER.warn("Shader compile log: " + compileLog);
        }
    }

    @Override
    protected void free0() {
        ThinGL.glBackend().deleteShader(this.getGlId());
    }

    @Override
    public final int getGlType() {
        return GL43C.GL_SHADER;
    }

    public int getType() {
        if (this.type == null) {
            this.type = ThinGL.glBackend().getShaderi(this.getGlId(), GL20C.GL_SHADER_TYPE);
        }
        return this.type;
    }

    public Type getTypeEnum() {
        return Type.fromGlType(this.getType());
    }

    public String getSource() {
        if (this.source == null) {
            this.source = ThinGL.glBackend().getShaderSource(this.getGlId());
        }
        return this.source;
    }

    public void setSource(final String source) {
        this.source = source;
        ThinGL.glBackend().shaderSource(this.getGlId(), source);
    }

    public enum Type {

        VERTEX(GL20C.GL_VERTEX_SHADER, "Vertex Shader", "vert"),
        FRAGMENT(GL20C.GL_FRAGMENT_SHADER, "Fragment Shader", "frag"),
        GEOMETRY(GL32C.GL_GEOMETRY_SHADER, "Geometry Shader", "geom"),
        TESSELLATION_CONTROL(GL40C.GL_TESS_CONTROL_SHADER, "Tessellation control Shader", "tesc"),
        TESSELLATION_EVALUATION(GL40C.GL_TESS_EVALUATION_SHADER, "Tessellation evaluation Shader", "tese"),
        COMPUTE(GL43C.GL_COMPUTE_SHADER, "Compute Shader", "comp"),
        NV_MESH(NVMeshShader.GL_MESH_SHADER_NV, "NVIDIA Mesh Shader", "mesh"),
        NV_TASK(NVMeshShader.GL_TASK_SHADER_NV, "NVIDIA Task Shader", "task");

        private final int glType;
        private final String displayName;
        private final String fileExtension;

        public static Type fromGlType(final int glType) {
            for (Type type : values()) {
                if (type.glType == glType) {
                    return type;
                }
            }

            throw new IllegalArgumentException("Unknown shader type: " + glType);
        }

        Type(final int glType, final String displayName, final String fileExtension) {
            this.glType = glType;
            this.displayName = displayName;
            this.fileExtension = fileExtension;
        }

        public int getGlType() {
            return this.glType;
        }

        public String getDisplayName() {
            return this.displayName;
        }

        public String getFileExtension() {
            return this.fileExtension;
        }

    }

}
