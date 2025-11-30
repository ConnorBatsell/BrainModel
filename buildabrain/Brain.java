package buildabrain;

/**
 * High-level "brain" object that the user interacts with.
 * This is the interface you can describe in your project report:
 * - User can input information (encode memory).
 * - Later, they can prompt the brain and see if it was remembered.
 */
public class Brain {

    private final CentralExecutive centralExecutive;

    public Brain() {
        // You can tweak capacities & decay rates to tune realism.
        PhonologicalLoop pl = new PhonologicalLoop(5, 0.10);
        VisuospatialSketchpad vs = new VisuospatialSketchpad(4, 0.08);
        EpisodicBuffer eb = new EpisodicBuffer(3, 0.06);
        LongTermMemory ltm = new LongTermMemory(0.01);

        this.centralExecutive = new CentralExecutive(pl, vs, eb, ltm);
    }

    /**
     * User-facing method: "store" something in the brain.
     */
    public void encodeExperience(String content, String cue, MemoryModality modality) {
        centralExecutive.perceive(content, cue, modality);
    }

    /**
     * User-facing method: prompt the brain and see if it remembers.
     */
    public MemorySearchResult promptBrain(String prompt) {
        return centralExecutive.recall(prompt);
    }

    /**
     * Simulate time passing to allow forgetting.
     */
    public void passTime(int ticks) {
        for (int i = 0; i < ticks; i++) {
            centralExecutive.tick();
        }
    }
}
