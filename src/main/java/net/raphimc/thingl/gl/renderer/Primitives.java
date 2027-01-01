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
package net.raphimc.thingl.gl.renderer;

import it.unimi.dsi.fastutil.floats.FloatFloatBiConsumer;
import net.raphimc.thingl.rendering.DrawBatches;
import net.raphimc.thingl.rendering.bufferbuilder.impl.VertexBufferBuilder;
import net.raphimc.thingl.rendering.dataholder.MultiDrawBatchDataHolder;
import net.raphimc.thingl.util.MathUtil;
import org.joml.Math;
import org.joml.Matrix4fc;

public final class Primitives {

    private Primitives() {
    }

    /**
     * <pre>
     * (xtl, ytl, c) ----- (xbr, ytl, c)
     * |                               |
     * |                               |
     * |                               |
     * (xtl, ybr, c) ----- (xbr, ybr, c)
     * </pre>
     */
    public static void filledRectangle(final Matrix4fc positionMatrix, final MultiDrawBatchDataHolder multiDrawBatchDataHolder, final float xtl, final float ytl, final float xbr, final float ybr, final int c) {
        filledRectangle(positionMatrix, multiDrawBatchDataHolder, xtl, ybr, 0F, xbr, ybr, 0F, xbr, ytl, 0F, xtl, ytl, 0F, c, c, c, c);
    }

    /**
     * <pre>
     * (xtl, ytl, ctl) ----- (xbr, ytl, ctr)
     * |                                   |
     * |                                   |
     * |                                   |
     * (xtl, ybr, cbl) ----- (xbr, ybr, cbr)
     * </pre>
     */
    public static void filledRectangle(final Matrix4fc positionMatrix, final MultiDrawBatchDataHolder multiDrawBatchDataHolder, final float xtl, final float ytl, final float xbr, final float ybr, final int cbl, final int cbr, final int ctr, final int ctl) {
        filledRectangle(positionMatrix, multiDrawBatchDataHolder, xtl, ybr, 0F, xbr, ybr, 0F, xbr, ytl, 0F, xtl, ytl, 0F, cbl, cbr, ctr, ctl);
    }

    /**
     * <pre>
     * (xtl, ytl, z, c) ----- (xbr, ytl, z, c)
     * |                                     |
     * |                                     |
     * |                                     |
     * (xtl, ybr, z, c) ----- (xbr, ybr, z, c)
     * </pre>
     */
    public static void filledRectangle(final Matrix4fc positionMatrix, final MultiDrawBatchDataHolder multiDrawBatchDataHolder, final float xtl, final float ytl, final float xbr, final float ybr, final float z, final int c) {
        filledRectangle(positionMatrix, multiDrawBatchDataHolder, xtl, ybr, z, xbr, ybr, z, xbr, ytl, z, xtl, ytl, z, c, c, c, c);
    }

    /**
     * <pre>
     * (xtl, ytl, z, ctl) ----- (xbr, ytl, z, ctr)
     * |                                         |
     * |                                         |
     * |                                         |
     * (xtl, ybr, z, cbl) ----- (xbr, ybr, z, cbr)
     * </pre>
     */
    public static void filledRectangle(final Matrix4fc positionMatrix, final MultiDrawBatchDataHolder multiDrawBatchDataHolder, final float xtl, final float ytl, final float xbr, final float ybr, final float z, final int cbl, final int cbr, final int ctr, final int ctl) {
        filledRectangle(positionMatrix, multiDrawBatchDataHolder, xtl, ybr, z, xbr, ybr, z, xbr, ytl, z, xtl, ytl, z, cbl, cbr, ctr, ctl);
    }

    /**
     * <pre>
     * (xtl, ytl, c) ----- (xtr, ytr, c)
     * |                               |
     * |                               |
     * |                               |
     * (xbl, ybl, c) ----- (xbr, ybr, c)
     * </pre>
     */
    public static void filledRectangle(final Matrix4fc positionMatrix, final MultiDrawBatchDataHolder multiDrawBatchDataHolder, final float xbl, final float ybl, final float xbr, final float ybr, final float xtr, final float ytr, final float xtl, final float ytl, final int c) {
        filledRectangle(positionMatrix, multiDrawBatchDataHolder, xbl, ybl, 0F, xbr, ybr, 0F, xtr, ytr, 0F, xtl, ytl, 0F, c, c, c, c);
    }

