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
package net.raphimc.thingl.gl.program;

import net.lenni0451.commons.lazy.Lazy;
import net.raphimc.thingl.gl.program.post.impl.ColorTweakProgram;
import net.raphimc.thingl.gl.program.post.impl.GaussianBlurProgram;
import net.raphimc.thingl.gl.program.post.impl.GrayscaleProgram;
import net.raphimc.thingl.gl.program.post.impl.KawaseBlurProgram;
import net.raphimc.thingl.gl.program.post.impl.MSAAProgram;
import net.raphimc.thingl.gl.program.post.impl.OutlineProgram;
import net.raphimc.thingl.gl.program.post.impl.RainbowColorProgram;
import net.raphimc.thingl.gl.program.post.impl.SingleColorProgram;
import net.raphimc.thingl.gl.resource.program.Program;
import net.raphimc.thingl.gl.resource.shader.Shader;
import net.raphimc.thingl.gl.text.SDFTextRenderer;
import net.raphimc.thingl.text.TextStyle;
import net.raphimc.thingl.util.glsl.DefinesMap;
import net.raphimc.thingl.util.glsl.GlSlPreprocessor;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

import static net.raphimc.thingl.gl.resource.shader.Shader.Type.*;

public class Programs {

    protected final ShaderLoader shaderLoader = new ShaderLoader("thingl/shaders");

    private final Lazy<RegularProgram> color = Lazy.of(() -> {
        final RegularProgram program = new RegularProgram(this.shaderLoader.get("regular/color", VERTEX), this.shaderLoader.get("regular/color", FRAGMENT));
        program.setDebugName("color");
        return program;
    });

    private final Lazy<RegularProgram> texture = Lazy.of(() -> {
        final RegularProgram program = new RegularProgram(this.shaderLoader.get("regular/texture", VERTEX), this.shaderLoader.get("regular/texture", FRAGMENT));
        program.setDebugName("texture");
        return program;
    });

    private final Lazy<RegularProgram> textureArrayLayer = Lazy.of(() -> {
        final RegularProgram program = new RegularProgram(this.shaderLoader.get("regular/texture_array_layer", VERTEX), this.shaderLoader.get("regular/texture_array_layer", FRAGMENT));
        program.setDebugName("texture_array_layer");
        return program;
    });

    private final Lazy<RegularProgram> coloredTexture = Lazy.of(() -> {
        final RegularProgram program = new RegularProgram(this.shaderLoader.get("regular/colored_texture", VERTEX), this.shaderLoader.get("regular/colored_texture", FRAGMENT));
        program.setDebugName("colored_texture");
        return program;
    });

    @Deprecated(forRemoval = true)
    private final Lazy<RegularProgram> colorizedTexture = Lazy.of(() -> {
        final RegularProgram program = new RegularProgram(this.shaderLoader.get("regular/colored_texture", VERTEX), this.shaderLoader.get("regular/colorized_texture", FRAGMENT));
        program.setDebugName("colorized_texture");
        return program;
    });

    private final Lazy<RegularProgram> line = Lazy.of(() -> {
        final RegularProgram program = new RegularProgram(this.shaderLoader.get("geometry/line", VERTEX), this.shaderLoader.get("geometry/line", GEOMETRY), this.shaderLoader.get("geometry/line", FRAGMENT));
        program.setDebugName("line");
        return program;
    });

    private final Lazy<RegularProgram> bitmapText = Lazy.of(() -> {
        final RegularProgram program = new RegularProgram(this.shaderLoader.get("regular/bitmap_text", VERTEX), this.shaderLoader.get("regular/bitmap_text", FRAGMENT));
        program.setDebugName("bitmap_text");
        return program;
    });

    private final Lazy<RegularProgram> sdfText = Lazy.of(() -> {
        final DefinesMap defines = new DefinesMap();
        defines.putInt("DF_PX_RANGE", SDFTextRenderer.DF_PX_RANGE);
        defines.putUnsignedInt("STYLE_BOLD_BIT", TextStyle.BOLD_BIT);
        final RegularProgram program = new RegularProgram(this.shaderLoader.get("regular/sdf_text", VERTEX, defines), this.shaderLoader.get("regular/sdf_text", FRAGMENT, defines));
        program.setDebugName("sdf_text");
        return program;
    });

    private final Lazy<RegularProgram> skyBox = Lazy.of(() -> {
        final RegularProgram program = new RegularProgram(this.shaderLoader.get("regular/sky_box", VERTEX), this.shaderLoader.get("regular/sky_box", FRAGMENT));
        program.setDebugName("sky_box");
        return program;
    });

