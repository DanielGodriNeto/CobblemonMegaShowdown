package com.github.yajatkaul.mega_showdown.utils;

import kotlin.Unit;
import kotlin.jvm.functions.Function1;

import java.util.function.Consumer;

/**
 * Cobblemon 1.5.2's {@code Observable.subscribe} only accepts a Kotlin {@code Function1<T, Unit>},
 * so a plain {@code void} method reference no longer fits where it used to.
 */
public final class Observables {
    private Observables() {
    }

    public static <T> Function1<T, Unit> handler(Consumer<T> handler) {
        return event -> {
            handler.accept(event);
            return Unit.INSTANCE;
        };
    }
}