    /**
     * <pre>
     * (xtl, ytl, ctl) ----- (xtr, ytr, ctr)
     * |                                   |
     * |                                   |
     * |                                   |
     * (xbl, ybl, cbl) ----- (xbr, ybr, cbr)
     * </pre>
     */
    public static void filledRectangle(final Matrix4fc positionMatrix, final MultiDrawBatchDataHolder multiDrawBatchDataHolder, final float xbl, final float ybl, final float xbr, final float ybr, final float xtr, final float ytr, final float xtl, final float ytl, final int cbl, final int cbr, final int ctr, final int ctl) {
        filledRectangle(positionMatrix, multiDrawBatchDataHolder, xbl, ybl, 0F, xbr, ybr, 0F, xtr, ytr, 0F, xtl, ytl, 0F, cbl, cbr, ctr, ctl);
    }

    /**
     * <pre>
     * (xtl, ytl, ztl, c) ----- (xtr, ytr, ztr, c)
     * |                                         |
     * |                                         |
     * |                                         |
     * (xbl, ybl, zbl, c) ----- (xbr, ybr, zbr, c)
     * </pre>
     */
    public static void filledRectangle(final Matrix4fc positionMatrix, final MultiDrawBatchDataHolder multiDrawBatchDataHolder, final float xbl, final float ybl, final float zbl, final float xbr, final float ybr, final float zbr, final float xtr, final float ytr, final float ztr, final float xtl, final float ytl, final float ztl, final int c) {
        filledRectangle(positionMatrix, multiDrawBatchDataHolder, xbl, ybl, zbl, xbr, ybr, zbr, xtr, ytr, ztr, xtl, ytl, ztl, c, c, c, c);
    }

    /**
     * <pre>
     * (xtl, ytl, ztl, ctl) ----- (xtr, ytr, ztr, ctr)
     * |                                             |
     * |                                             |
     * |                                             |
     * (xbl, ybl, zbl, cbl) ----- (xbr, ybr, zbr, cbr)
     * </pre>
     */
    public static void filledRectangle(final Matrix4fc positionMatrix, final MultiDrawBatchDataHolder multiDrawBatchDataHolder, final float xbl, final float ybl, final float zbl, final float xbr, final float ybr, final float zbr, final float xtr, final float ytr, final float ztr, final float xtl, final float ytl, final float ztl, final int cbl, final int cbr, final int ctr, final int ctl) {
        final VertexBufferBuilder vertexBufferBuilder = multiDrawBatchDataHolder.getVertexBufferBuilder(DrawBatches.COLOR_QUAD);

        vertexBufferBuilder.writeVector3f(positionMatrix, xbl, ybl, zbl).writeColor(cbl).endVertex();
        vertexBufferBuilder.writeVector3f(positionMatrix, xbr, ybr, zbr).writeColor(cbr).endVertex();
        vertexBufferBuilder.writeVector3f(positionMatrix, xtr, ytr, ztr).writeColor(ctr).endVertex();
        vertexBufferBuilder.writeVector3f(positionMatrix, xtl, ytl, ztl).writeColor(ctl).endVertex();
    }

    /**
     * <pre>
     *         (xm, ym, c)
     *         /         \
     *   /                    \
     * (xl, yl, c) ----- (xr, yr, c)
     * </pre>
     */
    public static void filledTriangle(final Matrix4fc positionMatrix, final MultiDrawBatchDataHolder multiDrawBatchDataHolder, final float xl, final float yl, final float xm, final float ym, final float xr, final float yr, final int c) {
        filledTriangle(positionMatrix, multiDrawBatchDataHolder, xl, yl, 0F, xm, ym, 0F, xr, yr, 0F, c, c, c);
    }

    /**
     * <pre>
     *           (xm, ym, cm)
     *           /         \
     *     /                    \
     * (xl, yl, cl) ----- (xr, yr, cr)
     * </pre>
     */
    public static void filledTriangle(final Matrix4fc positionMatrix, final MultiDrawBatchDataHolder multiDrawBatchDataHolder, final float xl, final float yl, final float xm, final float ym, final float xr, final float yr, final int cl, final int cm, final int cr) {
        filledTriangle(positionMatrix, multiDrawBatchDataHolder, xl, yl, 0F, xm, ym, 0F, xr, yr, 0F, cl, cm, cr);
    }

