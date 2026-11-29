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

import com.guicedee.client.annotations.INotInjectable;
import com.guicedee.client.services.IDefaultService;
import io.vertx.core.Future;

import java.util.List;

/**
 * Pre-startup lifecycle hook for configuring the context before injector creation.
 * <p>
 * Purpose: prepare configuration and environment prior to building the injector.
 * Trigger: invoked during Guice context bootstrap before injector creation.
 * Order: ascending {@link #sortOrder()}, default 100.
 * Idempotency: implementations should be safe to invoke once and tolerate repeated calls.
 *
 * @author GedMarc
 * @param <J> the implementing pre-startup type
 * @since 15 May 2017
 */
@INotInjectable
public interface IGuicePreStartup<J extends IGuicePreStartup<J>> extends IDefaultService<J> {

    /**
     * Executes the pre-startup logic.
     *
     * @return futures representing async startup work
     */
    List<Future<Boolean>> onStartup();

    /**
     * Sort order for startup, default 100.
     *
     * @return the sort order
     */
    @Override
    default Integer sortOrder() {
        return 100;
    }
}
