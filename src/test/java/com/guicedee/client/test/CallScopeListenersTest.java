package com.guicedee.client.test;

import com.google.inject.Guice;
import com.google.inject.Scope;
import com.guicedee.client.IGuiceContext;
import com.guicedee.client.scopes.CallScoper;
import com.guicedee.client.services.lifecycle.IOnCallScopeEnter;
import com.guicedee.client.services.lifecycle.IOnCallScopeExit;
import io.vertx.core.Vertx;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class CallScopeListenersTest {
    @Test
    void emptyDiscoveryDoesNotBootstrapAndLateListenersKeepTheirInjectionScope() throws Exception {
        var previousContexts = new HashMap<>(IGuiceContext.contexts);
        var previousClasses = new HashMap<>(IGuiceContext.loaderClasses);
        var scoper = new CallScoper(); // Register context-local slots before Vert.x creates contexts.
        var vertx = Vertx.vertx();
        try {
            IGuiceContext.contexts.clear();
            IGuiceContext.loaderClasses.put(IOnCallScopeEnter.class.getName(), Set.of());
            IGuiceContext.loaderClasses.put(IOnCallScopeExit.class.getName(), Set.of());
            Enter.instances.set(0);
            Enter.calls.set(0);
            Exit.instances.set(0);
            Exit.calls.set(0);
            CompletableFuture<Void> result = new CompletableFuture<>();
            vertx.getOrCreateContext().runOnContext(ignored -> {
                try {
                    scoper.enter();
                    scoper.exit();
                    assertTrue(IGuiceContext.contexts.isEmpty());

                    var injector = Guice.createInjector(binder -> {
                        binder.bind(Enter.class).toProvider(Enter::new);
                        binder.bind(Exit.class).toProvider(Exit::new);
                    });
                    IGuiceContext.contexts.put("default", (IGuiceContext) Proxy.newProxyInstance(
                            IGuiceContext.class.getClassLoader(),
                            new Class<?>[] {IGuiceContext.class},
                            (proxy, method, args) -> {
                                if (method.getName().equals("inject")) return injector;
                                if (method.getName().equals("injectorForLookup"))
                                    return InvocationHandler.invokeDefault(proxy, method, args);
                                throw new AssertionError("Unexpected context lookup: " + method.getName());
                            }));
                    IGuiceContext.loaderClasses.put(IOnCallScopeEnter.class.getName(), Set.of(Enter.class));
                    IGuiceContext.loaderClasses.put(IOnCallScopeExit.class.getName(), Set.of(Exit.class));
                    for (int i = 0; i < 2; i++) {
                        scoper.enter();
                        scoper.exit();
                    }
                    assertEquals(2, Enter.instances.get());
                    assertEquals(2, Exit.instances.get());
                    assertEquals(2, Enter.calls.get());
                    assertEquals(2, Exit.calls.get());
                    assertFalse(scoper.isStartedScope());

                    Enter.failing = true;
                    assertThrows(AssertionError.class, scoper::enter);
                    assertFalse(scoper.isStartedScope());
                    Enter.failing = false;

                    scoper.enter();
                    Exit.failing = true;
                    assertThrows(AssertionError.class, scoper::exit);
                    assertFalse(scoper.isStartedScope());
                    result.complete(null);
                } catch (Throwable failure) {
                    result.completeExceptionally(failure);
                }
            });
            result.get(5, TimeUnit.SECONDS);
        } finally {
            Enter.failing = false;
            Exit.failing = false;
            vertx.close().toCompletionStage().toCompletableFuture().get(5, TimeUnit.SECONDS);
            IGuiceContext.contexts.clear();
            IGuiceContext.contexts.putAll(previousContexts);
            IGuiceContext.loaderClasses.clear();
            IGuiceContext.loaderClasses.putAll(previousClasses);
        }
    }

    public static class Enter implements IOnCallScopeEnter<Enter> {
        static final AtomicInteger instances = new AtomicInteger();
        static final AtomicInteger calls = new AtomicInteger();
        static boolean failing;

        public Enter() {
            instances.incrementAndGet();
        }

        @Override
        public void onScopeEnter(Scope scope) {
            if (failing) throw new AssertionError("Scope entry listener failed");
            calls.incrementAndGet();
        }
    }

    public static class Exit implements IOnCallScopeExit<Exit> {
        static final AtomicInteger instances = new AtomicInteger();
        static final AtomicInteger calls = new AtomicInteger();
        static boolean failing;

        public Exit() {
            instances.incrementAndGet();
        }

        @Override
        public void onScopeExit() {
            if (failing) throw new AssertionError("Scope exit listener failed");
            calls.incrementAndGet();
        }
    }
}
