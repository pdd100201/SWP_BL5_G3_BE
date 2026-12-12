package com.koreanlearning.api;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

class FeatureArchitectureTest {
    private static final Pattern FEATURE = Pattern.compile("com\\.koreanlearning\\.api\\.features\\.([a-z]+)\\.");
    private static final Pattern IMPORT = Pattern.compile("import (?:static )?(com\\.koreanlearning\\.api\\.[\\w.]+)");

    @Test
    void featuresUsePublicContractsAndHaveNoDependencyCycles() throws Exception {
        Path project = Path.of(getClass().getProtectionDomain().getCodeSource().getLocation().toURI())
                .getParent().getParent();
        Path source = project.resolve("src/main/java/com/koreanlearning/api");
        for (String legacy : List.of("modules", "common", "config")) {
            assertFalse(Files.exists(source.resolve(legacy)), "Retired package remains: " + legacy);
        }
        Map<String, Set<String>> graph = new HashMap<>();
        try (var files = Files.walk(source)) {
            for (Path file : files.filter(p -> p.toString().endsWith(".java")).toList()) {
                String code = Files.readString(file);
                var declaration = FEATURE.matcher(code.substring(0, code.indexOf(';')));
                String owner = declaration.find() ? declaration.group(1) : null;
                var imports = IMPORT.matcher(code);
                while (imports.find()) {
                    var target = FEATURE.matcher(imports.group(1));
                    if (!target.find()) continue;
                    String dependency = target.group(1);
                    if (owner != null && !owner.equals(dependency)) {
                        assertFalse(imports.group(1).contains(".repository.") || imports.group(1).contains(".impl."),
                                file + " imports feature internals: " + imports.group(1));
                        graph.computeIfAbsent(owner, key -> new HashSet<>()).add(dependency);
                    }
                    assertFalse(source.relativize(file).startsWith("shared"), "Shared depends on a feature: " + file);
                }
            }
        }
        for (String feature : graph.keySet()) visit(feature, graph, new HashSet<>());
    }

    private void visit(String feature, Map<String, Set<String>> graph, Set<String> active) {
        assertTrue(active.add(feature), "Feature dependency cycle: " + active + " → " + feature);
        for (String dependency : graph.getOrDefault(feature, Set.of())) visit(dependency, graph, active);
        active.remove(feature);
    }
}
