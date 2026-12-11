package com.gmail.sneakdevs.diamondeconomy.command;

import com.gmail.sneakdevs.diamondeconomy.DiamondEconomy;
import com.gmail.sneakdevs.diamondeconomy.DiamondUtils;
import com.gmail.sneakdevs.diamondeconomy.config.DiamondEconomyConfig;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.fabric.api.permission.v1.PermissionNode;
import net.fabricmc.fabric.api.permission.v1.PermissionPredicates;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionLevel;

import java.util.Collection;

public class ModifyCommand {
    public static LiteralArgumentBuilder<CommandSourceStack> buildCommand(){
        return Commands.literal(DiamondEconomyConfig.getInstance().modifyCommandName)
                .requires(PermissionPredicates.require(
                        PermissionNode.of(DiamondEconomy.MODID, "admin/modify"),
                        PermissionLevel.byId(DiamondEconomyConfig.getInstance().opCommandsPermissionLevel)
                ))
                .then(Commands.argument("players", EntityArgument.players())
                        .then(Commands.argument("amount", IntegerArgument.integer())
                                .executes(e -> {
                                    int amount = IntegerArgument.getInteger(e, "amount");
                                    return modifyCommand(e, EntityArgument.getPlayers(e, "players").stream().toList(), amount);
                                })
                        )
                )
                .then(Commands.argument("amount", IntegerArgument.integer())
                        .then(Commands.argument("shouldModifyAll", BooleanArgument.bool())
                                .executes(e -> {
                                    int amount = IntegerArgument.getInteger(e, "amount");
                                    boolean shouldModifyAll = BooleanArgument.getBool(e, "shouldModifyAll");
                                    return modifyCommand(e, amount, shouldModifyAll);
                                })
                        )
                        .executes(e -> {
                            int amount = IntegerArgument.getInteger(e, "amount");
                            return modifyCommand(e, amount, false);
                        })
                );
    }

    public static int modifyCommand(CommandContext<CommandSourceStack> ctx, Collection<ServerPlayer> players, int amount) {
        players.forEach(player -> ctx.getSource().sendSuccess(() -> Component.literal((DiamondUtils.getDatabaseManager().changeBalance(player.getStringUUID(), amount)) ? ("Modified " + players.size() + " players money by " + DiamondEconomyConfig.formatCurrency(amount)) : ("That would go out of the valid money range for " + player.getName().getString())), true));
        return players.size();
    }

    public static int modifyCommand(CommandContext<CommandSourceStack> ctx, int amount, boolean shouldModifyAll) throws CommandSyntaxException {
        if (shouldModifyAll) {
            DiamondUtils.getDatabaseManager().changeAllBalance(amount);
            ctx.getSource().sendSuccess(() -> Component.literal(("Modified everyones account by " + DiamondEconomyConfig.formatCurrency(amount))), true);
        } else {
            String output = (DiamondUtils.getDatabaseManager().changeBalance(ctx.getSource().getPlayerOrException().getStringUUID(), amount)) ? ("Modified your money by " + DiamondEconomyConfig.formatCurrency(amount)) : ("That would go out of your valid money range");
            ctx.getSource().sendSuccess(() -> Component.literal(output), true);
        }
        return 1;
    }
}
