package com.guicedee.client.scopes.mutiny;

import com.google.inject.Key;
import com.google.inject.Injector;
import com.google.inject.Scopes;
import com.guicedee.client.IGuiceContext;
import com.guicedee.client.scopes.CallScopeProperties;
import com.guicedee.client.scopes.CallScoper;
import io.smallrye.mutiny.Uni;
import io.smallrye.mutiny.infrastructure.UniInterceptor;
import io.smallrye.mutiny.operators.AbstractUni;
import io.smallrye.mutiny.subscription.UniSubscriber;
import io.smallrye.mutiny.subscription.UniSubscription;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReferenceFieldUpdater;
import java.lang.ref.WeakReference;

/**
 * Mutiny {@link UniInterceptor} that propagates {@link com.guicedee.client.scopes.CallScope} state.
 * <p>
 * Captures the current call scope on Uni creation and restores it on subscription.
 */
public class CallScopeUniInterceptor
        implements UniInterceptor {
    /**
     * Creates a new call scope Uni interceptor.
     */
    public CallScopeUniInterceptor() {
    }

    private static final Key<CallScopeProperties> CALL_SCOPE_PROPERTIES_KEY = Key.get(CallScopeProperties.class);

    /**
     * Wraps newly created {@link Uni} instances to carry call scope values across async boundaries.
     *
     * @param uni the created Uni
     * @param <T> the item type
     * @return a Uni with call scope propagation
     */
    @Override
    public <T> Uni<T> onUniCreation(Uni<T> uni) {
        // Avoid re-wrapping if this interceptor already produced the Uni instance
        if (uni instanceof CallScopeAwareUni || INTERCEPTING.get()) {
            return uni;
        }
        INTERCEPTING.set(true);
        try {
            CallScoper callScoper = existingScoper();
            if (callScoper == null) return uni;
            if (callScoper.isStartedScope()) {
                recordTouch(callScoper, "uni-creation@omitted");
            }
            Map<Key<?>, Object> snapshot = captureCallScope(callScoper);
            return new CallScopeAwareUni<>(uni, snapshot);
        } finally {
            INTERCEPTING.set(false);
        }
    }

    private record ResolvedScope(WeakReference<Injector> injector, WeakReference<CallScoper> scoper) {}
    private static volatile ResolvedScope resolvedScope;

    private static CallScoper existingScoper() {
        var context = IGuiceContext.contexts.get("default");
        if (context == null) return null;
        // An existing injector may resolve its scope; Uni creation must never invoke inject().
        Injector injector = context.existingInjector().orElse(null);
        if (injector == null) return null;
        ResolvedScope cached = resolvedScope;
        if (cached != null && cached.injector().get() == injector) {
            CallScoper scoper = cached.scoper().get();
            if (scoper != null) return scoper;
        }
        CallScoper scoper = injector.getInstance(CallScoper.class);
        // Cache only singleton bindings. Custom unscoped providers retain their normal semantics.
        // Weak references must not retain an injector or a scoper across application restarts.
        if (Scopes.isSingleton(injector.getBinding(CallScoper.class))) {
            resolvedScope = new ResolvedScope(new WeakReference<>(injector), new WeakReference<>(scoper));
        }
        return scoper;
    }

    // Retain only the Boolean guard on each thread. Removing it after every operator
    // forces ThreadLocalMap to allocate another entry on the very next Uni.
    private static final ThreadLocal<Boolean> INTERCEPTING = ThreadLocal.withInitial(() -> false);

    /**
     * Captures the scoped values from the active call scope.
     *
     * @param callScoper the call scoper to read from
     * @return a snapshot of scoped values, or an empty map
     */
    private Map<Key<?>, Object> captureCallScope(CallScoper callScoper) {
        if (!callScoper.isStartedScope()) {
            return Collections.emptyMap();
        }
        Map<Key<?>, Object> values = callScoper.getValues();
        if (values == null || values.isEmpty()) {
            return Collections.emptyMap();
        }
        // The common scope contains only CallScopeProperties. Preserve snapshot
        // semantics (including null values) without a HashMap table and entry node.
        if (values.size() == 1) {
            var entry = values.entrySet().iterator().next();
            return Collections.singletonMap(entry.getKey(), entry.getValue());
        }
        return new HashMap<>(values);
    }

    /**
     * Uni wrapper that restores call scope values at subscription time.
     */
    private static final class CallScopeAwareUni<T> extends AbstractUni<T> {
        private final Uni<T> upstream;
        private final Map<Key<?>, Object> capturedValues;

        private CallScopeAwareUni(Uni<T> upstream, Map<Key<?>, Object> capturedValues) {
            this.upstream = upstream;
            this.capturedValues = capturedValues.isEmpty() ? Collections.emptyMap() : capturedValues;
        }

        /**
         * Subscribes while ensuring call scope values are available for the subscription.
         *
         * @param subscriber the downstream subscriber
         */
        @Override
        public void subscribe(UniSubscriber<? super T> subscriber) {
            if (INTERCEPTING.get()) {
                AbstractUni.subscribe(upstream, subscriber);
                return;
            }
            INTERCEPTING.set(true);
            try {
                // During bootstrap or when no Vert.x context exists, skip scope management
                // to avoid failures on non-Vert.x threads (main thread during inject()).
                if (io.vertx.core.Vertx.currentContext() == null) {
                    AbstractUni.subscribe(upstream, subscriber);
                    return;
                }

                CallScoper callScoper = existingScoper();
                if (callScoper == null) {
                    AbstractUni.subscribe(upstream, subscriber);
                    return;
                }
                boolean startedHere = false;

                if (!callScoper.isStartedScope()) {
                    callScoper.enter();
                    startedHere = true;
                    if (!capturedValues.isEmpty()) {
                        callScoper.setValues(capturedValues);
                    }
                    recordTouch(callScoper, "uni-bounce@omitted");
                }

                ScopedUniSubscriber<T> scopedSubscriber = new ScopedUniSubscriber<>(subscriber,
                                                                                    callScoper,
                                                                                    startedHere
                );
                try {
                    recordTouch(callScoper, startedHere ? "uni-bounce@omitted" : "uni-subscribe@omitted");
                    AbstractUni.subscribe(upstream, scopedSubscriber);
                } catch (Throwable t) {
                    if (startedHere) {
                        safeExit(callScoper);
                    }
                    throw t;
                }
            } finally {
                INTERCEPTING.set(false);
            }
        }
    }

    /**
     * Subscriber wrapper that ends the call scope after completion or failure.
     */
    private static final class ScopedUniSubscriber<T> implements UniSubscriber<T> {
        private final UniSubscriber<? super T> delegate;
        private final CallScoper callScoper;
        private final boolean startedScope;
        private final io.vertx.core.Context subscriptionContext;
        private final AtomicBoolean ended;
        private ScopedUniSubscription subscription;

        private ScopedUniSubscriber(UniSubscriber<? super T> delegate, CallScoper callScoper, boolean startedScope) {
            this.delegate = delegate;
            this.callScoper = callScoper;
            this.startedScope = startedScope;
            this.ended = startedScope ? new AtomicBoolean(false) : null;
            this.subscriptionContext = io.vertx.core.Vertx.currentContext();
        }

        /**
         * Wraps the subscription to close the scope on cancel.
         *
         * @param subscription the upstream subscription
         */
        @Override
        public void onSubscribe(UniSubscription subscription) {
            // Even caller-owned scopes need cancellation callbacks on their original context.
            ScopedUniSubscription wrapped = new ScopedUniSubscription(subscription,
                    startedScope ? this : null, subscriptionContext);
            this.subscription = wrapped;
            try {
                delegate.onSubscribe(wrapped);
            } catch (Throwable t) {
                wrapped.complete();
                endScope();
                throw t;
            }
        }

        /**
         * Delegates the item and then closes the scope if it was started locally.
         *
         * @param item the item produced
         */
        @Override
        public void onItem(T item) {
            releaseSubscription();
            try {
                delegate.onItem(item);
            } finally {
                endScope();
            }
        }

        /**
         * Delegates the failure and then closes the scope if it was started locally.
         *
         * @param failure the failure produced
         */
        @Override
        public void onFailure(Throwable failure) {
            releaseSubscription();
            try {
                delegate.onFailure(failure);
            } finally {
                endScope();
            }
        }

        private void releaseSubscription() {
            if (subscription != null) {
                subscription.complete();
                subscription = null;
            }
        }

        /**
         * Ensures scope exit occurs at most once for this subscription.
         */
        private void endScope() {
            if (startedScope && ended.compareAndSet(false, true)) {
                safeExit(callScoper);
            }
        }
    }

    /**
     * Subscription wrapper that invokes a callback on cancel.
     */
    private static final class ScopedUniSubscription implements UniSubscription {
        private record Pending(UniSubscription delegate, ScopedUniSubscriber<?> owner) {}

        private static final AtomicReferenceFieldUpdater<ScopedUniSubscription, Pending> PENDING =
                AtomicReferenceFieldUpdater.newUpdater(ScopedUniSubscription.class, Pending.class, "pending");
        private volatile Pending pending;
        private final io.vertx.core.Context subscriptionContext;

        private ScopedUniSubscription(UniSubscription delegate, ScopedUniSubscriber<?> owner,
                                      io.vertx.core.Context subscriptionContext) {
            this.pending = new Pending(delegate, owner);
            this.subscriptionContext = subscriptionContext;
        }

        private void complete() {
            // Downstream operators may retain this handle until their outer Uni finishes.
            pending = null;
        }

        /**
         * Delegates demand to the upstream subscription.
         *
         * @param n the requested demand
         */
        @Override
        public void request(long n) {
            Pending current = pending;
            if (current != null) current.delegate().request(n);
        }

        /**
         * Cancels upstream and cleans up on the subscription context. Off-context cancellation
         * is asynchronous; repeated cancellation schedules no additional work.
         */
        @Override
        public void cancel() {
            Pending current = PENDING.getAndSet(this, null);
            if (current == null) return;
            Runnable cancellation = () -> {
                try {
                    current.delegate().cancel();
                } finally {
                    if (current.owner() != null) current.owner().endScope();
                }
            };
            // Cleanup may read context-local security state or close a reactive session.
            // Dispatch the entire upstream cancellation before releasing its scope.
            if (io.vertx.core.Vertx.currentContext() == subscriptionContext) {
                cancellation.run();
            } else {
                subscriptionContext.runOnContext(ignored -> cancellation.run());
            }
        }
    }

    /**
     * Attempts to exit the call scope while ignoring state errors.
     *
     * @param callScoper the scoper to exit
     */
    private static void safeExit(CallScoper callScoper) {
        try {
            callScoper.exit();
        } catch (IllegalStateException ignored) {
            // Scope already exited
        }
    }

    /**
     * Records a touch into {@link CallScopeProperties} when available.
     *
     * @param callScoper the scoper containing the properties
     * @param marker     the shared diagnostic marker
     */
    private static void recordTouch(CallScoper callScoper, String marker) {
        CallScopeProperties properties = getCallScopeProperties(callScoper);
        if (properties != null) {
            properties.getTouches().add(marker);
        }
    }

    /**
     * Resolves the call scope properties from the current scoped values.
     *
     * @param callScoper the scoper to inspect
     * @return the properties or null if unavailable
     */
    private static CallScopeProperties getCallScopeProperties(CallScoper callScoper) {
        Map<Key<?>, Object> values = callScoper.getValues();
        if (values == null) {
            return null;
        }
        Object properties = values.get(CALL_SCOPE_PROPERTIES_KEY);
        if (properties instanceof CallScopeProperties) {
            return (CallScopeProperties) properties;
        }
        return null;
    }

}
