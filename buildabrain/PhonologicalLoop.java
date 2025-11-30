package buildabrain;

import java.util.*;

/**
 * Phonological loop:
 * - holds a limited number of VERBAL memory traces
 * - rehearsal can keep them alive
 */
public class PhonologicalLoop implements WorkingMemoryComponent {

    private final int capacity;
    private final List<MemoryTrace> buffer = new ArrayList<>();
    private final double decayRatePerTick;

    public PhonologicalLoop(int capacity, double decayRatePerTick) {
        this.capacity = capacity;
        this.decayRatePerTick = decayRatePerTick;
    }

    @Override
    public void encode(MemoryTrace trace) {
        if (trace.getModality() != MemoryModality.VERBAL) return;

        if (buffer.size() >= capacity) {
            // Very simple rule: drop the weakest trace (like interference).
            buffer.sort(Comparator.comparingDouble(MemoryTrace::getStrength));
            buffer.remove(0);
        }
        buffer.add(trace);
    }

    @Override
    public Optional<MemoryTrace> retrieve(String prompt) {
        for (MemoryTrace t : buffer) {
            if (t.matchesPrompt(prompt)) {
                // rehearsal effect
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
        return "PhonologicalLoop{" +
                "buffer=" + buffer +
                '}';
    }
}
