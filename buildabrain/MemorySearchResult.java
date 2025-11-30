package buildabrain;

/**
 * A wrapper for "did the brain remember this or not?",
 * plus where it came from and what was recalled.
 */
public class MemorySearchResult {

    private final boolean remembered;
    private final String location;  // "phonological loop", "LTM", etc.
    private final MemoryTrace trace;

    public MemorySearchResult(boolean remembered, String location, MemoryTrace trace) {
        this.remembered = remembered;
        this.location = location;
        this.trace = trace;
    }

    public boolean isRemembered() {
        return remembered;
    }

    public String getLocation() {
        return location;
    }

    public MemoryTrace getTrace() {
        return trace;
    }

    @Override
    public String toString() {
        if (!remembered) {
            return "No memory found for that prompt (it may have been forgotten).";
        }
        return "Remembered from " + location + ": " + trace;
    }
}
