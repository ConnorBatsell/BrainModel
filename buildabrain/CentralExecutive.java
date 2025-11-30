package buildabrain;

import java.util.Optional;

/**
 * Central Executive:
 * - decides where to send incoming information (to which working memory subsystem)
 * - decides when to promote items into long-term memory
 * - coordinates retrieval attempts
 *
 * This ties together the "Mind & Brain" structure with the memory processes.
 */
public class CentralExecutive {

    private final PhonologicalLoop phonologicalLoop;
    private final VisuospatialSketchpad visuospatialSketchpad;
    private final EpisodicBuffer episodicBuffer;
    private final LongTermMemory longTermMemory;

    // threshold above which a WM trace gets encoded into LTM
    private final double ltmEncodingThreshold = 0.8;

    public CentralExecutive(
            PhonologicalLoop phonologicalLoop,
            VisuospatialSketchpad visuospatialSketchpad,
            EpisodicBuffer episodicBuffer,
            LongTermMemory longTermMemory) {

        this.phonologicalLoop = phonologicalLoop;
        this.visuospatialSketchpad = visuospatialSketchpad;
        this.episodicBuffer = episodicBuffer;
        this.longTermMemory = longTermMemory;
    }

    /**
     * Perceive new information and route it into the appropriate working-memory system.
     */
    public void perceive(String content, String cue, MemoryModality modality) {
        MemoryTrace trace = new MemoryTrace(content, cue, modality, 0.7);

        switch (modality) {
            case VERBAL -> phonologicalLoop.encode(trace);
            case VISUAL -> visuospatialSketchpad.encode(trace);
            case EPISODIC -> episodicBuffer.encode(trace);
        }
    }

    /**
     * Try to recall something based on a prompt.
     * Search order: working memory systems first, then long-term memory.
     */
    public MemorySearchResult recall(String prompt) {
        Optional<MemoryTrace> fromPL = phonologicalLoop.retrieve(prompt);
        if (fromPL.isPresent()) {
            maybePromoteToLTM(fromPL.get());
            return new MemorySearchResult(true, "Phonological Loop (working memory)", fromPL.get());
        }

        Optional<MemoryTrace> fromVS = visuospatialSketchpad.retrieve(prompt);
        if (fromVS.isPresent()) {
            maybePromoteToLTM(fromVS.get());
            return new MemorySearchResult(true, "Visuospatial Sketchpad (working memory)", fromVS.get());
        }

        Optional<MemoryTrace> fromEB = episodicBuffer.retrieve(prompt);
        if (fromEB.isPresent()) {
            maybePromoteToLTM(fromEB.get());
            return new MemorySearchResult(true, "Episodic Buffer (working memory)", fromEB.get());
        }

        Optional<MemoryTrace> fromLTM = longTermMemory.retrieve(prompt);
        if (fromLTM.isPresent()) {
            return new MemorySearchResult(true, "Long-Term Memory", fromLTM.get());
        }

        return new MemorySearchResult(false, "None", null);
    }

    /**
     * Single "time step": all subsystems decay a bit.
     * This implements your idea of "forgetting" or memory decay over time.
     */
    public void tick() {
        phonologicalLoop.tick();
        visuospatialSketchpad.tick();
        episodicBuffer.tick();
        longTermMemory.tick();
    }

    /**
     * If a trace gets strong enough in working memory, send it into LTM.
     */
    private void maybePromoteToLTM(MemoryTrace trace) {
        if (trace.getStrength() >= ltmEncodingThreshold) {
            longTermMemory.encode(trace);
        }
    }
}
