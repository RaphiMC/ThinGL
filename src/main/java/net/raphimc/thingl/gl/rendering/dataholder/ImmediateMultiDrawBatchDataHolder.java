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
package net.raphimc.thingl.gl.rendering.dataholder;

import net.lenni0451.commons.arrays.ArrayUtils;
import net.raphimc.thingl.ThinGL;
import net.raphimc.thingl.gl.rendering.DrawBatchRenderer;
import net.raphimc.thingl.gl.rendering.upload.DrawBatchDataUploader;
import net.raphimc.thingl.gl.rendering.upload.UploadedDrawBatchData;
import net.raphimc.thingl.rendering.DrawBatch;
import net.raphimc.thingl.rendering.dataholder.DrawBatchDataHolder;
import net.raphimc.thingl.rendering.dataholder.MultiDrawBatchDataHolder;
import net.raphimc.thingl.rendering.preparation.DrawBatchDataPreparer;
import net.raphimc.thingl.rendering.preparation.PreparedDrawBatchData;
import org.joml.Matrix4fc;

public class ImmediateMultiDrawBatchDataHolder extends MultiDrawBatchDataHolder {

    public ImmediateMultiDrawBatchDataHolder() {
    }

    public ImmediateMultiDrawBatchDataHolder(final DrawBatch[] firstOrderedDrawBatches, final DrawBatch[] lastOrderedDrawBatches) {
        super(firstOrderedDrawBatches, lastOrderedDrawBatches);
    }

    @Override
    public void draw(final Matrix4fc modelMatrix) {
        if (this.hasDrawBatches()) {
            for (DrawBatch drawBatch : this.firstOrderedDrawBatches) {
                this.draw(drawBatch, modelMatrix);
            }
            for (DrawBatch drawBatch : this.drawBatches.keySet().toArray(DrawBatch.EMPTY_ARRAY)) {
                if (!ArrayUtils.contains(this.lastOrderedDrawBatches, drawBatch)) {
                    this.draw(drawBatch, modelMatrix);
                }
            }
            for (DrawBatch drawBatch : this.lastOrderedDrawBatches) {
                this.draw(drawBatch, modelMatrix);
            }
        }
    }

    @Override
    public void draw(final DrawBatch drawBatch, final Matrix4fc modelMatrix) {
        final DrawBatchDataHolder drawBatchDataHolder = this.drawBatches.remove(drawBatch);
        if (drawBatchDataHolder != null) {
            this.invalidateCache();
            final PreparedDrawBatchData preparedDrawBatchData = DrawBatchDataPreparer.prepareDrawBatchData(drawBatch, drawBatchDataHolder);
            final UploadedDrawBatchData uploadedDrawBatchData = DrawBatchDataUploader.uploadTemporary(preparedDrawBatchData);
            DrawBatchDataPreparer.freePreparedDrawBatchData(preparedDrawBatchData);
            DrawBatchRenderer.render(uploadedDrawBatchData, modelMatrix);
            DrawBatchDataUploader.freeTemporaryData(uploadedDrawBatchData);
        }
    }

    @Override
    protected DrawBatchDataHolder createDrawBatchDataHolder(final DrawBatch drawBatch) {
        return new DrawBatchDataHolder(ThinGL.memoryBufferPool()::borrowMemoryBuffer, ThinGL.memoryBufferPool()::returnMemoryBuffer);
    }

}
