/*
 * Copyright (C) 2017 GedMarc
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package com.guicedee.client.services.lifecycle;

import com.guicedee.client.services.IDefaultService;

/**
 * Pre-destroy lifecycle hook for client shutdown.
 * <p>
 * Purpose: release resources and stop background work before the injector is torn down.
 * Trigger: invoked during {@link com.guicedee.client.IGuiceContext#destroy()}.
 * Order: ascending {@link #shutdownSortOrder()}, defaulting to sortOrder().
 * Idempotency: implementations should be safe to invoke once and tolerate repeated calls.
 *
 * @author GedMarc
 * @param <J> the implementing pre-destroy type
 * @since 15 May 2017
 */
public interface IGuicePreDestroy<J extends IGuicePreDestroy<J>> extends IDefaultService<J> {
    /**
     * Executes the pre-destroy logic.
     */
    void onDestroy();

    /** Allows infrastructure to start early and stop late without changing existing hooks. */
    default Integer shutdownSortOrder() {
        return sortOrder();
    }
}
