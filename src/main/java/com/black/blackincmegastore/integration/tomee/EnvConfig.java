package com.black.blackincmegastore.integration.tomee;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public final class EnvConfig {

    private static Map<String, String> fileValues;

    private EnvConfig() {}

    public static String get(String key) {
        String v = System.getenv(key);
        if (isBlank(v)) v = System.getProperty(key);
        if (isBlank(v)) v = fromFile().get(key);
        if (isBlank(v)) {
            throw new IllegalStateException(
                    "Missing '" + key + "' (not in environment, -D options, or a .env file)");
        }
        return v;
    }

    private static synchronized Map<String, String> fromFile() {
        if (fileValues == null) fileValues = load();
        return fileValues;
    }

    private static Map<String, String> load() {
        Map<String, String> map = new HashMap<>();
        Path file = locate();
        if (file == null) return map;
        try {
            for (String raw : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                String line = raw.strip();
                if (line.isEmpty() || line.startsWith("#")) continue;
                int eq = line.indexOf('=');
                if (eq < 1) continue;
                String k = line.substring(0, eq).strip();
                String v = line.substring(eq + 1).strip();
                if (v.length() >= 2 && ((v.startsWith("\"") && v.endsWith("\""))
                        || (v.startsWith("'") && v.endsWith("'")))) {
                    v = v.substring(1, v.length() - 1);
                }
                map.put(k, v);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + file, e);
        }
        return map;
    }

    private static Path locate() {
        // اختیاری: مسیر صریح با STORE_ENV_FILE
        String explicit = System.getenv("STORE_ENV_FILE");
        if (isBlank(explicit)) explicit = System.getProperty("STORE_ENV_FILE");
        if (!isBlank(explicit) && Files.isRegularFile(Path.of(explicit))) return Path.of(explicit);

        // از محل کلاس‌ها بالا برو تا .env پیدا بشه
        try {
            Path p = Path.of(EnvConfig.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI());
            for (int i = 0; i < 8 && p != null; i++, p = p.getParent()) {
                Path candidate = p.resolve(".env");
                if (Files.isRegularFile(candidate)) return candidate;
            }
        } catch (Exception ignored) { }
        return null;
    }

    private static boolean isBlank(String s) { return s == null || s.isBlank(); }
}