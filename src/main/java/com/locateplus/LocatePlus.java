package com.locateplus;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.datafixers.util.Pair;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.argument.BlockPosArgumentType;
import net.minecraft.command.argument.DimensionArgumentType;
import net.minecraft.command.permission.PermissionPredicate;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.command.argument.RegistryEntryPredicateArgumentType;
import net.minecraft.command.argument.RegistryEntryReferenceArgumentType;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.text.Texts;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.util.List;
import java.util.function.Predicate;

public class LocatePlus implements ModInitializer {
    public static final String MOD_ID = "locateplus";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static final String[] COMPASS = {"North", "North-East", "East", "South-East", "South", "South-West", "West", "North-West"};
    private static LocatePlusConfig config;

    public static LocatePlusConfig config() {
        return config;
    }

    @Override
    public void onInitialize() {
        config = LocatePlusConfig.load();
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            // 1) Our own short alias that never depends on vanilla: /lp ...
            dispatcher.register(addSubcommands(CommandManager.literal("lp").requires(config.locateRequirement()), registryAccess, true));
            // 2) Add our subcommands into vanilla /locate (merges with the existing node)
            dispatcher.register(addSubcommands(CommandManager.literal("locate"), registryAccess, false));
            // 3) Unlock vanilla /locate and give /locate biome the detailed output
            patchVanillaLocate(dispatcher);
        });
        LOGGER.info("Locate+ loaded (unlock_vanilla_locate={}, permission={}, player_permission={})",
                config.unlockVanillaLocate, config.locatePermission, config.playerLocatePermission);
    }

    // ------------------------------------------------------------------ command tree

    private static LiteralArgumentBuilder<ServerCommandSource> addSubcommands(
            LiteralArgumentBuilder<ServerCommandSource> root, CommandRegistryAccess access, boolean includeBiomeSearch) {
        Predicate<ServerCommandSource> playerReq = config.playerRequirement();

        root.then(CommandManager.literal("player").requires(playerReq)
                .then(CommandManager.argument("target", EntityArgumentType.player())
                        .executes(ctx -> locatePlayer(ctx.getSource(), EntityArgumentType.getPlayer(ctx, "target")))));

        root.then(CommandManager.literal("players").requires(playerReq)
                .executes(ctx -> listPlayers(ctx.getSource())));

        // /locate tp <pos> [dimension] – teleport without op (used by the clickable coordinates)
        root.then(CommandManager.literal("tp").requires(config.teleportRequirement())
                .then(CommandManager.argument("pos", BlockPosArgumentType.blockPos())
                        .executes(ctx -> teleport(ctx.getSource(), BlockPosArgumentType.getBlockPos(ctx, "pos"), ctx.getSource().getWorld()))
                        .then(CommandManager.argument("dimension", DimensionArgumentType.dimension())
                                .executes(ctx -> teleport(ctx.getSource(), BlockPosArgumentType.getBlockPos(ctx, "pos"),
                                        DimensionArgumentType.getDimensionArgument(ctx, "dimension"))))));

        root.then(CommandManager.literal("here")
                .executes(ctx -> here(ctx.getSource())));

        root.then(CommandManager.literal("biomeinfo")
                .executes(ctx -> biomeInfoHere(ctx.getSource()))
                .then(CommandManager.argument("biome", RegistryEntryReferenceArgumentType.registryEntry(access, RegistryKeys.BIOME))
                        .executes(ctx -> biomeInfo(ctx.getSource(),
                                RegistryEntryReferenceArgumentType.getRegistryEntry(ctx, "biome", RegistryKeys.BIOME)))));

        if (includeBiomeSearch) {
            // /lp biome <biome> – our own biome search (vanilla /locate biome is patched separately)
            root.then(CommandManager.literal("biome")
                    .then(CommandManager.argument("biome", RegistryEntryPredicateArgumentType.registryEntryPredicate(access, RegistryKeys.BIOME))
                            .executes(ctx -> locateBiome(ctx, "biome"))));
        }
        return root;
    }

    /** Makes vanilla /locate usable without cheats and swaps /locate biome's output for the detailed one. */
    private static void patchVanillaLocate(CommandDispatcher<ServerCommandSource> dispatcher) {
        CommandNode<ServerCommandSource> locate = dispatcher.getRoot().getChild("locate");
        if (locate == null) {
            LOGGER.warn("Vanilla /locate not found; use /lp instead");
            return;
        }
        if (config.unlockVanillaLocate) {
            try {
                setField(locate, "requirement", config.locateRequirement());
            } catch (ReflectiveOperationException | RuntimeException e) {
                LOGGER.warn("Could not unlock vanilla /locate (use /lp instead)", e);
            }
        }
        CommandNode<ServerCommandSource> biome = locate.getChild("biome");
        if (biome != null) {
            for (CommandNode<ServerCommandSource> arg : biome.getChildren()) {
                final String argName = arg.getName();
                try {
                    com.mojang.brigadier.Command<ServerCommandSource> cmd = ctx -> locateBiome(ctx, argName);
                    setField(arg, "command", cmd);
                } catch (ReflectiveOperationException | RuntimeException e) {
                    LOGGER.warn("Could not replace /locate biome output (use /lp biome instead)", e);
                }
            }
        }
    }

    private static void setField(Object target, String name, Object value) throws ReflectiveOperationException {
        Field f = CommandNode.class.getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    // ------------------------------------------------------------------ commands

    private static int locatePlayer(ServerCommandSource src, ServerPlayerEntity target) {
        ServerWorld world = (ServerWorld) target.getEntityWorld();
        BlockPos pos = BlockPos.ofFloored(target.getX(), target.getY(), target.getZ());
        RegistryEntry<Biome> biome = world.getBiome(pos);

        MutableText msg = header("Player: " + target.getName().getString());
        msg.append(line("Position", coords(pos, world)));
        msg.append(line("Dimension", Text.literal(dimensionName(world.getRegistryKey())).formatted(Formatting.WHITE)));
        msg.append(line("Biome", biomeName(biome.getIdAsString())));
        msg.append(line("Game mode", Text.literal(target.interactionManager.getGameMode().getId()).formatted(Formatting.WHITE)));
        msg.append(line("Health", Text.literal(String.format("%.1f / %.1f", target.getHealth(), target.getMaxHealth())).formatted(Formatting.WHITE)));
        Text other = otherDimensionCoords(world.getRegistryKey(), pos);
        if (other != null) msg.append(line(otherDimLabel(world.getRegistryKey()), other));
        msg.append(distanceLine(src, world, pos));
        send(src, msg);
        return 1;
    }

    private static int listPlayers(ServerCommandSource src) {
        List<ServerPlayerEntity> players = src.getServer().getPlayerManager().getPlayerList();
        MutableText msg = header("Online players (" + players.size() + ")");
        for (ServerPlayerEntity p : players) {
            ServerWorld world = (ServerWorld) p.getEntityWorld();
            BlockPos pos = BlockPos.ofFloored(p.getX(), p.getY(), p.getZ());
            msg.append(Text.literal("\n - ").formatted(Formatting.GRAY))
                    .append(Text.literal(p.getName().getString()).formatted(Formatting.AQUA))
                    .append(Text.literal(" " + shortDim(world.getRegistryKey()) + " ").formatted(Formatting.GRAY))
                    .append(coords(pos, world));
        }
        send(src, msg);
        return players.size();
    }

    private static int here(ServerCommandSource src) {
        ServerWorld world = src.getWorld();
        BlockPos pos = BlockPos.ofFloored(src.getPosition());
        MutableText msg = header("You are here");
        msg.append(line("Position", coords(pos, world)));
        msg.append(line("Chunk", Text.literal((pos.getX() >> 4) + ", " + (pos.getZ() >> 4)
                + "  (block " + (pos.getX() & 15) + ", " + (pos.getZ() & 15) + " in chunk)").formatted(Formatting.WHITE)));
        msg.append(line("Dimension", Text.literal(dimensionName(world.getRegistryKey())).formatted(Formatting.WHITE)));
        msg.append(line("Biome", biomeName(world.getBiome(pos).getIdAsString())));
        Text other = otherDimensionCoords(world.getRegistryKey(), pos);
        if (other != null) msg.append(line(otherDimLabel(world.getRegistryKey()), other));
        send(src, msg);
        return 1;
    }

    private static int teleport(ServerCommandSource src, BlockPos pos, ServerWorld world) throws CommandSyntaxException {
        src.getPlayerOrThrow(); // only players can teleport
        String cmd = "execute in " + world.getRegistryKey().getValue() + " run tp @s "
                + (pos.getX() + 0.5) + " " + pos.getY() + " " + (pos.getZ() + 0.5);
        // Run vanilla /tp with full permission for this one command, so no op is needed.
        src.getServer().getCommandManager().parseAndExecute(
                src.withAdditionalPermissions(PermissionPredicate.ALL).withSilent(), cmd);
        send(src, Text.literal("Teleported to " + pos.getX() + ", " + pos.getY() + ", " + pos.getZ()
                + " in " + dimensionName(world.getRegistryKey())).formatted(Formatting.GREEN));
        return 1;
    }

    private static int biomeInfoHere(ServerCommandSource src) {
        BlockPos pos = BlockPos.ofFloored(src.getPosition());
        return biomeInfo(src, src.getWorld().getBiome(pos));
    }

    private static int biomeInfo(ServerCommandSource src, RegistryEntry<Biome> biome) {
        MutableText msg = header("Biome: " + BiomeInfo.prettyName(biome.getIdAsString()));
        appendBiomeDetails(msg, biome);
        send(src, msg);
        return 1;
    }

    private static int locateBiome(CommandContext<ServerCommandSource> ctx, String argName) throws CommandSyntaxException {
        ServerCommandSource src = ctx.getSource();
        RegistryEntryPredicateArgumentType.EntryPredicate<Biome> predicate =
                RegistryEntryPredicateArgumentType.getRegistryEntryPredicate(ctx, argName, RegistryKeys.BIOME);
        ServerWorld world = src.getWorld();
        BlockPos origin = BlockPos.ofFloored(src.getPosition());

        long start = System.nanoTime();
        Pair<BlockPos, RegistryEntry<Biome>> result = world.locateBiome(predicate, origin, config.biomeSearchRadius, 32, 64);
        long ms = (System.nanoTime() - start) / 1_000_000L;

        if (result == null) {
            sendError(src, "Could not find a " + predicate.asString() + " biome within "
                    + config.biomeSearchRadius + " blocks in " + dimensionName(world.getRegistryKey()) + ".");
            return 0;
        }
        BlockPos pos = result.getFirst();
        RegistryEntry<Biome> found = result.getSecond();

        MutableText msg = header("Found " + BiomeInfo.prettyName(found.getIdAsString()));
        msg.append(line("Position", coords(pos, world)));
        msg.append(distanceLine(src, world, pos));
        appendBiomeDetails(msg, found);
        msg.append(Text.literal("\n(searched in " + ms + " ms)").formatted(Formatting.DARK_GRAY));
        send(src, msg);
        return Math.max(1, (int) horizontalDistance(src.getPosition(), pos));
    }

    // ------------------------------------------------------------------ biome details

    private static void appendBiomeDetails(MutableText msg, RegistryEntry<Biome> entry) {
        String id = entry.getIdAsString();
        Biome biome = entry.value();
        BiomeInfo.Entry info = BiomeInfo.get(id);
        float temp = biome.getTemperature();

        msg.append(line("ID", Text.literal(id).formatted(Formatting.GRAY)));
        msg.append(line("About", Text.literal(info.description()).formatted(Formatting.WHITE)));
        msg.append(line("Find here", Text.literal(info.findHere()).formatted(Formatting.WHITE)));
        msg.append(line("Climate", Text.literal(String.format("%s (temperature %.2f)", climate(temp), temp)).formatted(Formatting.WHITE)));
        String weather = !biome.hasPrecipitation() ? "No rain or snow (dry)"
                : temp < 0.15f ? "Snow" : "Rain";
        msg.append(line("Weather", Text.literal(weather).formatted(Formatting.WHITE)));
    }

    private static String climate(float t) {
        if (t < 0.15f) return "Freezing";
        if (t < 0.5f) return "Cold";
        if (t < 0.95f) return "Mild";
        if (t < 1.5f) return "Warm";
        return "Hot";
    }

    // ------------------------------------------------------------------ text helpers

    private static void send(ServerCommandSource src, Text text) {
        if (config.ignoreFeedbackGamerule) {
            // Sent straight to the player as a system message, so it still shows when
            // /gamerule sendCommandFeedback is false. Only the person who ran the command sees it.
            src.sendMessage(text);
        } else {
            // Vanilla behaviour: hidden when sendCommandFeedback is false.
            src.sendFeedback(() -> text, config.broadcastToOps);
        }
    }

    private static void sendError(ServerCommandSource src, String message) {
        if (config.ignoreFeedbackGamerule) {
            src.sendMessage(Text.literal(message).formatted(Formatting.RED));
        } else {
            src.sendError(Text.literal(message));
        }
    }

    private static MutableText header(String title) {
        return Text.literal("== " + title + " ==").formatted(Formatting.GOLD, Formatting.BOLD);
    }

    private static MutableText line(String label, Text value) {
        return Text.literal("\n" + label + ": ").formatted(Formatting.YELLOW).append(value);
    }

    private static MutableText biomeName(String id) {
        return Text.literal(BiomeInfo.prettyName(id)).styled(s -> s
                .withColor(Formatting.GREEN)
                .withHoverEvent(new HoverEvent.ShowText(Text.literal(id + "\n" + BiomeInfo.get(id).description())))
                .withClickEvent(new ClickEvent.SuggestCommand("/locate biomeinfo " + id)));
    }

    /** Green clickable coordinates: click = put a /tp command in chat, plus a [copy] button. */
    private static MutableText coords(BlockPos pos, ServerWorld world) {
        String xyz = pos.getX() + " " + pos.getY() + " " + pos.getZ();
        String tp = "/locate tp " + xyz + " " + world.getRegistryKey().getValue();
        MutableText c = Texts.bracketed(Text.literal(pos.getX() + ", " + pos.getY() + ", " + pos.getZ()))
                .styled(s -> s.withColor(Formatting.GREEN)
                        .withClickEvent(new ClickEvent.SuggestCommand(tp))
                        .withHoverEvent(new HoverEvent.ShowText(Text.literal("Click to teleport here (no op needed)"))));
        MutableText copy = Text.literal(" [copy]").styled(s -> s.withColor(Formatting.GRAY)
                .withClickEvent(new ClickEvent.CopyToClipboard(xyz))
                .withHoverEvent(new HoverEvent.ShowText(Text.literal("Copy \"" + xyz + "\" to clipboard"))));
        return c.append(copy);
    }

    private static Text distanceLine(ServerCommandSource src, ServerWorld targetWorld, BlockPos target) {
        if (src.getWorld().getRegistryKey() != targetWorld.getRegistryKey()) {
            return line("Distance", Text.literal("(different dimension)").formatted(Formatting.GRAY));
        }
        Vec3d from = src.getPosition();
        double dist = horizontalDistance(from, target);
        double dx = target.getX() + 0.5 - from.x;
        double dz = target.getZ() + 0.5 - from.z;
        double bearing = (Math.toDegrees(Math.atan2(dx, -dz)) + 360.0) % 360.0; // 0 = north (-Z)
        String dir = COMPASS[(int) Math.round(bearing / 45.0) % 8];
        int dy = target.getY() - (int) Math.floor(from.y);
        String vertical = dy == 0 ? "" : String.format(", %d blocks %s", Math.abs(dy), dy > 0 ? "up" : "down");
        return line("Distance", Text.literal(String.format("%,d blocks %s%s", Math.round(dist), dir, vertical)).formatted(Formatting.WHITE));
    }

    private static double horizontalDistance(Vec3d from, BlockPos to) {
        double dx = to.getX() + 0.5 - from.x;
        double dz = to.getZ() + 0.5 - from.z;
        return Math.sqrt(dx * dx + dz * dz);
    }

    private static Text otherDimensionCoords(RegistryKey<World> dim, BlockPos pos) {
        if (dim == World.OVERWORLD) {
            return Text.literal((pos.getX() / 8) + ", " + pos.getY() + ", " + (pos.getZ() / 8)).formatted(Formatting.LIGHT_PURPLE);
        }
        if (dim == World.NETHER) {
            return Text.literal((pos.getX() * 8) + ", " + pos.getY() + ", " + (pos.getZ() * 8)).formatted(Formatting.LIGHT_PURPLE);
        }
        return null;
    }

    private static String otherDimLabel(RegistryKey<World> dim) {
        return dim == World.OVERWORLD ? "Nether portal spot" : "Overworld equivalent";
    }

    private static String dimensionName(RegistryKey<World> dim) {
        if (dim == World.OVERWORLD) return "Overworld";
        if (dim == World.NETHER) return "Nether";
        if (dim == World.END) return "The End";
        return dim.getValue().toString();
    }

    private static String shortDim(RegistryKey<World> dim) {
        if (dim == World.OVERWORLD) return "[OW]";
        if (dim == World.NETHER) return "[Nether]";
        if (dim == World.END) return "[End]";
        return "[" + dim.getValue().getPath() + "]";
    }
}
