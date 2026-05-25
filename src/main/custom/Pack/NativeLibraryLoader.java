package Pack;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public final class NativeLibraryLoader {
    private static volatile boolean loaded = false;

    private NativeLibraryLoader() {
    }

    public static synchronized void ensureLoaded() {
        if (loaded) {
            return;
        }

        String libName = "ParticleSystem";
        try {
            System.loadLibrary(libName);
            loaded = true;
            return;
        } catch (UnsatisfiedLinkError ignored) {
            // Try fallback paths below.
        }

        String mapped = System.mapLibraryName(libName);
        String baseDir = System.getProperty("user.dir");
        Path[] candidates = new Path[] {
            Paths.get(baseDir, "target", "native", mapped),
            Paths.get(baseDir, "src", "resources", mapped),
            Paths.get(baseDir, "src", "c++", mapped),
            Paths.get(baseDir, mapped)
        };

        for (Path candidate : candidates) {
            if (!Files.exists(candidate)) {
                continue;
            }
            try {
                System.load(candidate.toAbsolutePath().toString());
                loaded = true;
                return;
            } catch (UnsatisfiedLinkError ignored) {
                // Keep trying remaining candidates.
            }
        }

        throw new RuntimeException(
            "Native library failed to load from java.library.path or fallback paths. Expected: " + mapped
        );
    }
}
