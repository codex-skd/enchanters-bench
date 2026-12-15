package com.skd.enchantersbench;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.fabricmc.loader.api.FabricLoader;

/**
 * Handles the configuration of the mod. The options are stored in a simple JSON file inside the config directory.
 */
public final class EnchantersConfig {

    private static final String COMMENT_PREFIX = "_comment_";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final List<Value<?>> VALUES = new ArrayList<>();

    private static final IntValue BASE_COST = new IntValue("baseCost", 45, 1, 1024,
            "The base cost to use for the enchantment formula.");
    private static final DoubleValue COST_FACTOR = new DoubleValue("costFactor", 1.0, 0.0, 1024.0,
            "A number used when calculating enchantment cost. This number is treated as a % based factor. 0.30 = 30% of the original cost. 1.5 = 150% of the original cost.");
    private static final DoubleValue TREASURE_FACTOR = new DoubleValue("treasureFactor", 4.0, 0.0, 1024.0,
            "A factor used to make treasure enchantments like mending cost more to apply. By default they cost 4X more.");
    private static final DoubleValue CURSE_FACTOR = new DoubleValue("curseFactor", 3.0, 0.0, 1024.0,
            "A factor used to make curse enchantments like vanishing cost more to apply. By default they cost 3X more.");
    private static final DoubleValue FLOATING_BOOK_BONUS = new DoubleValue("floatingBookPower", 1.0, 0.0, 1024.0,
            "The amount of enchantment power a floating book should give. Bookshelves have 1 power.");
    private static final StringListValue BLACKLISTED_ITEMS = new StringListValue("blacklistedItems",
            "A blacklist of items that can't be enchanted with this mod. Format is just itemid.");
    private static final StringListValue BLACKLISTED_ENCHANTMENTS = new StringListValue("blacklistedEnchantments",
            "A blacklist of enchantments that are not available. Format is just enchantmentid.");

    static {

        VALUES.add(BASE_COST);
        VALUES.add(COST_FACTOR);
        VALUES.add(TREASURE_FACTOR);
        VALUES.add(CURSE_FACTOR);
        VALUES.add(FLOATING_BOOK_BONUS);
        VALUES.add(BLACKLISTED_ITEMS);
        VALUES.add(BLACKLISTED_ENCHANTMENTS);
    }

    private EnchantersConfig() {
    }

    /**
     * Reads the config file, creating it with the default values if it is missing or invalid.
     */
    public static void load() {

        final Path file = FabricLoader.getInstance().getConfigDir().resolve(EnchantersBench.MODID + ".json");

        JsonObject root = null;
        boolean rewrite = !Files.exists(file);

        if (!rewrite) {

            try (Reader reader = Files.newBufferedReader(file)) {

                final JsonElement parsed = JsonParser.parseReader(reader);

                if (parsed.isJsonObject()) {

                    root = parsed.getAsJsonObject();
                }

                else {

                    rewrite = true;
                }
            }

            catch (Exception e) {

                EnchantersBench.LOGGER.error("Failed to read Enchanter's Bench config {}, using defaults", file, e);
                rewrite = true;
            }
        }

        if (root == null) {

            root = new JsonObject();
        }

        for (Value<?> value : VALUES) {

            if (!value.load(root)) {

                rewrite = true;
            }
        }

        if (rewrite) {

            try {

                Files.createDirectories(file.getParent());

                final JsonObject output = new JsonObject();

                for (Value<?> value : VALUES) {

                    value.save(output);
                }

                try (Writer writer = Files.newBufferedWriter(file)) {

                    GSON.toJson(output, writer);
                }
            }

            catch (Exception e) {

                EnchantersBench.LOGGER.error("Failed to write Enchanter's Bench config {}", file, e);
            }
        }
    }

    public static int baseCost() {

        return BASE_COST.get();
    }

    public static double costFactor() {

        return COST_FACTOR.get();
    }

    public static double treasureFactor() {

        return TREASURE_FACTOR.get();
    }

    public static double curseFactor() {

        return CURSE_FACTOR.get();
    }

    public static float floatingBookPower() {

        return (float) FLOATING_BOOK_BONUS.get();
    }

    public static List<? extends String> blacklistedItems() {

        return BLACKLISTED_ITEMS.get();
    }

    public static List<? extends String> blacklistedEnchantments() {

        return BLACKLISTED_ENCHANTMENTS.get();
    }

    private abstract static class Value<T> {

        protected final String key;
        protected final String comment;
        protected T value;

        Value(String key, T defaultValue, String comment) {

            this.key = key;
            this.comment = comment;
            this.value = defaultValue;
        }

        abstract boolean load(JsonObject root);

        abstract void save(JsonObject root);
    }

    private static class IntValue extends Value<Integer> {

        private final int min;
        private final int max;

        IntValue(String key, int defaultValue, int min, int max, String comment) {

            super(key, defaultValue, comment);

            this.min = min;
            this.max = max;
        }

        public int get() {

            return this.value;
        }

        @Override
        boolean load(JsonObject root) {

            if (!root.has(this.key) || !root.get(this.key).isJsonPrimitive()) {

                return false;
            }

            try {

                this.value = Math.max(this.min, Math.min(this.max, root.get(this.key).getAsInt()));
                return true;
            }

            catch (Exception e) {

                return false;
            }
        }

        @Override
        void save(JsonObject root) {

            root.addProperty(COMMENT_PREFIX + this.key, this.comment);
            root.addProperty(this.key, this.value);
        }
    }

    private static class DoubleValue extends Value<Double> {

        private final double min;
        private final double max;

        DoubleValue(String key, double defaultValue, double min, double max, String comment) {

            super(key, defaultValue, comment);

            this.min = min;
            this.max = max;
        }

        public double get() {

            return this.value;
        }

        @Override
        boolean load(JsonObject root) {

            if (!root.has(this.key) || !root.get(this.key).isJsonPrimitive()) {

                return false;
            }

            try {

                this.value = Math.max(this.min, Math.min(this.max, root.get(this.key).getAsDouble()));
                return true;
            }

            catch (Exception e) {

                return false;
            }
        }

        @Override
        void save(JsonObject root) {

            root.addProperty(COMMENT_PREFIX + this.key, this.comment);
            root.addProperty(this.key, this.value);
        }
    }

    private static class StringListValue extends Value<List<String>> {

        StringListValue(String key, String comment) {

            super(key, List.of(), comment);
        }

        public List<String> get() {

            return this.value;
        }

        @Override
        boolean load(JsonObject root) {

            if (!root.has(this.key) || !root.get(this.key).isJsonArray()) {

                return false;
            }

            try {

                final List<String> parsed = new ArrayList<>();
                final JsonArray array = root.getAsJsonArray(this.key);

                for (JsonElement element : array) {

                    if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {

                        return false;
                    }

                    parsed.add(element.getAsString());
                }

                this.value = parsed;
                return true;
            }

            catch (Exception e) {

                return false;
            }
        }

        @Override
        void save(JsonObject root) {

            root.addProperty(COMMENT_PREFIX + this.key, this.comment);

            final JsonArray array = new JsonArray();
            this.value.forEach(array::add);
            root.add(this.key, array);
        }
    }
}
