package buildabrain;

import java.util.*;

/**
 * Visuospatial sketchpad:
 * - limited store for VISUAL/spatial information
 */
public class VisuospatialSketchpad implements WorkingMemoryComponent {

    private final int capacity;
    private final List<MemoryTrace> buffer = new ArrayList<>();
    private final double decayRatePerTick;

    public VisuospatialSketchpad(int capacity, double decayRatePerTick) {
        this.capacity = capacity;
        this.decayRatePerTick = decayRatePerTick;
    }

    @Override
    public void encode(MemoryTrace trace) {
        if (trace.getModality() != MemoryModality.VISUAL) return;

        if (buffer.size() >= capacity) {
            buffer.sort(Comparator.comparingDouble(MemoryTrace::getStrength));
            buffer.remove(0);
        }
        buffer.add(trace);
    }

    @Override
    public Optional<MemoryTrace> retrieve(String prompt) {
        for (MemoryTrace t : buffer) {
            if (t.matchesPrompt(prompt)) {
                t.rehearse(0.1);
                return Optional.of(t);
            }
        }
        return Optional.empty();
    }

    @Override
    public void tick() {
        Iterator<MemoryTrace> it = buffer.iterator();
        while (it.hasNext()) {
            MemoryTrace t = it.next();
            t.decayTick(decayRatePerTick);
            if (t.isForgotten(0.05)) {
                it.remove();
            }
        }
    }

    @Override
    public String toString() {
        return "VisuospatialSketchpad{" +
                "buffer=" + buffer +
                '}';
    }
}
