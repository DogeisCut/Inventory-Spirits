package io.github.dogeiscut.inventory_spirits.registry;

import net.neoforged.neoforge.common.ModConfigSpec;

public class ISConfig {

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
                AMBIENT_SOUNDS;

        static {
            DISABLE = B.define("disable", false);

            B.push("spawning");
            CREATE_ON_VOID_DEATH = B.define("createOnVoidDeath", true);
            CREATE_FOR_CREATIVE  = B.define("createForCreative", true);
            CREATE_FOR_EMPTY     = B.define("createForEmpty", false);
            B.pop();

            B.push("interaction");
            ALLOW_STEALING    = B.define("allowStealing", true);
            PUNCHABLE         = B.define("punchable", true);
            PUNCH_DROPS_ITEMS = B.define("punchDropsItems", true);
            REQUIRE_SHIFT     = B.define("requireShiftToCollect", true);
            B.pop();

            B.push("physics");
            FLOAT_IN_LAVA  = B.define("floatInLava", true);
            FLOAT_IN_WATER = B.define("floatInWater", false);
            B.pop();

            B.push("effects");
            GLOWING        = B.define("glowing", false);
            AMBIENT_SOUNDS = B.define("ambientSounds", true);
            B.pop();
        }

        public static final ModConfigSpec SPEC = B.build();
    }

    public static final class Client {
        private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();

        public static final ModConfigSpec.BooleanValue PARTICLES;

        static {
            B.push("effects");
            PARTICLES = B.define("particles", true);
            B.pop();
        }

        public static final ModConfigSpec SPEC = B.build();
    }
}