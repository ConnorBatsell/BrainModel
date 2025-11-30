package buildabrain;

import java.util.Optional;

/**
 * Common interface for working memory subsystems:
 * - PhonologicalLoop (verbal)
 * - VisuospatialSketchpad (visual)
 * - EpisodicBuffer (integrated episodes)
 *
 * Inspired by Baddeley & Hitch.
 */
public interface WorkingMemoryComponent {

    void encode(MemoryTrace trace);

    /**
     * Try to retrieve a trace that matches the cue/prompt.
     */
    Optional<MemoryTrace> retrieve(String prompt);

    /**
     * Advance time one "tick" to allow forgetting.
     */
    void tick();
}
