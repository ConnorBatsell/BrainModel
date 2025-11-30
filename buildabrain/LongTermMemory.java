package buildabrain;

import java.util.*;

/**
 * Very simplified long-term memory store:
 * - uses a map of cue → list of traces
 * - decays very slowly compared to working memory (but can still forget)
 */
public class LongTermMemory {

    private final Map<String, List<MemoryTrace>> store = new HashMap<>();
    private final double decayRatePerTick;

    public LongTermMemory(double decayRatePerTick) {
        this.decayRatePerTick = decayRatePerTick;
    }

    /**
     * Encode a memory into LTM (e.g., after enough rehearsal).
     */
    public void encode(MemoryTrace trace) {
        String key = trace.getCue();
        store.computeIfAbsent(key, k -> new ArrayList<>()).add(trace);
    }

    /**
     * Try to retrieve by prompt. We search keys and contents.
     */
    public Optional<MemoryTrace> retrieve(String prompt) {
        String p = prompt.toLowerCase();

        // exact cue match first
        List<MemoryTrace> byCue = store.get(p);
        if (byCue != null && !byCue.isEmpty()) {
            MemoryTrace strongest = byCue.stream()
                    .max(Comparator.comparingDouble(MemoryTrace::getStrength))
                    .orElse(null);
            if (strongest != null && !strongest.isForgotten(0.05)) {
                strongest.rehearse(0.1);
                return Optional.of(strongest);
            }
        }

        // fuzzy search across everything
        MemoryTrace best = null;
        double bestStrength = 0.0;
        for (List<MemoryTrace> list : store.values()) {
            for (MemoryTrace t : list) {
                if (t.matchesPrompt(p) && t.getStrength() > bestStrength) {
                    best = t;
                    bestStrength = t.getStrength();
                }
            }
        }
        if (best != null && !best.isForgotten(0.05)) {
            best.rehearse(0.05);
            return Optional.of(best);
        }
        return Optional.empty();
    }

    public void tick() {
        // slow decay
        for (List<MemoryTrace> list : store.values()) {
            Iterator<MemoryTrace> it = list.iterator();
            while (it.hasNext()) {
                MemoryTrace t = it.next();
                t.decayTick(decayRatePerTick);
                if (t.isForgotten(0.01)) {
                    it.remove();
                }
            }
        }
    }

    @Override
    public String toString() {
        return "LongTermMemory{" +
                "storeSize=" + store.size() +
                '}';
    }
}
