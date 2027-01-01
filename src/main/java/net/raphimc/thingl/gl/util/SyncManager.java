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
package net.raphimc.thingl.gl.util;

import it.unimi.dsi.fastutil.Pair;
import net.raphimc.thingl.ThinGL;
import net.raphimc.thingl.gl.resource.query.Query;
import net.raphimc.thingl.gl.resource.sync.FenceSync;

import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;
import java.util.function.Consumer;

public class SyncManager {

    private final List<Pair<FenceSync, Consumer<FenceSync>>> pendingFenceSyncs = new ArrayList<>();
    private final List<Pair<Query, Consumer<Query>>> pendingQueries = new ArrayList<>();

    public SyncManager() {
        ThinGL.get().addFrameFinishedCallback(() -> {
            final ListIterator<Pair<FenceSync, Consumer<FenceSync>>> fenceSyncIterator = this.pendingFenceSyncs.listIterator();
            while (fenceSyncIterator.hasNext()) {
                final Pair<FenceSync, Consumer<FenceSync>> pair = fenceSyncIterator.next();
                if (pair.key().isSignaled()) {
                    pair.value().accept(pair.key());
                    fenceSyncIterator.remove();
                }
            }
            final ListIterator<Pair<Query, Consumer<Query>>> queryIterator = this.pendingQueries.listIterator();
            while (queryIterator.hasNext()) {
                final Pair<Query, Consumer<Query>> pair = queryIterator.next();
                if (pair.key().isResultAvailable()) {
                    pair.value().accept(pair.key());
                    queryIterator.remove();
                }
            }
        });
    }

    public void runWhenFenceSyncSignaled(final FenceSync fenceSync, final Consumer<FenceSync> callback) {
        ThinGL.get().assertOnRenderThread();
        this.pendingFenceSyncs.add(Pair.of(fenceSync, callback));
    }

    public void runWhenQueryResultAvailable(final Query query, final Consumer<Query> callback) {
        ThinGL.get().assertOnRenderThread();
        this.pendingQueries.add(Pair.of(query, callback));
    }

    public int getPendingFenceSyncsCount() {
        return this.pendingFenceSyncs.size();
    }

    public int getPendingQueriesCount() {
        return this.pendingQueries.size();
    }

}
