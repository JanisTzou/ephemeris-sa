package com.singulariti.os.ephemeris;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

final class Sampler {
    private Sampler() {
    }

    static <T> List<T> sample(Instant start, Instant end, Duration step, Function<Instant, T> observe) {
        Objects.requireNonNull(start, "start");
        Objects.requireNonNull(end, "end");
        Objects.requireNonNull(step, "step");
        Objects.requireNonNull(observe, "observe");
        if (start.isAfter(end)) throw new IllegalArgumentException("Start must not follow end");
        if (step.isNegative() || step.isZero()) throw new IllegalArgumentException("Step must be positive");

        List<T> results = new ArrayList<>();
        Instant t = start;
        while (t.isBefore(end)) {
            results.add(observe.apply(t));
            if (step.compareTo(Duration.between(t, end)) >= 0) break;
            t = t.plus(step);
        }
        results.add(observe.apply(end));
        return Collections.unmodifiableList(results);
    }
}