    private final Lazy<GaussianBlurProgram> gaussianBlur = Lazy.of(() -> {
        final GaussianBlurProgram program = new GaussianBlurProgram(this.shaderLoader.get("post/post_processing", VERTEX), this.shaderLoader.get("post/gaussian_blur", FRAGMENT));
        program.setDebugName("gaussian_blur");
        return program;
    });

    private final Lazy<KawaseBlurProgram> kawaseBlur = Lazy.of(() -> {
        final KawaseBlurProgram program = new KawaseBlurProgram(this.shaderLoader.get("post/post_processing", VERTEX), this.shaderLoader.get("post/kawase_blur", FRAGMENT));
        program.setDebugName("kawase_blur");
        return program;
    });

    private final Lazy<ColorTweakProgram> colorTweak = Lazy.of(() -> {
        final ColorTweakProgram program = new ColorTweakProgram(this.shaderLoader.get("post/post_processing", VERTEX), this.shaderLoader.get("post/color_tweak", FRAGMENT));
        program.setDebugName("color_tweak");
        return program;
    });

    private final Lazy<SingleColorProgram> singleColor = Lazy.of(() -> {
        final SingleColorProgram program = new SingleColorProgram(this.shaderLoader.get("post/post_processing", VERTEX), this.shaderLoader.get("post/single_color", FRAGMENT));
        program.setDebugName("single_color");
        return program;
    });

    private final Lazy<RainbowColorProgram> rainbowColor = Lazy.of(() -> {
        final RainbowColorProgram program = new RainbowColorProgram(this.shaderLoader.get("post/post_processing", VERTEX), this.shaderLoader.get("post/rainbow_color", FRAGMENT));
        program.setDebugName("rainbow_color");
        return program;
    });

    private final Lazy<GrayscaleProgram> grayscale = Lazy.of(() -> {
        final DefinesMap defines = new DefinesMap();
        for (GrayscaleProgram.ConversionMode mode : GrayscaleProgram.ConversionMode.values()) {
            defines.putUnsignedInt("CONVERSION_MODE_" + mode.name(), mode.ordinal());
        }
        final GrayscaleProgram program = new GrayscaleProgram(this.shaderLoader.get("post/post_processing", VERTEX), this.shaderLoader.get("post/grayscale", FRAGMENT, defines));
        program.setDebugName("grayscale");
        return program;
    });

    private final Lazy<OutlineProgram> outline = Lazy.of(() -> {
        final DefinesMap defines = new DefinesMap();
        defines.putUnsignedInt("STYLE_OUTER_BIT", OutlineProgram.STYLE_OUTER_BIT);
        defines.putUnsignedInt("STYLE_INNER_BIT", OutlineProgram.STYLE_INNER_BIT);
        defines.putUnsignedInt("STYLE_SHARP_CORNERS_BIT", OutlineProgram.STYLE_SHARP_CORNERS_BIT);
        for (OutlineProgram.Interpolation interpolation : OutlineProgram.Interpolation.values()) {
            defines.putUnsignedInt("INTERPOLATION_" + interpolation.name(), interpolation.ordinal());
        }
        final OutlineProgram program = new OutlineProgram(this.shaderLoader.get("post/post_processing", VERTEX), this.shaderLoader.get("post/outline", FRAGMENT, defines));
        program.setDebugName("outline");
        return program;
    });

    private final Lazy<MSAAProgram> msaa = Lazy.of(() -> {
        final MSAAProgram program = new MSAAProgram(this.shaderLoader.get("post/post_processing", VERTEX), this.shaderLoader.get("post/msaa", FRAGMENT), 4);
        program.setDebugName("msaa");
        return program;
    });

    private final Lazy<RegularProgram> instancedColor = Lazy.of(() -> {
        final RegularProgram program = new RegularProgram(this.shaderLoader.get("instancing/color", VERTEX), this.shaderLoader.get("regular/color", FRAGMENT));
        program.setDebugName("instanced_color");
        return program;
    });

    private final Lazy<RegularProgram> multidrawColor = Lazy.of(() -> {
        final RegularProgram program = new RegularProgram(this.shaderLoader.get("multidraw/color", VERTEX), this.shaderLoader.get("regular/color", FRAGMENT));
        program.setDebugName("multidraw_color");
        return program;
    });