    /**
     * <pre>
     *            (xm, ym, zm, c)
     *            /            \
     *      /                       \
     * (xl, yl, zl, c) ----- (xr, yr, zr, c)
     * </pre>
     */
    public static void filledTriangle(final Matrix4fc positionMatrix, final MultiDrawBatchDataHolder multiDrawBatchDataHolder, final float xl, final float yl, final float zl, final float xm, final float ym, final float zm, final float xr, final float yr, final float zr, final int c) {
        filledTriangle(positionMatrix, multiDrawBatchDataHolder, xl, yl, zl, xm, ym, zm, xr, yr, zr, c, c, c);
    }

    /**
     * <pre>
     *           (xm, ym, zm, cm)
     *            /            \
     *      /                       \
     * (xl, yl, zl, cl) ----- (xr, yr, zr, cr)
     * </pre>
     */
    public static void filledTriangle(final Matrix4fc positionMatrix, final MultiDrawBatchDataHolder multiDrawBatchDataHolder, final float xl, final float yl, final float zl, final float xm, final float ym, final float zm, final float xr, final float yr, final float zr, final int cl, final int cm, final int cr) {
        final VertexBufferBuilder vertexBufferBuilder = multiDrawBatchDataHolder.getVertexBufferBuilder(DrawBatches.COLOR_TRIANGLE);

        vertexBufferBuilder.writeVector3f(positionMatrix, xl, yl, zl).writeColor(cl).endVertex();
        vertexBufferBuilder.writeVector3f(positionMatrix, xm, ym, zm).writeColor(cm).endVertex();
        vertexBufferBuilder.writeVector3f(positionMatrix, xr, yr, zr).writeColor(cr).endVertex();
    }

    public static void filledCircle(final Matrix4fc positionMatrix, final MultiDrawBatchDataHolder multiDrawBatchDataHolder, final float x, final float y, final float radius, final int c) {
        filledCircle(positionMatrix, multiDrawBatchDataHolder, x, y, 0F, radius, 0, 360, c);
    }

    public static void filledCircle(final Matrix4fc positionMatrix, final MultiDrawBatchDataHolder multiDrawBatchDataHolder, final float x, final float y, final float z, final float radius, final int c) {
        filledCircle(positionMatrix, multiDrawBatchDataHolder, x, y, z, radius, 0, 360, c);
    }

    public static void filledCircle(final Matrix4fc positionMatrix, final MultiDrawBatchDataHolder multiDrawBatchDataHolder, final float x, final float y, final float radius, final float degStart, final float degEnd, final int c) {
        filledCircle(positionMatrix, multiDrawBatchDataHolder, x, y, 0F, radius, degStart, degEnd, c);
    }

    public static void filledCircle(final Matrix4fc positionMatrix, final MultiDrawBatchDataHolder multiDrawBatchDataHolder, final float x, final float y, final float z, final float radius, final float degStart, final float degEnd, final int c) {
        final VertexBufferBuilder vertexBufferBuilder = multiDrawBatchDataHolder.getVertexBufferBuilder(DrawBatches.COLOR_TRIANGLE_FAN);

        vertexBufferBuilder.writeVector3f(positionMatrix, x, y, z).writeColor(c).endVertex();
        _filledCircle(positionMatrix, vertexBufferBuilder, x, y, z, radius, degStart, degEnd, c);
        vertexBufferBuilder.endConnectedPrimitive();
    }

    public static void outlinedCircle(final Matrix4fc positionMatrix, final MultiDrawBatchDataHolder multiDrawBatchDataHolder, final float x, final float y, final float radius, final float w, final int c) {
        outlinedCircle(positionMatrix, multiDrawBatchDataHolder, x, y, 0F, radius, w, 0, 360, c);
    }

    public static void outlinedCircle(final Matrix4fc positionMatrix, final MultiDrawBatchDataHolder multiDrawBatchDataHolder, final float x, final float y, final float z, final float radius, final float w, final int c) {
        outlinedCircle(positionMatrix, multiDrawBatchDataHolder, x, y, z, radius, w, 0, 360, c);
    }

