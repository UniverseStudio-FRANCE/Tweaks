package net.universestudio.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import net.universestudio.Tweaks;
import net.universestudio.api.Home;
import net.universestudio.api.IPluginCommand;
import net.universestudio.utils.TextHelper;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public final class HomeCommand implements IPluginCommand {

    private static final LiteralCommandNode<CommandSourceStack> homesCommand = Commands.literal("homes")
        .requires(context ->
            context.getSender().isOp() ||
                context.getSender().hasPermission("tweaks.*") ||
                context.getSender().hasPermission("tweaks.homes")
        )
        .executes(context -> {
            Entity executor = context.getSource().getExecutor();
            if (executor instanceof Player player) {
                List<Home> homes = Tweaks.getHomeManager().homesCache.get(player.getUniqueId());

                player.sendMessage(TextHelper.prefixMessage("<gray>Your homes</gray>"));
                if (homes == null || homes.isEmpty()) {
                    player.sendMessage(TextHelper.text("<gray>You don't have any saved home</gray>"));
                }
                else {
                    String message = homes.stream()
                        .map(home -> "<gray>-</gray> <dark_aqua>%s</dark_aqua>".formatted(home.name()))
                        .collect(Collectors.joining("\n"));

                    player.sendMessage(TextHelper.text(message));
                }
            }

            return Command.SINGLE_SUCCESS;
        })
        .build();

    private static final LiteralCommandNode<CommandSourceStack> homeCommand = Commands.literal("home")
        .requires(context ->
            context.getSender().isOp() ||
                context.getSender().hasPermission("tweaks.*") ||
                context.getSender().hasPermission("tweaks.home")
        )
        .then(Commands.argument("home", StringArgumentType.word())
            .suggests((context, builder) -> {
                Entity executor = context.getSource().getExecutor();
                if (!(executor instanceof Player player)) {
                    return builder.buildFuture();
                }

                List<Home> homes = Tweaks.getHomeManager().homesCache.get(player.getUniqueId());
                if (homes == null || homes.isEmpty()) {
                    return builder.buildFuture();
                }

                String remaining = builder.getRemainingLowerCase();
                for (Home home : homes) {
                    String name = home.name();
                    if (name.toLowerCase(Locale.ROOT).startsWith(remaining)) {
                        builder.suggest(name);
                    }
                }

                return builder.buildFuture();
            })
            .executes(context -> {
                String home = StringArgumentType.getString(context, "home");
                if (home == null || home.isEmpty()) return Command.SINGLE_SUCCESS;

                Entity executor = context.getSource().getExecutor();
                if (executor instanceof Player player) {
                    List<Home> homes = Tweaks.getHomeManager().homesCache.get(player.getUniqueId());
                    if (homes == null || homes.isEmpty()) {
                        player.sendMessage(TextHelper.prefixMessage("<gray>You don't have any saved home</gray>"));
                        return Command.SINGLE_SUCCESS;
                    }

                    Home existing = homes
                        .stream()
                        .filter(item -> item.name().equals(home))
                        .findFirst()
                        .orElse(null);

                    if (existing == null) {
                        player.sendMessage(TextHelper.prefixMessage("<gray>Could not find <dark_aqua>%s</dark_aqua> home</gray>".formatted(home)));
                    }
                    else {
                        player.sendActionBar(TextHelper.text("<gray>Teleporting to</gray> <dark_aqua>%s</dark_aqua>".formatted(home)));
                        Location location = existing.toLocation();
                        if (player.isInsideVehicle()) player.leaveVehicle();
                        player.teleport(location);
                    }
                }

                return Command.SINGLE_SUCCESS;
            })
        )
        .build();

    private static final LiteralCommandNode<CommandSourceStack> sethomeCommand = Commands.literal("sethome")
        .requires(context ->
            context.getSender().isOp() ||
                context.getSender().hasPermission("tweaks.*") ||
                context.getSender().hasPermission("tweaks.sethome")
        )
        .then(Commands.argument("home", StringArgumentType.word())
            .executes(context -> {
                String home = StringArgumentType.getString(context, "home");
                if (home == null || home.isEmpty()) return Command.SINGLE_SUCCESS;

                Entity executor = context.getSource().getExecutor();
                if (executor instanceof Player player) {
                    List<Home> homes = Tweaks.getHomeManager().homesCache.get(player.getUniqueId());
                    Home existing = homes == null || homes.isEmpty() ? null :
                        homes.stream()
                            .filter(item -> item.name().equals(home))
                            .findFirst()
                            .orElse(null);

                    if (existing != null) {
                        player.sendMessage(TextHelper.prefixMessage("<gray>You already have a saved home with the same name</gray>"));
                        return Command.SINGLE_SUCCESS;
                    }

                    Location location = player.getLocation();
                    Home newHome = new Home(
                        home,
                        location.getWorld().getName(),
                        location.getWorld().getUID(),
                        location.getX(),
                        location.getY(),
                        location.getZ(),
                        location.getYaw(),
                        location.getPitch()
                    );

                    player.sendMessage(TextHelper.text("<gray>New home <dark_aqua>%s</dark_aqua> saved! </gray>".formatted(home)));
                    Tweaks.getHomeManager().addHome(player.getUniqueId(), newHome);
                }

                return Command.SINGLE_SUCCESS;
            })
        )
        .build();

    private static final LiteralCommandNode<CommandSourceStack> delhomeCommand = Commands.literal("delhome")
        .requires(context ->
            context.getSender().isOp() ||
                context.getSender().hasPermission("tweaks.*") ||
                context.getSender().hasPermission("tweaks.delhome")
        )
        .then(Commands.argument("home", StringArgumentType.word())
            .suggests((context, builder) -> {
                Entity executor = context.getSource().getExecutor();
                if (!(executor instanceof Player player)) {
                    return builder.buildFuture();
                }

                List<Home> homes = Tweaks.getHomeManager().homesCache.get(player.getUniqueId());
                if (homes == null || homes.isEmpty()) {
                    return builder.buildFuture();
                }

                String remaining = builder.getRemainingLowerCase();
                for (Home home : homes) {
                    String name = home.name();
                    if (name.toLowerCase(Locale.ROOT).startsWith(remaining)) {
                        builder.suggest(name);
                    }
                }

                return builder.buildFuture();
            })
            .executes(context -> {
                String home = StringArgumentType.getString(context, "home");
                if (home == null || home.isEmpty()) return Command.SINGLE_SUCCESS;

                Entity executor = context.getSource().getExecutor();
                if (executor instanceof Player player) {
                    List<Home> homes = Tweaks.getHomeManager().homesCache.get(player.getUniqueId());
                    Home existing = homes == null || homes.isEmpty() ? null :
                        homes.stream()
                            .filter(item -> item.name().equals(home))
                            .findFirst()
                            .orElse(null);

                    if (existing == null) {
                        player.sendMessage(TextHelper.prefixMessage("<gray>Could not find <dark_aqua>%s</dark_aqua> home</gray>".formatted(home)));
                    }
                    else {
                        Tweaks.getHomeManager().removeHome(player.getUniqueId(), home);
                        player.sendMessage(TextHelper.text("<gray>Your home was deleted</gray>"));
                    }
                }

                return Command.SINGLE_SUCCESS;
            })
        )
        .build();

    @Override
    public void register(JavaPlugin plugin) {
        plugin.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            event.registrar().register(homesCommand);
            event.registrar().register(homeCommand);
            event.registrar().register(sethomeCommand);
            event.registrar().register(delhomeCommand);
        });
    }
}