    private final Lazy<RegularProgram> multidrawLine = Lazy.of(() -> {
        final RegularProgram program = new RegularProgram(this.shaderLoader.get("multidraw/line", VERTEX), this.shaderLoader.get("geometry/line", GEOMETRY), this.shaderLoader.get("geometry/line", FRAGMENT));
        program.setDebugName("multidraw_line");
        return program;
    });

    public RegularProgram getColor() {
        return this.color.get();
    }

    public RegularProgram getTexture() {
        return this.texture.get();
    }

    public RegularProgram getTextureArrayLayer() {
        return this.textureArrayLayer.get();
    }

    public RegularProgram getColoredTexture() {
        return this.coloredTexture.get();
    }

    @Deprecated(forRemoval = true)
    public RegularProgram getColorizedTexture() {
        return this.colorizedTexture.get();
    }

    public RegularProgram getLine() {
        return this.line.get();
    }

    public RegularProgram getBitmapText() {
        return this.bitmapText.get();
    }

    public RegularProgram getSdfText() {
        return this.sdfText.get();
    }

    public RegularProgram getSkyBox() {
        return this.skyBox.get();
    }

    public GaussianBlurProgram getGaussianBlur() {
        return this.gaussianBlur.get();
    }

    public KawaseBlurProgram getKawaseBlur() {
        return this.kawaseBlur.get();
    }

    public ColorTweakProgram getColorTweak() {
        return this.colorTweak.get();
    }

    public SingleColorProgram getSingleColor() {
        return this.singleColor.get();
    }

    public RainbowColorProgram getRainbowColor() {
        return this.rainbowColor.get();
    }

    public GrayscaleProgram getGrayscale() {
        return this.grayscale.get();
    }

    public OutlineProgram getOutline() {
        return this.outline.get();
    }

    public MSAAProgram getMsaa() {
        return this.msaa.get();
    }

    public RegularProgram getInstancedColor() {
        return this.instancedColor.get();
    }

    public RegularProgram getMultidrawColor() {
        return this.multidrawColor.get();
    }

    public RegularProgram getMultidrawLine() {
        return this.multidrawLine.get();
    }

    public void free() {
        Class<?> clazz = this.getClass();
        while (clazz != null) {
            for (Field field : clazz.getDeclaredFields()) {
                if (field.getType() == Lazy.class) {
                    try {
                        final Lazy<? extends Program> lazy = (Lazy<? extends Program>) field.get(this);
                        if (lazy.isInitialized()) {
                            lazy.get().freeFully();
                        }
                    } catch (final IllegalAccessException e) {
                        throw new RuntimeException("Failed to free program", e);
                    }
                }
            }
            clazz = clazz.getSuperclass();
        }
    }

    protected static class ShaderLoader {

        private final String basePath;
        private final Map<String, Shader> shaders = new HashMap<>();

        public ShaderLoader(final String basePath) {
            if (basePath.endsWith("/")) {
                this.basePath = basePath;
            } else {
                this.basePath = basePath + "/";
            }
        }

        public Shader get(final String name, final Shader.Type type) {
            return this.get(name, type, Map.of());
        }

        public Shader get(final String name, final Shader.Type type, final Map<String, String> defines) {
            return this.shaders.computeIfAbsent(name + "." + type.getFileExtension(), path -> {
                final GlSlPreprocessor preprocessor = new GlSlPreprocessor(this.getProcessedShaderSource(this.basePath + path));
                preprocessor.prependDefines(defines);
                final Shader shader = new Shader(type, preprocessor.getCode());
                shader.setDebugName(name);
                return shader;
            });
        }

        private String getProcessedShaderSource(final String path) {
            try (InputStream stream = this.getClass().getClassLoader().getResourceAsStream(path)) {
                if (stream == null) {
                    throw new IOException("Shader " + path + " not found");
                }
                final GlSlPreprocessor preprocessor = new GlSlPreprocessor(new String(stream.readAllBytes(), StandardCharsets.UTF_8));
                preprocessor.resolveIncludes(includePath -> {
                    final Path resolvedIncludePath = Paths.get(path).getParent().resolve(includePath).normalize();
                    final String fullIncludePath = resolvedIncludePath.toString().replace(resolvedIncludePath.getFileSystem().getSeparator(), "/");
                    final GlSlPreprocessor innerPreprocessor = new GlSlPreprocessor(this.getProcessedShaderSource(fullIncludePath));
                    innerPreprocessor.addIncludeGuard(fullIncludePath);
                    return innerPreprocessor.getCode();
                });
                return preprocessor.getCode();
            } catch (final Throwable e) {
                throw new RuntimeException("Failed to process shader file: " + path, e);
            }
        }

    }

}
