package net.universestudio.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import net.universestudio.api.IPluginCommand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.MenuType;
import org.bukkit.plugin.java.JavaPlugin;

public class CraftCommand implements IPluginCommand {

    private static final LiteralCommandNode<CommandSourceStack> craftCommand = Commands.literal("craft")
        .requires(context ->
            context.getSender().isOp() ||
                context.getSender().hasPermission("tweaks.*") ||
                context.getSender().hasPermission("tweaks.craft")
        )
        .then(Commands.argument("name", StringArgumentType.string())
            .executes(context -> {
                Entity executor = context.getSource().getExecutor();
                if (executor instanceof Player player) {
                    player.openInventory(MenuType.CRAFTING.builder().build(player));
                }

                return Command.SINGLE_SUCCESS;
            })
        )
        .build();

    @Override
    public void register(JavaPlugin plugin) {
        plugin.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            event.registrar().register(craftCommand);
        });
    }
}
