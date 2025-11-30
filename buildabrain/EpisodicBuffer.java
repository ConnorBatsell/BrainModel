package buildabrain;

import java.util.*;

/**
 * Episodic buffer:
 * - integrates different modalities into "episodes"
 * - here we just store EPISODIC traces
 */
public class EpisodicBuffer implements WorkingMemoryComponent {

    private final int capacity;
    private final List<MemoryTrace> episodes = new ArrayList<>();
    private final double decayRatePerTick;

    public EpisodicBuffer(int capacity, double decayRatePerTick) {
        this.capacity = capacity;
        this.decayRatePerTick = decayRatePerTick;
    }

    @Override
    public void encode(MemoryTrace trace) {
        if (trace.getModality() != MemoryModality.EPISODIC) return;

        if (episodes.size() >= capacity) {
            episodes.sort(Comparator.comparingDouble(MemoryTrace::getStrength));
            episodes.remove(0);
        }
        episodes.add(trace);
    }

    @Override
    public Optional<MemoryTrace> retrieve(String prompt) {
        for (MemoryTrace t : episodes) {
            if (t.matchesPrompt(prompt)) {
                t.rehearse(0.15); // episodes get a nice boost
                return Optional.of(t);
            }
        }
        return Optional.empty();
    }

    @Override
    public void tick() {
        Iterator<MemoryTrace> it = episodes.iterator();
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
        return "EpisodicBuffer{" +
                "episodes=" + episodes +
                '}';
    }
}