    public static void outlinedCircle(final Matrix4fc positionMatrix, final MultiDrawBatchDataHolder multiDrawBatchDataHolder, final float x, final float y, final float radius, final float w, final float degStart, final float degEnd, final int c) {
        outlinedCircle(positionMatrix, multiDrawBatchDataHolder, x, y, 0F, radius, w, degStart, degEnd, c);
    }

    public static void outlinedCircle(final Matrix4fc positionMatrix, final MultiDrawBatchDataHolder multiDrawBatchDataHolder, final float x, final float y, final float z, final float radius, final float w, final float degStart, final float degEnd, final int c) {
        final VertexBufferBuilder vertexBufferBuilder = multiDrawBatchDataHolder.getVertexBufferBuilder(DrawBatches.COLOR_TRIANGLE_STRIP);

        _outlinedCircle(positionMatrix, vertexBufferBuilder, x, y, z, radius, w, degStart, degEnd, c);
        vertexBufferBuilder.endConnectedPrimitive();
    }

    /**
     * <pre>
     * (x1, y1, c) ----- (x2, y2, c)
     * </pre>
     */
    public static void rectLine(final Matrix4fc positionMatrix, final MultiDrawBatchDataHolder multiDrawBatchDataHolder, final float x1, final float y1, final float x2, final float y2, final float w, final int c) {
        rectLine(positionMatrix, multiDrawBatchDataHolder, x1, y1, x2, y2, w, c, c);
    }

    /**
     * <pre>
     * (x1, y1, c1) ----- (x2, y2, c2)
     * </pre>
     */
    public static void rectLine(final Matrix4fc positionMatrix, final MultiDrawBatchDataHolder multiDrawBatchDataHolder, final float x1, final float y1, final float x2, final float y2, final float w, final int c1, final int c2) {
        final float angle = MathUtil.PI - Math.atan2(y2 - y1, x2 - x1);
        final float xOffset = Math.sin(angle) * w / 2F;
        final float yOffset = -Math.cos(angle) * w / 2F;

        filledRectangle(positionMatrix, multiDrawBatchDataHolder, x1 - xOffset, y1 + yOffset, x2 - xOffset, y2 + yOffset, x2 + xOffset, y2 - yOffset, x1 + xOffset, y1 - yOffset, c1, c2, c1, c2);
    }

    /**
     * <pre>
     * (x1, y1, c) ----- (x2, y2, c)
     * </pre>
     */
    public static void glLine(final Matrix4fc positionMatrix, final MultiDrawBatchDataHolder multiDrawBatchDataHolder, final float x1, final float y1, final float x2, final float y2, final int c) {
        glLine(positionMatrix, multiDrawBatchDataHolder, x1, y1, 0F, x2, y2, 0F, c, c);
    }

    /**
     * <pre>
     * (x1, y1, z1, c) ----- (x2, y2, z2, c)
     * </pre>
     */
    public static void glLine(final Matrix4fc positionMatrix, final MultiDrawBatchDataHolder multiDrawBatchDataHolder, final float x1, final float y1, final float z1, final float x2, final float y2, final float z2, final int c) {
        glLine(positionMatrix, multiDrawBatchDataHolder, x1, y1, z1, x2, y2, z2, c, c);
    }

    /**
     * <pre>
     * (x1, y1, c1) ----- (x2, y2, c2)
     * </pre>
     */
    public static void glLine(final Matrix4fc positionMatrix, final MultiDrawBatchDataHolder multiDrawBatchDataHolder, final float x1, final float y1, final float x2, final float y2, final int c1, final int c2) {
        glLine(positionMatrix, multiDrawBatchDataHolder, x1, y1, 0F, x2, y2, 0F, c1, c2);
    }

    /**
     * <pre>
     * (x1, y1, z1, c1) ----- (x2, y2, z2, c2)
     * </pre>
     */
    public static void glLine(final Matrix4fc positionMatrix, final MultiDrawBatchDataHolder multiDrawBatchDataHolder, final float x1, final float y1, final float z1, final float x2, final float y2, final float z2, final int c1, final int c2) {
        final VertexBufferBuilder vertexBufferBuilder = multiDrawBatchDataHolder.getVertexBufferBuilder(DrawBatches.COLOR_GL_LINE);

        vertexBufferBuilder.writeVector3f(positionMatrix, x1, y1, z1).writeColor(c1).endVertex();
        vertexBufferBuilder.writeVector3f(positionMatrix, x2, y2, z2).writeColor(c2).endVertex();
    }

