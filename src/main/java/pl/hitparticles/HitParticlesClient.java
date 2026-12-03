package pl.hitparticles;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Klientowy mod: gdy uderzasz inną istotę, wokół niej pojawiają się particlesy.
 * Działa tylko u Ciebie (client-side), więc nie trzeba go instalować na serwerze.
 * Ustawienia: config/hitparticles.properties
 */
public class HitParticlesClient implements ClientModInitializer {
    public static final String MOD_ID = "hitparticles";
    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    // Domyślne wartości (nadpisywane plikiem konfiguracyjnym)
    private static ParticleEffect effect = ParticleTypes.TOTEM_OF_UNDYING;
    private static int count = 12;
    private static double speed = 0.15;
    private static double minCharge = 0.0;

    @Override
    public void onInitializeClient() {
        loadConfig();

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClient && entity instanceof LivingEntity target && target.isAlive()) {
                // minCharge > 0: efekt tylko przy (prawie) naładowanym ataku, bez spamu przy klikaniu
                if (player.getAttackCooldownProgress(0.5f) >= minCharge) {
                    spawn(world, target);
                }
            }
            return ActionResult.PASS; // nie ingerujemy w sam atak
        });
    }

    private static void spawn(World world, LivingEntity target) {
        Random random = world.random;
        double spread = target.getWidth() * 1.5;
        for (int i = 0; i < count; i++) {
            double x = target.getX() + (random.nextDouble() - 0.5) * spread;
            double y = target.getBodyY(random.nextDouble());
            double z = target.getZ() + (random.nextDouble() - 0.5) * spread;
            double vx = (random.nextDouble() - 0.5) * speed * 2;
            double vy = (random.nextDouble() - 0.5) * speed * 2;
            double vz = (random.nextDouble() - 0.5) * speed * 2;
            world.addParticle(effect, x, y, z, vx, vy, vz);
        }
    }

    private static void loadConfig() {
        Path path = FabricLoader.getInstance().getConfigDir().resolve(MOD_ID + ".properties");
        Properties props = new Properties();

        if (Files.exists(path)) {
            try (Reader reader = Files.newBufferedReader(path)) {
                props.load(reader);
            } catch (IOException e) {
                LOGGER.warn("Nie udało się wczytać {}: {}", path, e.getMessage());
            }
        } else {
            writeDefaultConfig(path);
        }

        String particleId = props.getProperty("particle", "minecraft:totem_of_undying").trim();
        Identifier id = Identifier.tryParse(particleId);
        if (id != null && Registries.PARTICLE_TYPE.containsId(id)
                && Registries.PARTICLE_TYPE.get(id) instanceof ParticleEffect simple) {
            effect = simple;
        } else {
            LOGGER.warn("Nieznany lub nieobsługiwany particle '{}', używam totem_of_undying", particleId);
        }

        count = clamp((int) parseDouble(props, "count", 12), 1, 200);
        speed = parseDouble(props, "speed", 0.15);
        minCharge = parseDouble(props, "min_charge", 0.0);
    }

    private static double parseDouble(Properties props, String key, double fallback) {
        try {
            return Double.parseDouble(props.getProperty(key, String.valueOf(fallback)).trim());
        } catch (NumberFormatException e) {
            LOGGER.warn("Zła wartość dla '{}', używam {}", key, fallback);
            return fallback;
        }
    }

    private static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }

    private static void writeDefaultConfig(Path path) {
        String text = """
                # Hit Particles - ustawienia
                # particle: dowolny prosty particle, np. minecraft:heart, minecraft:crit,
                #   minecraft:totem_of_undying, minecraft:flame, minecraft:end_rod,
                #   minecraft:soul_fire_flame, minecraft:happy_villager, minecraft:enchant
                particle=minecraft:totem_of_undying
                # ile particli na jedno uderzenie (1-200)
                count=12
                # jak szybko się rozlatują
                speed=0.15
                # 0 = zawsze, 0.9 = tylko przy prawie naładowanym ataku
                min_charge=0.0
                """;
        try (Writer writer = Files.newBufferedWriter(path)) {
            writer.write(text);
        } catch (IOException e) {
            LOGGER.warn("Nie udało się zapisać domyślnej konfiguracji: {}", e.getMessage());
        }
    }
}
