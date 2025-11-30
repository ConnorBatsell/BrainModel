package buildabrain;

import java.util.UUID;

/**
 * A single memory trace.
 * Represents what is stored, how strong it is, and how it can decay over time.
 */
public class MemoryTrace {

    private final String id;
    private final String content;
    private final String cue;          // simple cue/prompt to retrieve by
    private final MemoryModality modality;
    private double strength;           // 0.0 (forgotten) → 1.0 (very strong)
    private int ageTicks;              // how many "time steps" since creation

    public MemoryTrace(String content, String cue, MemoryModality modality, double initialStrength) {
        this.id = UUID.randomUUID().toString();
        this.content = content;
        this.cue = cue == null ? "" : cue.toLowerCase();
        this.modality = modality;
        this.strength = initialStrength;
        this.ageTicks = 0;
    }

    public String getId() {
        return id;
    }

    public String getContent() {
        return content;
    }

    public String getCue() {
        return cue;
    }

    public MemoryModality getModality() {
        return modality;
    }

    public double getStrength() {
        return strength;
    }

    public int getAgeTicks() {
        return ageTicks;
    }

    /**
     * A simple forgetting rule: each tick, strength decays by decayRate.
     */
    public void decayTick(double decayRate) {
        strength = Math.max(0.0, strength - decayRate);
        ageTicks++;
    }

    /**
     * Rehearsal or deliberate recall boosts strength.
     */
    public void rehearse(double boost) {
        strength = Math.min(1.0, strength + boost);
    }

    public boolean isForgotten(double threshold) {
        return strength < threshold;
    }

    /**
     * Simple match: does this memory "respond" to the given prompt?
     */
    public boolean matchesPrompt(String prompt) {
        String p = prompt.toLowerCase();
        return cue.contains(p) || content.toLowerCase().contains(p);
    }

    @Override
    public String toString() {
        return "MemoryTrace{" +
                "content='" + content + '\'' +
                ", cue='" + cue + '\'' +
                ", modality=" + modality +
                ", strength=" + String.format("%.2f", strength) +
                ", ageTicks=" + ageTicks +
                '}';
    }
}