    /**
     * <pre>
     * (x1, y1, c) ----- (x2, y2, c)
     * </pre>
     */
    public static void line(final Matrix4fc positionMatrix, final MultiDrawBatchDataHolder multiDrawBatchDataHolder, final float x1, final float y1, final float x2, final float y2, final float width, final int c) {
        line(positionMatrix, multiDrawBatchDataHolder, x1, y1, 0F, x2, y2, 0F, width, c, c);
    }

    /**
     * <pre>
     * (x1, y1, z1, c) ----- (x2, y2, z2, c)
     * </pre>
     */
    public static void line(final Matrix4fc positionMatrix, final MultiDrawBatchDataHolder multiDrawBatchDataHolder, final float x1, final float y1, final float z1, final float x2, final float y2, final float z2, final float width, final int c) {
        line(positionMatrix, multiDrawBatchDataHolder, x1, y1, z1, x2, y2, z2, width, c, c);
    }

    /**
     * <pre>
     * (x1, y1, c1) ----- (x2, y2, c2)
     * </pre>
     */
    public static void line(final Matrix4fc positionMatrix, final MultiDrawBatchDataHolder multiDrawBatchDataHolder, final float x1, final float y1, final float x2, final float y2, final float width, final int c1, final int c2) {
        line(positionMatrix, multiDrawBatchDataHolder, x1, y1, 0F, x2, y2, 0F, width, c1, c2);
    }

    /**
     * <pre>
     * (x1, y1, z1, c1) ----- (x2, y2, z2, c2)
     * </pre>
     */
    public static void line(final Matrix4fc positionMatrix, final MultiDrawBatchDataHolder multiDrawBatchDataHolder, final float x1, final float y1, final float z1, final float x2, final float y2, final float z2, final float width, final int c1, final int c2) {
        final VertexBufferBuilder vertexBufferBuilder = multiDrawBatchDataHolder.getVertexBufferBuilder(DrawBatches.COLOR_LINE);

        vertexBufferBuilder.writeVector3f(positionMatrix, x1, y1, z1).writeColor(c1).writeFloat(width).endVertex();
        vertexBufferBuilder.writeVector3f(positionMatrix, x2, y2, z2).writeColor(c2).writeFloat(width).endVertex();
    }

    public static void _filledCircle(final Matrix4fc positionMatrix, final VertexBufferBuilder vertexBufferBuilder, final float x, final float y, final float z, final float radius, final float degFrom, final float degTo, final int c) {
        _circle(degFrom, degTo, (xc, yc) -> vertexBufferBuilder.writeVector3f(positionMatrix, x + xc * radius, y + yc * radius, z).writeColor(c).endVertex());
    }

    public static void _outlinedCircle(final Matrix4fc positionMatrix, final VertexBufferBuilder vertexBufferBuilder, final float x, final float y, final float z, final float radius, final float w, final float degFrom, final float degTo, final int c) {
        final float innerRadius = radius - w / 2F;
        final float outerRadius = radius + w / 2F;
        _circle(degFrom, degTo, (xc, yc) -> {
            vertexBufferBuilder.writeVector3f(positionMatrix, x + xc * innerRadius, y + yc * innerRadius, z).writeColor(c).endVertex();
            vertexBufferBuilder.writeVector3f(positionMatrix, x + xc * outerRadius, y + yc * outerRadius, z).writeColor(c).endVertex();
        });
    }

    public static void _circle(final float degFrom, final float degTo, final FloatFloatBiConsumer valueConsumer) {
        if (degTo >= degFrom) {
            for (float angle = degTo; angle >= degFrom; angle -= 4F) {
                final float rad = Math.toRadians(angle) - MathUtil.HALF_PI;
                valueConsumer.accept(Math.cos(rad), Math.sin(rad));
            }
        } else {
            for (float angle = degTo; angle <= degFrom; angle += 4F) {
                final float rad = Math.toRadians(angle) - MathUtil.HALF_PI;
                valueConsumer.accept(Math.cos(rad), Math.sin(rad));
            }
        }
        final float radFrom = Math.toRadians(degFrom) - MathUtil.HALF_PI;
        valueConsumer.accept(Math.cos(radFrom), Math.sin(radFrom));
    }

}
