package io.github.dogeiscut.inventory_spirits.registry;

import net.neoforged.neoforge.common.ModConfigSpec;

public class ISConfig {

    public enum ExperienceMode {FULL, VANILLA, DROP}

    public static final class Server {
        private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();

        public static final ModConfigSpec.BooleanValue
                DISABLE,
                CREATE_ON_VOID_DEATH,
                CREATE_FOR_CREATIVE,
                CREATE_FOR_EMPTY,
                ALLOW_STEALING,
                PUNCHABLE,
                PUNCH_DROPS_ITEMS,
                REQUIRE_SHIFT,
                FLOAT_IN_LAVA,
                FLOAT_IN_WATER,
                GLOWING,
                AMBIENT_SOUNDS,
                DISABLE_CURIOS_SUPPORT,
                DISABLE_COSMETIC_ARMOR_REWORKED_SUPPORT,
                DISABLE_SABLE_SUPPORT,
                JADE_SIMPLE_TOOLTIP;

        public static final ModConfigSpec.EnumValue<ExperienceMode> EXPERIENCE_MODE;
        public static final ModConfigSpec.IntValue EXPERIENCE_PERCENT, VANILLA_XP_PER_LEVEL, VANILLA_XP_CAP;

        public static final ModConfigSpec SPEC;

        static {
            DISABLE = B.define("disable", false);

            B.push("spawning");
            CREATE_ON_VOID_DEATH = B.define("createOnVoidDeath", true);
            CREATE_FOR_CREATIVE = B.define("createForCreative", true);
            CREATE_FOR_EMPTY = B.define("createForEmpty", false);
            B.pop();

            B.push("interaction");
            ALLOW_STEALING = B.define("allowStealing", true);
            PUNCHABLE = B.define("punchable", true);
            PUNCH_DROPS_ITEMS = B.define("punchDropsItems", true);
            REQUIRE_SHIFT = B.define("requireShiftToCollect", true);
            B.pop();

            B.push("physics");
            FLOAT_IN_LAVA = B.define("floatInLava", true);
            FLOAT_IN_WATER = B.define("floatInWater", false);
            B.pop();

            B.push("experience");
            EXPERIENCE_MODE = B.defineEnum("experienceMode", ExperienceMode.FULL);
            EXPERIENCE_PERCENT = B.defineInRange("experiencePercent", 100, 0, 100);
            VANILLA_XP_PER_LEVEL = B.defineInRange("vanillaXpPerLevel", 7, 0, 1000);
            VANILLA_XP_CAP = B.defineInRange("vanillaXpCap", 100, 0, Integer.MAX_VALUE);
            B.pop();

            B.push("effects");
            GLOWING = B.define("glowing", false);
            AMBIENT_SOUNDS = B.define("ambientSounds", true);
            B.pop();

            B.push("modSupport");
            B.push("curios");
            DISABLE_CURIOS_SUPPORT = B.define("disableCuriosSupport", false);
            B.pop();
            B.push("cosmeticArmorReworked");
            DISABLE_COSMETIC_ARMOR_REWORKED_SUPPORT = B.define("disableCosmeticArmorReworked", false);
            B.pop();
            B.push("sable");
            DISABLE_SABLE_SUPPORT = B.define("disableSableSupport", false);
            B.pop();
            B.push("jade");
            JADE_SIMPLE_TOOLTIP = B.define("jadeSimpleTooltip", false);
            B.pop();
            B.pop();

            SPEC = B.build();
        }
    }

    public static final class Client {
        private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();

        public static final ModConfigSpec.BooleanValue PARTICLES;

        public static final ModConfigSpec SPEC;

        static {
            B.push("effects");
            PARTICLES = B.define("particles", true);
            B.pop();

            SPEC = B.build();
        }
    }
}